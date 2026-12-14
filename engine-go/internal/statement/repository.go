package statement

import (
	"context"
	"errors"
	"fmt"
	"regexp"
	"sort"
	"strings"
	"time"
	"unicode"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5"
	"github.com/jackc/pgx/v5/pgconn"
	"github.com/kaloy/finankal/engine-go/internal/ledger"
	"github.com/shopspring/decimal"
)

// stored is a statement already in the database, used for reconciliation.
type stored struct {
	PeriodStart    time.Time
	PeriodEnd      time.Time
	OpeningBalance decimal.NullDecimal
	ClosingBalance decimal.NullDecimal
}

type account struct {
	ID     uuid.UUID
	UserID uuid.UUID
	Name   string
	Type   string
	Number string // "" when not known yet
}

// Imports lock the account so imports into the same account run one after another
// (the opening balance depends on all of them).
const selectAccount = `SELECT id, user_id, name, type, COALESCE(account_number, '') FROM accounts `

func scanAccount(row pgx.Row) (account, error) {
	var a account
	err := row.Scan(&a.ID, &a.UserID, &a.Name, &a.Type, &a.Number)
	return a, err
}

func lockAccount(ctx context.Context, tx pgx.Tx, accountID uuid.UUID) (account, error) {
	return scanAccount(tx.QueryRow(ctx, selectAccount+`WHERE id = $1 FOR UPDATE`, accountID))
}

// lockAccountByNumber returns found=false when the user has no account with that number.
func lockAccountByNumber(ctx context.Context, tx pgx.Tx, userID uuid.UUID, number string) (account, bool, error) {
	a, err := scanAccount(tx.QueryRow(ctx, selectAccount+`WHERE user_id = $1 AND account_number = $2 FOR UPDATE`, userID, number))
	if errors.Is(err, pgx.ErrNoRows) {
		return account{}, false, nil
	}
	return a, err == nil, err
}

// setAccountNumber returns ok=false when another of the user's accounts already has the number.
func setAccountNumber(ctx context.Context, tx pgx.Tx, accountID uuid.UUID, number string) (bool, error) {
	_, err := tx.Exec(ctx, `UPDATE accounts SET account_number = $2 WHERE id = $1`, accountID, number)
	var pgErr *pgconn.PgError
	if errors.As(err, &pgErr) && pgErr.Code == "23505" {
		return false, nil
	}
	return err == nil, err
}

func insertStatement(ctx context.Context, tx pgx.Tx, s Statement) (uuid.UUID, error) {
	var id uuid.UUID
	err := tx.QueryRow(ctx, `
		INSERT INTO bank_statements (
			account_id, bank, period_start, period_end, opening_balance, closing_balance, file_sha256
		)
		VALUES ($1,$2,$3,$4,$5,$6,$7)
		RETURNING id
	`, s.AccountID, s.Bank, s.PeriodStart, s.PeriodEnd, s.OpeningBalance, s.ClosingBalance, s.FileSHA256).Scan(&id)

	var pgErr *pgconn.PgError
	if errors.As(err, &pgErr) && pgErr.Code == "23505" { // unique_violation: same file or same period
		return uuid.Nil, ErrAlreadyImported
	}
	return id, err
}

// joinedTransfer is a transfer owned by a statement about to be replaced, whose other end is on an account
// with a statement of its own for that date.
type joinedTransfer struct {
	transactionID uuid.UUID
	accountID     uuid.UUID // the other bank or card, whose row must survive
	amount        decimal.Decimal
	moneyOut      bool      // on that account
	statementID   uuid.UUID // that account's statement
}

// releaseTransfers hands each transfer joined into the statements deleteStatement is about to remove over to
// the other account's statement, back on Incoming / Outgoing Transfers (any fee dropped): that bank's row
// stays, and the new reading can join it again. Returns the accounts it touched.
func (s *Service) releaseTransfers(ctx context.Context, tx pgx.Tx, userID uuid.UUID, st Statement) ([]uuid.UUID, error) {
	rows, err := tx.Query(ctx, `
		SELECT t.id, e.account_id, e.amount, e.type = 'CREDIT', other.id
		FROM transactions t
		JOIN bank_statements old ON old.id = t.statement_id
		JOIN entries e ON e.transaction_id = t.id AND e.account_id <> old.account_id
		JOIN accounts a ON a.id = e.account_id AND a.type IN ('ASSET', 'CREDIT_CARD')
		JOIN LATERAL (
			SELECT b.id FROM bank_statements b
			WHERE b.account_id = e.account_id
			  AND (t.created_at AT TIME ZONE 'Asia/Manila')::date
			      BETWEEN b.period_start - $5::int AND b.period_end + $5::int
			ORDER BY (t.created_at AT TIME ZONE 'Asia/Manila')::date BETWEEN b.period_start AND b.period_end DESC,
			         b.period_start
			LIMIT 1
		) other ON true
		WHERE old.account_id = $1
		  AND (old.file_sha256 = $2 OR (old.period_start = $3 AND old.period_end = $4))
	`, st.AccountID, st.FileSHA256, st.PeriodStart, st.PeriodEnd, transferDays)
	if err != nil {
		return nil, err
	}
	joined, err := pgx.CollectRows(rows, func(r pgx.CollectableRow) (joinedTransfer, error) {
		var j joinedTransfer
		err := r.Scan(&j.transactionID, &j.accountID, &j.amount, &j.moneyOut, &j.statementID)
		return j, err
	})
	if err != nil {
		return nil, err
	}

	var touched []uuid.UUID
	for _, j := range joined {
		accountType, name, side := ledger.INCOME, defaultIncomeAccount, ledger.CREDIT
		if j.moneyOut {
			accountType, name, side = ledger.EXPENSE, defaultExpenseAccount, ledger.DEBIT
		}
		counter, err := s.ensureAccount(ctx, tx, userID, accountType, name)
		if err != nil {
			return nil, err
		}
		removed, err := tx.Query(ctx, `
			DELETE FROM entries WHERE transaction_id = $1 AND account_id <> $2 RETURNING account_id
		`, j.transactionID, j.accountID)
		if err != nil {
			return nil, err
		}
		accounts, err := pgx.CollectRows(removed, pgx.RowTo[uuid.UUID])
		if err != nil {
			return nil, err
		}
		if _, err := s.ledgerRepo.InsertEntryTx(ctx, tx, j.transactionID, counter, j.amount, side); err != nil {
			return nil, err
		}
		if _, err := tx.Exec(ctx, `UPDATE transactions SET statement_id = $2 WHERE id = $1`, j.transactionID, j.statementID); err != nil {
			return nil, err
		}
		touched = append(append(touched, accounts...), j.accountID, counter)
	}
	return touched, nil
}

// keptLinks reads where the rows of the statements about to be replaced are filed, other than the transfer
// defaults, so links made by hand survive the re-import. Keyed by keptKey; identical rows queue in order.
// shortcut: a row the new reading dates, describes or prices differently loses its link.
func keptLinks(ctx context.Context, tx pgx.Tx, s Statement) (map[string][]string, error) {
	rows, err := tx.Query(ctx, `
		SELECT (t.created_at AT TIME ZONE 'Asia/Manila')::date, t.description, e.amount, e.type = 'CREDIT', ca.name
		FROM transactions t
		JOIN bank_statements b ON b.id = t.statement_id
		JOIN entries e ON e.transaction_id = t.id AND e.account_id = b.account_id
		JOIN entries c ON c.transaction_id = t.id AND c.id <> e.id
		JOIN accounts ca ON ca.id = c.account_id
		WHERE b.account_id = $1 AND (b.file_sha256 = $2 OR (b.period_start = $3 AND b.period_end = $4))
		  AND NOT t.opening_balance AND ca.name NOT IN ($5, $6)
		  AND (SELECT count(*) FROM entries x WHERE x.transaction_id = t.id) = 2
		ORDER BY t.created_at, t.id
	`, s.AccountID, s.FileSHA256, s.PeriodStart, s.PeriodEnd, defaultExpenseAccount, defaultIncomeAccount)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	kept := map[string][]string{}
	for rows.Next() {
		var row Row
		var name string
		if err := rows.Scan(&row.Date, &row.Description, &row.Amount, &row.MoneyOut, &name); err != nil {
			return nil, err
		}
		kept[keptKey(row)] = append(kept[keptKey(row)], name)
	}
	return kept, rows.Err()
}

func keptKey(row Row) string {
	return fmt.Sprint(row.Date.Format(time.DateOnly), "|", row.Amount.StringFixed(2), "|", row.MoneyOut, "|", row.Description)
}

// deleteStatement removes the account's statements with the same file or the same period; their transactions
// go with them (ON DELETE CASCADE). It returns the other accounts those transactions touched, for cache invalidation.
func deleteStatement(ctx context.Context, tx pgx.Tx, s Statement) ([]uuid.UUID, error) {
	const match = `account_id = $1 AND (file_sha256 = $2 OR (period_start = $3 AND period_end = $4))`
	rows, err := tx.Query(ctx, `
		SELECT DISTINCT e.account_id
		FROM entries e
		JOIN transactions t ON t.id = e.transaction_id
		JOIN bank_statements b ON b.id = t.statement_id
		WHERE b.account_id = $1
		  AND (b.file_sha256 = $2 OR (b.period_start = $3 AND b.period_end = $4))
	`, s.AccountID, s.FileSHA256, s.PeriodStart, s.PeriodEnd)
	if err != nil {
		return nil, err
	}
	accounts, err := pgx.CollectRows(rows, pgx.RowTo[uuid.UUID])
	if err != nil {
		return nil, err
	}
	// Installments those rows paid go back to pending; the new reading marks them again.
	if _, err := tx.Exec(ctx, `
		UPDATE scheduled_transaction_occurrences SET transaction_id = NULL, status = 'PENDING'
		WHERE transaction_id IN (
			SELECT id FROM transactions WHERE statement_id IN (SELECT id FROM bank_statements WHERE `+match+`))
	`, s.AccountID, s.FileSHA256, s.PeriodStart, s.PeriodEnd); err != nil {
		return nil, err
	}
	_, err = tx.Exec(ctx, `DELETE FROM bank_statements WHERE `+match, s.AccountID, s.FileSHA256, s.PeriodStart, s.PeriodEnd)
	return accounts, err
}

// accountNamed returns the user's oldest account of the type with that name, or uuid.Nil if there is none.
func accountNamed(ctx context.Context, tx pgx.Tx, userID uuid.UUID, accountType, name string) (uuid.UUID, error) {
	return ledger.AccountNamedTx(ctx, tx, userID, accountType, name)
}

func insertTransaction(
	ctx context.Context,
	tx pgx.Tx,
	userID uuid.UUID,
	description string,
	at time.Time,
	statementID *uuid.UUID,
	openingBalance bool,
) (uuid.UUID, error) {
	var id uuid.UUID
	err := tx.QueryRow(ctx, `
		INSERT INTO transactions (user_id, description, created_at, statement_id, opening_balance)
		VALUES ($1,$2,$3,$4,$5)
		RETURNING id
	`, userID, description, at, statementID, openingBalance).Scan(&id)
	return id, err
}

func deleteOpeningBalances(ctx context.Context, tx pgx.Tx, accountID uuid.UUID) error {
	_, err := tx.Exec(ctx, `
		DELETE FROM transactions t
		WHERE t.opening_balance
		  AND EXISTS (SELECT 1 FROM entries e WHERE e.transaction_id = t.id AND e.account_id = $1)
	`, accountID)
	return err
}

// balanceBefore is the account's balance (debits − credits) from transactions dated before at, plus the
// opening balance dated at itself: a statement starts with it.
func balanceBefore(ctx context.Context, tx pgx.Tx, accountID uuid.UUID, at time.Time) (decimal.Decimal, error) {
	var balance decimal.Decimal
	err := tx.QueryRow(ctx, `
		SELECT COALESCE(SUM(CASE WHEN e.type = 'DEBIT' THEN e.amount ELSE -e.amount END), 0)
		FROM entries e
		JOIN transactions t ON t.id = e.transaction_id
		WHERE e.account_id = $1
		  AND (t.created_at < $2 OR (t.opening_balance AND t.created_at = $2))
	`, accountID, at).Scan(&balance)
	return balance, err
}

// existingRow is a movement already on the account. Money out is a CREDIT on the bank account.
type existingRow struct {
	day      time.Time // Manila calendar date
	amount   decimal.Decimal
	moneyOut bool
	transfer bool // the other side is another bank account: it may carry the other bank's date
	used     bool

	id          uuid.UUID // the transaction
	description string
	source      string // on a MariBank card: madeDate, postedDate, or "" for a row from anywhere else
}

// existingRows returns the account's movements (opening balances excluded) dated from start to end,
// widened by postingDays so a transfer dated by the other bank, or a card purchase that posted later, is still found.
// Rows from earlier statements, transfers matched from another account, and hand-entered ones all count.
func existingRows(ctx context.Context, tx pgx.Tx, accountID uuid.UUID, start, end time.Time) ([]*existingRow, error) {
	rows, err := tx.Query(ctx, `
		SELECT (t.created_at AT TIME ZONE 'Asia/Manila')::date, e.amount, e.type = 'CREDIT',
		       EXISTS (
		           SELECT 1 FROM entries o JOIN accounts oa ON oa.id = o.account_id
		           WHERE o.transaction_id = t.id AND o.id <> e.id AND oa.type = 'ASSET'
		       ),
		       t.id, COALESCE(t.description, ''),
		       -- screenshots print no balance, the e-statement always does
		       CASE WHEN b.bank IS DISTINCT FROM $4 THEN '' WHEN b.closing_balance IS NULL THEN $5 ELSE $6 END
		FROM entries e
		JOIN transactions t ON t.id = e.transaction_id
		LEFT JOIN bank_statements b ON b.id = t.statement_id
		WHERE e.account_id = $1
		  AND NOT t.opening_balance
		  AND t.created_at >= $2 AND t.created_at < $3
	`, accountID, dayStart(start.AddDate(0, 0, -postingDays)), dayStart(end.AddDate(0, 0, 1+postingDays)),
		mariBankCard, madeDate, postedDate)
	if err != nil {
		return nil, err
	}
	return pgx.CollectRows(rows, func(row pgx.CollectableRow) (*existingRow, error) {
		e := &existingRow{}
		err := row.Scan(&e.day, &e.amount, &e.moneyOut, &e.transfer, &e.id, &e.description, &e.source)
		return e, err
	})
}

// moveToStatement gives a transaction to a statement, at that statement's date, and returns its accounts.
func moveToStatement(ctx context.Context, tx pgx.Tx, transactionID, statementID uuid.UUID, at time.Time) ([]uuid.UUID, error) {
	if _, err := tx.Exec(ctx, `UPDATE transactions SET statement_id = $2, created_at = $3 WHERE id = $1`, transactionID, statementID, at); err != nil {
		return nil, err
	}
	rows, err := tx.Query(ctx, `SELECT account_id FROM entries WHERE transaction_id = $1`, transactionID)
	if err != nil {
		return nil, err
	}
	return pgx.CollectRows(rows, pgx.RowTo[uuid.UUID])
}

// transferCandidate is the other bank's half of a transfer, still booked as income or spending.
type transferCandidate struct {
	transactionID    uuid.UUID
	counterEntryID   uuid.UUID // its Incoming / Outgoing Transfers entry, which moves to this account
	counterAccountID uuid.UUID
	otherAccountID   uuid.UUID
	otherName        string
	gap              int             // days between the two banks' dates
	day              time.Time       // the other bank's date
	fee              decimal.Decimal // what the sender paid on top of what arrived (GCash, InstaPay: ₱10–15)
	named            bool            // one side's description names the other side's bank, or the user
}

// counterpart finds the row on another of the user's bank accounts that is the other end of row:
// imported from a statement, going the other way, within transferDays, and still on Incoming / Outgoing
// Transfers (not matched yet, and not categorised as salary or the like). The amount must be the same, or
// the sender's ₱10–15 more (a transfer fee) when one description names the other bank ("Received GCash
// from MariBank…", "Transfer to GCash") or the user (users.statement_name). bank is this statement's bank.
// Returns nil when there is none, or when the two best are equally good.
// only, when set, is the one account the other end may be on.
func counterpart(ctx context.Context, tx pgx.Tx, userID, accountID uuid.UUID, bank string, row Row, only uuid.UUID) (*transferCandidate, error) {
	otherSide := "DEBIT" // money leaving this account arrives in the other one
	if !row.MoneyOut {
		otherSide = "CREDIT"
	}
	day := calendarDate(row.Date)
	rows, err := tx.Query(ctx, `
		SELECT t.id, ce.id, ce.account_id, oa.id, oa.name,
		       abs((t.created_at AT TIME ZONE 'Asia/Manila')::date - $4::date),
		       oe.amount, t.description, bs.bank, COALESCE(oa.account_number, ''),
		       (SELECT COALESCE(account_number, '') FROM accounts WHERE id = $2),
		       (t.created_at AT TIME ZONE 'Asia/Manila')::date,
		       (SELECT COALESCE(statement_name, '') FROM users WHERE id = $1)
		FROM transactions t
		JOIN bank_statements bs ON bs.id = t.statement_id
		JOIN entries oe ON oe.transaction_id = t.id
		JOIN accounts oa ON oa.id = oe.account_id
		JOIN entries ce ON ce.transaction_id = t.id AND ce.id <> oe.id
		JOIN accounts ca ON ca.id = ce.account_id
		WHERE oa.user_id = $1 AND oa.id <> $2
		  -- another bank or wallet, or a card (a payment to it, or money drawn from it into a bank)
		  AND oa.type IN ('ASSET', 'CREDIT_CARD')
		  AND NOT t.opening_balance
		  AND oe.amount BETWEEN $3::numeric - $10 AND $3::numeric + $10 AND oe.type = $5
		  AND ca.type IN ('INCOME', 'EXPENSE') AND ca.name IN ($8, $9) -- not a categorised row such as salary
		  AND (SELECT count(*) FROM entries x WHERE x.transaction_id = t.id) = 2
		  AND t.created_at >= $6 AND t.created_at < $7
	`, userID, accountID, row.Amount, day, otherSide,
		dayStart(day.AddDate(0, 0, -transferDays)), dayStart(day.AddDate(0, 0, transferDays+1)),
		defaultIncomeAccount, defaultExpenseAccount, maxTransferFee)
	if err != nil {
		return nil, err
	}
	type scanned struct {
		transferCandidate
		amount      decimal.Decimal
		description string
		otherBank   string
		otherNumber string
		thisNumber  string
		owner       string
	}
	found, err := pgx.CollectRows(rows, func(r pgx.CollectableRow) (scanned, error) {
		var c scanned
		err := r.Scan(&c.transactionID, &c.counterEntryID, &c.counterAccountID, &c.otherAccountID, &c.otherName,
			&c.gap, &c.amount, &c.description, &c.otherBank, &c.otherNumber, &c.thisNumber, &c.day, &c.owner)
		return c, err
	})
	if err != nil {
		return nil, err
	}
	var best []transferCandidate
	for _, c := range found {
		c.named = names(row.Description, c.otherBank) || names(c.description, bank) ||
			mentions(row.Description, c.otherNumber) || mentions(c.description, c.thisNumber) ||
			names(row.Description, c.owner) || names(c.description, c.owner)
		fee, ok := transferFee(row, c.amount, c.named)
		if !ok || (only != uuid.Nil && c.otherAccountID != only) {
			continue
		}
		c.fee = fee
		best = append(best, c.transferCandidate)
	}
	sort.Slice(best, func(i, j int) bool { return better(best[i], best[j]) })
	// Two equally good candidates are a guess, unless they're interchangeable: two identical ₱50,000
	// transfers on one day from the same account. Then either will do, and the next row takes the other.
	if len(best) == 0 || (len(best) > 1 && !better(best[0], best[1]) && !alike(best[0], best[1])) {
		return nil, nil
	}
	return &best[0], nil
}

// alike reports whether two candidates differ only in which transaction they are.
func alike(a, b transferCandidate) bool {
	return a.otherAccountID == b.otherAccountID && a.day.Equal(b.day) && a.fee.Equal(b.fee) && a.named == b.named
}

// mentions reports whether a description carries the account's number ("Received from 14606752043 …"
// on BDO is MariBank's). Short numbers (a card's last four) are too common to count.
func mentions(description, number string) bool {
	return len(number) >= 6 && strings.Contains(strings.ReplaceAll(description, " ", ""), number)
}

// better ranks transfer candidates: named first, then an exact amount, then the closest date.
func better(a, b transferCandidate) bool {
	if a.named != b.named {
		return a.named
	}
	if a.fee.IsZero() != b.fee.IsZero() {
		return a.fee.IsZero()
	}
	return a.gap < b.gap
}

// transferFee is what the sender paid on top of what arrived: zero for the same amount, ₱10–15 when the
// two rows name each other's bank. ok=false when other (the other bank's amount) can't be the other end.
func transferFee(row Row, other decimal.Decimal, named bool) (decimal.Decimal, bool) {
	fee := row.Amount.Sub(other) // this side sent
	if !row.MoneyOut {
		fee = other.Sub(row.Amount) // the other side sent
	}
	if fee.IsZero() {
		return fee, true
	}
	return fee, named && fee.GreaterThanOrEqual(minTransferFee) && fee.LessThanOrEqual(maxTransferFee)
}

// seaBank is MariBank's InstaPay code as a word of its own, in capitals ("Lawson Sea Oil" isn't it).
var seaBank = regexp.MustCompile(`\bSEA\b`)

// names reports whether a statement description mentions bank ("Received GCash from MariBank…" names
// MARIBANK). Case and spaces are ignored, so "Union Bank" names UNIONBANK.
// shortcut: matches the bank's short name only; add aliases ("Bank of the Philippine Islands") if real rows use them.
func names(description, bank string) bool {
	squash := func(s string) string { return strings.ToLower(strings.ReplaceAll(s, " ", "")) }
	b, d := squash(bank), squash(description)
	// UnionBank doesn't name the sender's bank, but a GCash InstaPay reference starts "GXI" ("… FLORES G XI 402554").
	if b == "gcash" && strings.Contains(d, "gxi") {
		return true
	}
	// Other banks' InstaPay rows name MariBank by its SeaBank code: "Sent via InstaPay … SEA ****2043" (BDO).
	if b == "maribank" && seaBank.MatchString(description) {
		return true
	}
	return len(b) >= 3 && strings.Contains(d, b)
}

// moveEntry turns the other bank's income / spending row into a transfer by moving its
// Incoming / Outgoing Transfers side onto this account, at this account's amount (a fee is booked apart).
func moveEntry(ctx context.Context, tx pgx.Tx, entryID, accountID uuid.UUID, amount decimal.Decimal) error {
	_, err := tx.Exec(ctx, `UPDATE entries SET account_id = $2, amount = $3 WHERE id = $1`, entryID, accountID, amount)
	return err
}

// Summary is an imported statement as listed to the user.
type Summary struct {
	ID          uuid.UUID
	AccountID   uuid.UUID
	Bank        string
	PeriodStart time.Time
	PeriodEnd   time.Time
	ImportedAt  time.Time
}

func userStatements(ctx context.Context, tx pgx.Tx, userID uuid.UUID) ([]Summary, error) {
	rows, err := tx.Query(ctx, `
		SELECT b.id, b.account_id, b.bank, b.period_start, b.period_end, b.imported_at
		FROM bank_statements b
		JOIN accounts a ON a.id = b.account_id
		WHERE a.user_id = $1
		ORDER BY b.period_start, b.period_end
	`, userID)
	if err != nil {
		return nil, err
	}
	return pgx.CollectRows(rows, func(row pgx.CollectableRow) (Summary, error) {
		var s Summary
		err := row.Scan(&s.ID, &s.AccountID, &s.Bank, &s.PeriodStart, &s.PeriodEnd, &s.ImportedAt)
		return s, err
	})
}

// statements returns the account's statements, oldest period first.
func statements(ctx context.Context, tx pgx.Tx, accountID uuid.UUID) ([]stored, error) {
	rows, err := tx.Query(ctx, `
		SELECT period_start, period_end, opening_balance, closing_balance
		FROM bank_statements
		WHERE account_id = $1
		ORDER BY period_start, period_end
	`, accountID)
	if err != nil {
		return nil, err
	}
	return pgx.CollectRows(rows, func(row pgx.CollectableRow) (stored, error) {
		var s stored
		err := row.Scan(&s.PeriodStart, &s.PeriodEnd, &s.OpeningBalance, &s.ClosingBalance)
		return s, err
	})
}

// categoryRule files a money-out row whose squashed description contains pattern under account (its name).
type categoryRule struct{ pattern, account string }

func categoryRules(ctx context.Context, tx pgx.Tx, userID uuid.UUID) ([]categoryRule, error) {
	rows, err := tx.Query(ctx, `
		SELECT r.pattern, a.name FROM category_rules r JOIN accounts a ON a.id = r.account_id WHERE a.user_id = $1
	`, userID)
	if err != nil {
		return nil, err
	}
	return pgx.CollectRows(rows, func(row pgx.CollectableRow) (categoryRule, error) {
		var r categoryRule
		err := row.Scan(&r.pattern, &r.account)
		return r, err
	})
}

// categoryFor returns the account of the longest pattern in description, or "" when none matches.
// The longest wins so "moveit" (Transportation) beats "grab" (Food) on "GRAB MOVEIT".
// Only letters and digits count, in any case: "SAVE MORE" and "SAVEMORE" both contain "savemore".
func categoryFor(rules []categoryRule, description string) string {
	d := alnum(description)
	best := categoryRule{}
	for _, r := range rules {
		if len(r.pattern) > len(best.pattern) && strings.Contains(d, r.pattern) {
			best = r
		}
	}
	return best.account
}

// alnum keeps a description's letters and digits, lowercased: "SAVE MORE, Marikina" → "savemoremarikina".
func alnum(s string) string {
	return strings.Map(func(r rune) rune {
		if unicode.IsLetter(r) || unicode.IsDigit(r) {
			return unicode.ToLower(r)
		}
		return -1
	}, s)
}

// longNumber is a reference or phone number ("9041231176640", "0000560114397"), which differs on every row.
var longNumber = regexp.MustCompile(`\d{4,}`)

// learnedKey is what two rows of the same payee share: direction plus the description without long numbers.
func learnedKey(description string, moneyOut bool) string {
	return fmt.Sprint(moneyOut, "|", alnum(longNumber.ReplaceAllString(description, "")))
}

// learned is how the user's earlier rows with each description were labelled.
type learned map[string]*votes

type votes struct {
	accounts  map[string]int // spending (money out) or income (money in) accounts other than the transfer defaults
	unlabeled int            // still on Incoming / Outgoing Transfers, or moved between the user's own accounts
}

// learnedCategories reads every earlier two-entry row on the user's banks, wallets and cards. Rows the user
// labelled by hand (or a rule labelled) teach the next import where the same payee belongs.
// shortcut: loads all of the user's rows per import; fine for thousands, index a key column if it gets slow.
func learnedCategories(ctx context.Context, tx pgx.Tx, userID uuid.UUID) (learned, error) {
	rows, err := tx.Query(ctx, `
		SELECT t.description, b.type = 'CREDIT', ca.name,
		       ca.type = CASE WHEN b.type = 'CREDIT' THEN 'EXPENSE' ELSE 'INCOME' END AND ca.name NOT IN ($2, $3)
		FROM transactions t
		JOIN entries b ON b.transaction_id = t.id
		JOIN accounts ba ON ba.id = b.account_id AND ba.type IN ('ASSET', 'CREDIT_CARD')
		JOIN entries c ON c.transaction_id = t.id AND c.id <> b.id
		JOIN accounts ca ON ca.id = c.account_id
		WHERE t.user_id = $1 AND NOT t.opening_balance
		  AND (SELECT count(*) FROM entries x WHERE x.transaction_id = t.id) = 2
	`, userID, defaultExpenseAccount, defaultIncomeAccount)
	if err != nil {
		return nil, err
	}
	defer rows.Close()
	l := learned{}
	for rows.Next() {
		var description, account string
		var moneyOut, labeled bool
		if err := rows.Scan(&description, &moneyOut, &account, &labeled); err != nil {
			return nil, err
		}
		key := learnedKey(description, moneyOut)
		v := l[key]
		if v == nil {
			v = &votes{accounts: map[string]int{}}
			l[key] = v
		}
		if labeled {
			v.accounts[account]++
		} else {
			v.unlabeled++
		}
	}
	return l, rows.Err()
}

// category is the account earlier rows like this one went to, or "" when they don't clearly agree: every
// labelled one must name the same account, and labelled rows must outnumber unlabelled ones. That keeps
// "Transfer from 0915… to 0916…" (any GCash transfer, once numbers are dropped) from all following one label.
func (l learned) category(description string, moneyOut bool) string {
	v := l[learnedKey(description, moneyOut)]
	if v == nil || len(v.accounts) != 1 {
		return ""
	}
	for account, n := range v.accounts {
		if n > v.unlabeled {
			return account
		}
	}
	return ""
}
