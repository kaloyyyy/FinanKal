package main

import (
	"context"
	"os"
	"reflect"
	"strconv"
	"testing"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5/pgxpool"
	"github.com/kaloy/finankal/engine-go/finance"
	"github.com/kaloy/finankal/engine-go/internal/cache"
	"github.com/kaloy/finankal/engine-go/internal/credit"
	"github.com/kaloy/finankal/engine-go/internal/ledger"
	"github.com/kaloy/finankal/engine-go/internal/loan"
	"github.com/kaloy/finankal/engine-go/internal/schedule"
	"github.com/kaloy/finankal/engine-go/internal/statement"
	"github.com/kaloy/finankal/engine-go/internal/users"
	"github.com/redis/go-redis/v9"
	"google.golang.org/grpc/codes"
	"google.golang.org/grpc/status"
	"google.golang.org/protobuf/types/known/timestamppb"
)

// These tests write rows, so point TEST_DATABASE_URL at a throwaway database loaded from db/schema.sql, never at real data.
// TEST_REDIS_ADDR is optional and turns caching on.

// testRedis returns a client for TEST_REDIS_ADDR (nil when unset, so no cache). Use a database that holds
// no live cache (TEST_REDIS_DB); an unreachable Redis fails the test instead of silently skipping the cache.
func testRedis(t *testing.T) *redis.Client {
	t.Helper()
	addr := os.Getenv("TEST_REDIS_ADDR")
	if addr == "" {
		return nil
	}
	db, _ := strconv.Atoi(os.Getenv("TEST_REDIS_DB"))
	rdb := redis.NewClient(&redis.Options{Addr: addr, Password: os.Getenv("TEST_REDIS_PASSWORD"), DB: db})
	t.Cleanup(func() { rdb.Close() })
	if err := rdb.Ping(context.Background()).Err(); err != nil {
		t.Fatalf("TEST_REDIS_ADDR is set but Redis is unreachable: %v", err)
	}
	return rdb
}

// newTestServer wires a Server like main.go does.
func newTestServer(t *testing.T) (*Server, *pgxpool.Pool) {
	t.Helper()

	url := os.Getenv("TEST_DATABASE_URL")
	if url == "" {
		t.Skip("TEST_DATABASE_URL not set")
	}

	pool, err := pgxpool.New(context.Background(), url)
	if err != nil {
		t.Fatal(err)
	}
	t.Cleanup(pool.Close)

	return serverOn(pool, testRedis(t)), pool
}

// serverOn wires a Server on pool like main.go does.
func serverOn(pool *pgxpool.Pool, rdb *redis.Client) *Server {
	ledgerRepo := ledger.NewLedgerRepository(pool)
	return NewServer(
		ledger.NewService(ledgerRepo, rdb),
		credit.NewService(credit.NewCardRepository(pool), ledgerRepo, credit.NewStatementRepository(pool), credit.NewEntryRepository(pool), rdb),
		schedule.NewService(schedule.NewScheduleRepository(pool), ledgerRepo, rdb),
		statement.NewService(ledgerRepo, rdb),
		loan.NewService(pool, rdb),
		users.NewService(pool, rdb),
	)
}

// actor is a test user and the rows seeded for them.
type actor struct {
	id, bank, expense, liability, card, loan string
	tx, statement, schedule, occurrence      string
}

func seedUser(t *testing.T, pool *pgxpool.Pool) *actor {
	t.Helper()
	o := &actor{id: uuid.NewString()}
	ctx := context.Background()
	if _, err := pool.Exec(ctx, `INSERT INTO users (id, name, username) VALUES ($1, 'Test', $2)`, o.id, o.id); err != nil {
		t.Fatal(err)
	}
	account := func(name, accountType string) string {
		var id string
		if err := pool.QueryRow(ctx, `INSERT INTO accounts (user_id, name, type) VALUES ($1,$2,$3) RETURNING id`, o.id, name, accountType).Scan(&id); err != nil {
			t.Fatal(err)
		}
		return id
	}
	o.bank = account("Bank", "ASSET")
	o.expense = account("Food", "EXPENSE")
	o.liability = account("Owed", "LIABILITY")
	return o
}

// seedRPCs gives the user a transaction, a card with a statement, a loan and a schedule, through the server's own RPCs.
func seedRPCs(t *testing.T, s *Server, pool *pgxpool.Pool, o *actor) {
	t.Helper()
	ctx := context.Background()
	must := func(err error) {
		t.Helper()
		if err != nil {
			t.Fatal(err)
		}
	}

	tx, err := s.CreateTransaction(ctx, &finance.CreateTransactionRequest{UserId: o.id, Description: "lunch", Entries: []*finance.Entry{
		{AccountId: o.bank, Amount: "50", Type: "CREDIT"}, {AccountId: o.expense, Amount: "50", Type: "DEBIT"},
	}})
	must(err)
	o.tx = tx.TransactionId

	card, err := s.CreateCreditCard(ctx, &finance.CreateCreditCardRequest{UserId: o.id, AccountName: "Card", CreditLimit: "1000", BillingDay: 15, PaymentDueDays: 20})
	must(err)
	o.card = card.CreditCardId
	_, err = s.RecordCreditCardTransaction(ctx, &finance.RecordCreditCardTransactionRequest{
		UserId: o.id, CardId: o.card, Amount: "100", Description: "shoes", PurchaseDate: timestamppb.Now(),
	})
	must(err)
	must(pool.QueryRow(ctx, `SELECT id FROM credit_card_statements WHERE credit_card_id = $1`, o.card).Scan(&o.statement))

	loanAccount, err := s.ImportLoan(ctx, &finance.ImportLoanRequest{
		UserId: o.id, AccountNumber: o.id[:20], AccountName: "Loan", BookedOn: "2026-01-01", Amount: "1000", Deducted: "10",
		DailyRate: "0.001", ScheduleName: "Loan plan", FileSha256: sha(), SourceAccountId: o.bank,
		Installments: []*finance.Installment{{DueDate: "2026-02-01", Amount: "500"}, {DueDate: "2026-03-01", Amount: "500"}},
	})
	must(err)
	o.loan = loanAccount.AccountId

	// The plain liability's schedule, because a loan's own installments are settled from the ledger.
	sched, err := s.CreateInstallments(ctx, &finance.CreateInstallmentsRequest{
		UserId: o.id, Name: "Plan", SourceAccountId: o.bank, AccountId: o.liability,
		Installments: []*finance.Installment{{DueDate: "2026-02-01", Amount: "10"}, {DueDate: "2026-03-01", Amount: "10"}},
	})
	must(err)
	o.schedule = sched.ScheduleId
	must(pool.QueryRow(ctx, `SELECT id FROM scheduled_transaction_occurrences WHERE scheduled_transaction_id = $1 ORDER BY scheduled_date LIMIT 1`, o.schedule).Scan(&o.occurrence))
}

func sha() string { return uuid.NewString() + uuid.NewString()[:28] }

// snapshot reads everything a user owns that a cross-user call could change.
func snapshot(t *testing.T, pool *pgxpool.Pool, userID string) []string {
	t.Helper()
	queries := []string{
		`SELECT a.id, a.name, a.type, COUNT(e.id), COALESCE(SUM(CASE WHEN e.type='DEBIT' THEN e.amount ELSE -e.amount END),0)
		 FROM accounts a LEFT JOIN entries e ON e.account_id=a.id WHERE a.user_id=$1 GROUP BY a.id ORDER BY a.id`,
		`SELECT id, description FROM transactions WHERE user_id=$1 ORDER BY id`,
		`SELECT s.id, s.name, s.active, o.id, o.status, o.amount, o.transaction_id
		 FROM scheduled_transactions s LEFT JOIN scheduled_transaction_occurrences o ON o.scheduled_transaction_id=s.id WHERE s.user_id=$1 ORDER BY s.id, o.id`,
		`SELECT l.account_id, l.principal, l.daily_rate, l.booked_on FROM loans l JOIN accounts a ON a.id=l.account_id WHERE a.user_id=$1`,
		`SELECT c.id, c.credit_limit, c.billing_day, c.payment_due_days FROM credit_cards c JOIN accounts a ON a.id=c.id WHERE a.user_id=$1`,
		`SELECT st.id, st.total_amount, st.status FROM credit_card_statements st JOIN accounts a ON a.id=st.credit_card_id WHERE a.user_id=$1`,
		`SELECT p.account_id, p.card_id, p.fee_percent FROM paikot_links p JOIN accounts a ON a.id=p.account_id WHERE a.user_id=$1`,
		`SELECT b.id FROM bank_statements b JOIN accounts a ON a.id=b.account_id WHERE a.user_id=$1`,
	}
	var out []string
	for _, q := range queries {
		// Text, because decimals scan into structs that carry pointers.
		rows, err := pool.Query(context.Background(), "SELECT q::text FROM ("+q+") q", userID)
		if err != nil {
			t.Fatal(err)
		}
		for rows.Next() {
			var row string
			if err := rows.Scan(&row); err != nil {
				t.Fatal(err)
			}
			out = append(out, row)
		}
		rows.Close()
		if err := rows.Err(); err != nil {
			t.Fatal(err)
		}
	}
	return out
}

// TestOtherUsersIDsLookMissing runs as the database superuser on purpose: row-level security (a later task)
// would hide a missing code check, and this test is for the code check.
func TestOtherUsersIDsLookMissing(t *testing.T) {
	s, pool := newTestServer(t)
	a, b := seedUser(t, pool), seedUser(t, pool)
	seedRPCs(t, s, pool, a)
	seedRPCs(t, s, pool, b)

	ctx := context.Background()
	rdb := testRedis(t)                       // the server's own cache, to check A's reads really fill it
	id := func(own bool, aID string) string { // A's id when own, else one that doesn't exist
		if own {
			return aID
		}
		return uuid.NewString()
	}
	// Each call runs as the given user; own picks A's ids or fresh ones.
	type call func(u *actor, own bool) error
	e := func(_ any, err error) error { return err }
	cases := []struct {
		name string
		read bool // a read, so it is safe to run as A first and fill the cache
		call call
	}{
		{"GetBalance", true, func(u *actor, own bool) error {
			return e(s.GetBalance(ctx, &finance.GetBalanceRequest{UserId: u.id, AccountId: id(own, a.bank)}))
		}},
		{"GetAccountSummary", true, func(u *actor, own bool) error {
			return e(s.GetAccountSummary(ctx, &finance.GetAccountSummaryRequest{UserId: u.id, AccountId: id(own, a.bank)}))
		}},
		{"GetLedgerEntries", true, func(u *actor, own bool) error {
			return e(s.GetLedgerEntries(ctx, &finance.GetLedgerEntriesRequest{UserId: u.id, AccountId: id(own, a.bank)}))
		}},
		{"GetTransaction", true, func(u *actor, own bool) error {
			return e(s.GetTransaction(ctx, &finance.GetTransactionRequest{UserId: u.id, TransactionId: id(own, a.tx)}))
		}},
		{"CreateTransaction", false, func(u *actor, own bool) error {
			return e(s.CreateTransaction(ctx, &finance.CreateTransactionRequest{UserId: u.id, Description: "x", Entries: []*finance.Entry{
				{AccountId: u.bank, Amount: "5", Type: "CREDIT"}, {AccountId: id(own, a.expense), Amount: "5", Type: "DEBIT"},
			}}))
		}},
		{"UpdateTransaction", false, func(u *actor, own bool) error {
			return e(s.UpdateTransaction(ctx, &finance.UpdateTransactionRequest{UserId: u.id, TransactionId: id(own, a.tx), Description: "x", Entries: []*finance.TransactionEntry{
				{Id: uuid.NewString(), AccountId: u.bank, Amount: "5", Type: "CREDIT"}, {Id: uuid.NewString(), AccountId: u.expense, Amount: "5", Type: "DEBIT"},
			}}))
		}},
		{"DeleteTransaction", false, func(u *actor, own bool) error {
			return e(s.DeleteTransaction(ctx, &finance.DeleteTransactionRequest{UserId: u.id, TransactionId: id(own, a.tx)}))
		}},
		{"CreateCreditCard", false, func(u *actor, own bool) error {
			return e(s.CreateCreditCard(ctx, &finance.CreateCreditCardRequest{UserId: u.id, AccountId: id(own, a.card), CreditLimit: "100", BillingDay: 15, PaymentDueDays: 20}))
		}},
		{"RecordCreditCardTransaction", false, func(u *actor, own bool) error {
			return e(s.RecordCreditCardTransaction(ctx, &finance.RecordCreditCardTransactionRequest{UserId: u.id, CardId: id(own, a.card), Amount: "5", Description: "x", PurchaseDate: timestamppb.Now()}))
		}},
		{"PayCreditCardStatement with A's card and statement, B's bank", false, func(u *actor, own bool) error {
			return e(s.PayCreditCardStatement(ctx, &finance.PayCreditCardStatementRequest{UserId: u.id, CardId: id(own, a.card), StatementId: id(own, a.statement), PaymentAccountId: u.bank, Amount: "5"}))
		}},
		{"PayCreditCardStatement with B's card, A's statement", false, func(u *actor, own bool) error {
			return e(s.PayCreditCardStatement(ctx, &finance.PayCreditCardStatementRequest{UserId: u.id, CardId: u.card, StatementId: id(own, a.statement), PaymentAccountId: u.bank, Amount: "5"}))
		}},
		{"PayCreditCardStatement with A's bank", false, func(u *actor, own bool) error {
			return e(s.PayCreditCardStatement(ctx, &finance.PayCreditCardStatementRequest{UserId: u.id, CardId: u.card, StatementId: u.statement, PaymentAccountId: id(own, a.bank), Amount: "5"}))
		}},
		{"GetCreditCardStatement", true, func(u *actor, own bool) error {
			return e(s.GetCreditCardStatement(ctx, &finance.GetCreditCardStatementRequest{UserId: u.id, StatementId: id(own, a.statement)}))
		}},
		{"GetLoan", true, func(u *actor, own bool) error {
			return e(s.GetLoan(ctx, &finance.GetLoanRequest{UserId: u.id, AccountId: id(own, a.loan)}))
		}},
		{"UpdateLoan", false, func(u *actor, own bool) error {
			return e(s.UpdateLoan(ctx, &finance.UpdateLoanRequest{UserId: u.id, Loan: &finance.LoanDetails{
				AccountId: id(own, a.loan), Name: "x", BookedOn: "2026-01-01", DailyRate: "0.002", PrincipalOn: "2026-01-01", Principal: "1",
			}}))
		}},
		{"DeleteLoan", false, func(u *actor, own bool) error {
			return e(s.DeleteLoan(ctx, &finance.DeleteLoanRequest{UserId: u.id, AccountId: id(own, a.loan)}))
		}},
		{"UpdateCreditCard", false, func(u *actor, own bool) error {
			return e(s.UpdateCreditCard(ctx, &finance.UpdateCreditCardRequest{UserId: u.id, AccountId: id(own, a.card), CreditLimit: "1", BillingDay: 1, PaymentDueDays: 1}))
		}},
		{"SetPaikotLink", false, func(u *actor, own bool) error {
			return e(s.SetPaikotLink(ctx, &finance.SetPaikotLinkRequest{UserId: u.id, AccountId: id(own, a.loan), CardId: id(own, a.card), FeePercent: "1"}))
		}},
		{"CreateInstallments", false, func(u *actor, own bool) error {
			return e(s.CreateInstallments(ctx, &finance.CreateInstallmentsRequest{
				UserId: u.id, Name: "x", SourceAccountId: u.bank, AccountId: id(own, a.liability),
				Installments: []*finance.Installment{{DueDate: "2026-05-01", Amount: "1"}},
			}))
		}},
		{"UpdateInstallments", false, func(u *actor, own bool) error {
			return e(s.UpdateInstallments(ctx, &finance.UpdateInstallmentsRequest{
				UserId: u.id, ScheduleId: id(own, a.schedule), Name: "x", SourceAccountId: u.bank, FirstInstallmentNumber: 1,
				Installments: []*finance.Installment{{DueDate: "2026-05-01", Amount: "1"}},
			}))
		}},
		{"DeleteInstallments", false, func(u *actor, own bool) error {
			return e(s.DeleteInstallments(ctx, &finance.DeleteInstallmentsRequest{UserId: u.id, ScheduleId: id(own, a.schedule)}))
		}},
		{"PayInstallment with A's occurrence", false, func(u *actor, own bool) error {
			return e(s.PayInstallment(ctx, &finance.PayInstallmentRequest{UserId: u.id, OccurrenceId: id(own, a.occurrence)}))
		}},
		{"PayInstallment with B's occurrence linked to A's transaction", false, func(u *actor, own bool) error {
			return e(s.PayInstallment(ctx, &finance.PayInstallmentRequest{UserId: u.id, OccurrenceId: u.occurrence, TransactionId: id(own, a.tx)}))
		}},
		{"ImportBankStatement", false, func(u *actor, own bool) error {
			return e(s.ImportBankStatement(ctx, &finance.ImportBankStatementRequest{
				UserId: u.id, AccountId: id(own, a.bank), Bank: "Test Bank", PeriodStart: "2026-01-01", PeriodEnd: "2026-01-31",
				FileSha256: sha(), Rows: []*finance.StatementRow{{Date: "2026-01-05", Description: "x", Amount: "5", MoneyOut: true}},
			}))
		}},
	}

	for _, c := range cases {
		if c.read {
			_ = c.call(a, true) // fills the cache
		}
		if rdb != nil && (c.name == "GetBalance" || c.name == "GetAccountSummary") {
			key := cache.AccountBalanceKey(uuid.MustParse(a.bank))
			if c.name == "GetAccountSummary" {
				key = cache.AccountSummaryKey(uuid.MustParse(a.bank))
			}
			if n, err := rdb.Exists(ctx, key).Result(); err != nil || n != 1 {
				t.Errorf("%s: A's call did not fill the cache key %s (%d, %v)", c.name, key, n, err)
			}
		}
		before := snapshot(t, pool, a.id)
		errOther := c.call(b, true)
		errMissing := c.call(b, false)
		// Internal would mean the seed or request is broken, and both calls could fail alike for the wrong reason.
		if errOther == nil || errMissing == nil || status.Code(errMissing) == codes.Internal {
			t.Errorf("%s: other user's id %v, missing id %v; both should fail with a client error", c.name, errOther, errMissing)
			continue
		}
		if status.Code(errOther) != status.Code(errMissing) || status.Convert(errOther).Message() != status.Convert(errMissing).Message() {
			t.Errorf("%s: other user's id %v, missing id %v", c.name, errOther, errMissing)
		}
		if after := snapshot(t, pool, a.id); !reflect.DeepEqual(before, after) {
			t.Errorf("%s changed user A's data", c.name)
		}
	}
}

func TestNewCardAccountBelongsToCaller(t *testing.T) {
	s, pool := newTestServer(t)
	b := seedUser(t, pool)

	resp, err := s.CreateCreditCard(context.Background(), &finance.CreateCreditCardRequest{UserId: b.id, AccountName: "Mine", CreditLimit: "100", BillingDay: 15, PaymentDueDays: 20})
	if err != nil {
		t.Fatal(err)
	}
	var got string
	if err := pool.QueryRow(context.Background(), `SELECT user_id FROM accounts WHERE id = $1`, resp.CreditCardId).Scan(&got); err != nil {
		t.Fatal(err)
	}
	if got != b.id {
		t.Errorf("new card account belongs to %s, want %s", got, b.id)
	}
}

func TestTwoUsersImportSameLoanFile(t *testing.T) {
	s, pool := newTestServer(t)
	a, b := seedUser(t, pool), seedUser(t, pool)
	file, number := sha(), uuid.NewString()[:20]
	importAs := func(u *actor) error {
		_, err := s.ImportLoan(context.Background(), &finance.ImportLoanRequest{
			UserId: u.id, AccountNumber: number, AccountName: "Loan", BookedOn: "2026-01-01", Amount: "1000", Deducted: "10",
			DailyRate: "0.001", ScheduleName: "Loan plan", FileSha256: file, SourceAccountId: u.bank,
			Installments: []*finance.Installment{{DueDate: "2026-02-01", Amount: "500"}},
		})
		return err
	}
	if err := importAs(a); err != nil {
		t.Fatalf("A: %v", err)
	}
	if err := importAs(b); err != nil {
		t.Fatalf("B imports the same file: %v", err)
	}
	if err := importAs(a); status.Code(err) != codes.AlreadyExists {
		t.Errorf("A again: %v, want AlreadyExists", err)
	}
}
