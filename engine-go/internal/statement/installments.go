package statement

import (
	"context"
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
