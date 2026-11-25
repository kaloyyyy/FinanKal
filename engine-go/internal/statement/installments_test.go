package statement

import (
	"slices"
	"testing"
	"time"

	"github.com/google/uuid"
	"github.com/shopspring/decimal"
)

func TestMatchInstallments(t *testing.T) {
	day := func(month time.Month, d int) time.Time { return time.Date(2026, month, d, 0, 0, 0, 0, time.UTC) }
	big, small := uuid.New(), uuid.New()
	pay := func(plan uuid.UUID, due time.Time, amount string) installment {
		return installment{id: uuid.New(), plan: plan, due: due, amount: decimal.RequireFromString(amount)}
	}
	pending := []installment{
		pay(big, day(12, 4), "3723.50"), pay(small, day(12, 4), "943.37"),
		pay(big, day(12, 34), "3723.50"), pay(small, day(12, 34), "943.37"), // 3 Jan
	}

	for _, c := range []struct {
		name   string
		amount string
		date   time.Time
		want   []uuid.UUID
	}{
		{"both loans due that day", "4666.87", day(11, 25), []uuid.UUID{pending[0].id, pending[1].id}},
		{"one loan alone", "943.37", day(11, 25), []uuid.UUID{pending[1].id}},
		{"amount matches nothing", "4000.00", day(11, 25), nil},
		{"due too far ahead", "4666.87", day(10, 1), nil},
	} {
		got := matchInstallments(pending, c.date, decimal.RequireFromString(c.amount))
		if !slices.Equal(got, c.want) {
			t.Errorf("%s: got %v, want %v", c.name, got, c.want)
		}
	}
}
