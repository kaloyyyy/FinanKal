package statement

import (
	"context"
	"fmt"
	"regexp"
	"strconv"
	"time"

	"github.com/google/uuid"
	"github.com/jackc/pgx/v5"
	"github.com/shopspring/decimal"
)

// How far past a repayment's date an installment may be due and still count as paid by it.
const installmentWindowDays = 45

// installment is a pending installment of one of a loan's plans.
type installment struct {
	id, plan uuid.UUID
	due      time.Time
	amount   decimal.Decimal
}

// matchInstallments picks the installments a repayment paid: the earliest due dates, taken whole, that add up
// to amount; else the one plan's next installment that equals it, if only one does. pending is oldest first.
// Returns nil rather than guess.
func matchInstallments(pending []installment, date time.Time, amount decimal.Decimal) []uuid.UUID {
	last := calendarDate(date).AddDate(0, 0, installmentWindowDays)
	total := decimal.Zero
	var ids []uuid.UUID
	for i, p := range pending {
		if calendarDate(p.due).After(last) {
			break
		}
		total, ids = total.Add(p.amount), append(ids, p.id)
		wholeDate := i+1 == len(pending) || !pending[i+1].due.Equal(p.due)
		if wholeDate && total.Equal(amount) {
			return ids
		}
	}

	seen := map[uuid.UUID]bool{}
	var single []uuid.UUID
	for _, p := range pending {
		if seen[p.plan] {
			continue
		}
		seen[p.plan] = true
		if !calendarDate(p.due).After(last) && p.amount.Equal(amount) {
			single = append(single, p.id)
		}
	}
	if len(single) == 1 {
		return single
	}
	return nil
}

// payInstallments marks the installments that transaction txID paid into the loan, all sharing that one
// transaction. It returns how many it marked.
func payInstallments(ctx context.Context, tx pgx.Tx, userID, loanID, txID uuid.UUID, row Row) (int, error) {
	rows, err := tx.Query(ctx, `
		SELECT o.id, s.id, o.scheduled_date, o.amount
		FROM scheduled_transaction_occurrences o
		JOIN scheduled_transactions s ON s.id = o.scheduled_transaction_id
		WHERE s.destination_account_id = $1 AND s.user_id = $2 AND s.active
		  AND o.status = 'PENDING' AND o.amount IS NOT NULL
		ORDER BY o.scheduled_date, s.id
		FOR UPDATE OF o
	`, loanID, userID)
	if err != nil {
		return 0, err
	}
	pending, err := pgx.CollectRows(rows, func(r pgx.CollectableRow) (installment, error) {
		var p installment
		err := r.Scan(&p.id, &p.plan, &p.due, &p.amount)
		return p, err
	})
	if err != nil {
		return 0, err
	}
	ids := matchInstallments(pending, row.Date, row.Amount)
	for _, id := range ids {
		if _, err := tx.Exec(ctx, `UPDATE scheduled_transaction_occurrences SET status = 'COMPLETED', transaction_id = $2 WHERE id = $1`,
			id, txID); err != nil {
			return 0, err
		}
	}
	return len(ids), nil
}

// A UnionBank card statement bills each installment of a plan in two lines, "Instalment Principal (06/12)
// [8782672]" and "Instalment Interest (06/12) [8782672]": the 6th of plan 8782672's 12. (00/12) is only the
// interest up to the first statement, before any installment.
var cardInstallmentLine = regexp.MustCompile(`^Instal{1,2}ment (?:Principal|Interest) \((\d{1,3})/(\d{1,3})\) \[(\w+)\]`)

// billedInstallment is one installment a card statement bills: its lines added up.
type billedInstallment struct {
	ref          string
	number, term int
	date         time.Time
	amount       decimal.Decimal
}

// billedInstallments adds up a card statement's installment lines per plan and installment, in statement order.
func billedInstallments(rows []Row) []billedInstallment {
	var out []billedInstallment
	at := map[string]int{}
	for _, r := range rows {
		m := cardInstallmentLine.FindStringSubmatch(r.Description)
		if m == nil || !r.MoneyOut {
			continue
		}
		number, _ := strconv.Atoi(m[1])
		term, _ := strconv.Atoi(m[2])
		if number == 0 || number > term {
			continue // the interest before the first installment
		}
		key := fmt.Sprintf("%s|%d|%d", m[3], number, term)
		i, ok := at[key]
		if !ok {
			i, at[key] = len(out), len(out)
			out = append(out, billedInstallment{ref: m[3], number: number, term: term, date: calendarDate(r.Date)})
		}
		out[i].amount = out[i].amount.Add(r.Amount)
	}
	return out
}

// dateCardPlans lines each card plan up with the statement that bills one of its installments: that installment
// is dated the statement's day and the plan's other pending ones a month apart from it, so each is due with the
// bill that has it and is marked paid with that bill. The plan is the card's one with that term and an
// installment of that amount. A line that finds no such plan, or more than one, comes back as a warning.
func dateCardPlans(ctx context.Context, tx pgx.Tx, userID, cardID uuid.UUID, rows []Row) ([]string, error) {
	var warnings []string
	for _, b := range billedInstallments(rows) {
		found, err := tx.Query(ctx, `
			SELECT s.id
			FROM scheduled_transactions s
			JOIN scheduled_transaction_occurrences o ON o.scheduled_transaction_id = s.id
			WHERE s.user_id = $1 AND s.destination_account_id = $2 AND s.active
			GROUP BY s.id
			HAVING MAX(o.installment_number) = $3 AND bool_or(o.amount = $4)
		`, userID, cardID, b.term, b.amount)
		if err != nil {
			return nil, err
		}
		plans, err := pgx.CollectRows(found, pgx.RowTo[uuid.UUID])
		if err != nil {
			return nil, err
		}
		if len(plans) != 1 {
			warnings = append(warnings, fmt.Sprintf("%s · installment %02d/%02d [%s] · ₱%s matches no single %d-month installment plan on this card, so no plan was lined up with it.",
				b.date.Format("2 Jan 2006"), b.number, b.term, b.ref, b.amount.StringFixed(2), b.term))
			continue
		}
		if _, err := tx.Exec(ctx, `
			UPDATE scheduled_transaction_occurrences
			SET scheduled_date = ($3::date + make_interval(months => installment_number - $2))::date
			WHERE scheduled_transaction_id = $1 AND status = 'PENDING' AND installment_number IS NOT NULL
		`, plans[0], b.number, b.date); err != nil {
			return nil, err
		}
	}
	return warnings, nil
}
