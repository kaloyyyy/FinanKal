package statement

import (
	"slices"
	"testing"
	"time"

	"github.com/google/uuid"
	"github.com/shopspring/decimal"
)

func TestBilledInstallments(t *testing.T) {
	nov23 := time.Date(2026, time.November, 23, 0, 0, 0, 0, time.UTC)
	row := func(description, amount string) Row {
		return Row{Date: nov23, Description: description, Amount: decimal.RequireFromString(amount), MoneyOut: true}
	}
	got := billedInstallments([]Row{
		row("Instalment Interest (07/12) [8628521]", "62.27"),
		row("Instalment Principal (06/12) [8782672]", "1308.81"),
		row("Instalment Principal (07/12) [8628521]", "555.02"),
		row("Instalment Interest (06/12) [8782672]", "172.87"),
		row("Instalment Interest (00/12) [9000001]", "59.13"), // before the first installment
		row("Instalment Processing Fee 250", "250"),
	})
	want := []billedInstallment{
		{ref: "8628521", number: 7, term: 12, date: nov23, amount: decimal.RequireFromString("617.29")},
		{ref: "8782672", number: 6, term: 12, date: nov23, amount: decimal.RequireFromString("1481.68")},
	}
	if len(got) != len(want) {
		t.Fatalf("got %d installments %v, want %v", len(got), got, want)
	}
	for i := range want {
		if got[i].ref != want[i].ref || got[i].number != want[i].number || got[i].term != want[i].term ||
			!got[i].date.Equal(want[i].date) || !got[i].amount.Equal(want[i].amount) {
			t.Errorf("installment %d = %+v, want %+v", i, got[i], want[i])
		}
	}
}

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
