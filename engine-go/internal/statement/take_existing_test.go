package statement

import (
	"testing"
	"time"

	"github.com/shopspring/decimal"
)

// GCash → Maya typed from the sender's side books ₱7,515 as arriving; Maya's statement says ₱7,500 arrived.
func TestTakeExistingMatchesATransferThatIncludesTheFee(t *testing.T) {
	day := time.Date(2026, 2, 11, 0, 0, 0, 0, time.UTC)
	row := Row{Date: day, Amount: decimal.NewFromInt(7500)}

	existing := []*existingRow{{day: day, amount: decimal.NewFromInt(7515), transfer: true}}
	if !takeExisting(existing, row) {
		t.Fatal("a transfer ₱15 over the statement row should count as the same movement")
	}
	if takeExisting([]*existingRow{{day: day, amount: decimal.NewFromInt(7525), transfer: true}}, row) {
		t.Fatal("₱25 over isn't a transfer fee")
	}
	if takeExisting([]*existingRow{{day: day, amount: decimal.NewFromInt(7515)}}, row) {
		t.Fatal("a row that isn't a transfer between accounts must not match with a fee")
	}
}

// MariBank's app dates a card purchase the day it was made; the e-statement, the day it posted.
func TestTakePostedMatchesACardPurchaseAcrossItsPostingDate(t *testing.T) {
	day := func(d int) time.Time { return time.Date(2026, 12, d, 0, 0, 0, 0, time.UTC) }
	amount := decimal.NewFromInt(33)
	shot := func(d int, payee string) *existingRow {
		return &existingRow{day: day(d), amount: amount, moneyOut: true, description: payee, source: madeDate}
	}
	row := Row{Date: day(10), Description: "DRUGSTORE", Amount: amount, MoneyOut: true}

	// The same payee wins over a closer date, and each purchase is used once.
	closer, same := shot(9, "TRAIN"), shot(7, "DRUGSTORE")
	existing := []*existingRow{closer, same}
	if got := takePosted(existing, row, true); got != same {
		t.Fatalf("got %+v, want the drugstore purchase", got)
	}
	if got := takePosted(existing, row, true); got != closer {
		t.Fatalf("got %+v, want the remaining purchase", got)
	}
	if got := takePosted(existing, row, true); got != nil {
		t.Fatalf("got %+v, want nothing left", got)
	}

	// Too long ago, made after it posted, and a row from neither source.
	byHand := shot(8, "DRUGSTORE")
	byHand.source = ""
	if got := takePosted([]*existingRow{shot(4, "DRUGSTORE"), shot(11, "DRUGSTORE"), byHand}, row, true); got != nil {
		t.Fatalf("got %+v, want no match", got)
	}

	// The other way round: the e-statement came first, then a screenshot of the same purchase.
	statement := &existingRow{day: day(12), amount: amount, moneyOut: true, description: "DRUGSTORE", source: postedDate}
	if got := takePosted([]*existingRow{statement}, row, false); got != statement {
		t.Fatalf("got %+v, want the e-statement's row", got)
	}
}

// The e-statement's monthly interest row is only what the daily screenshot rows missed.
func TestMonthlyInterestLeftSubtractsTheDailyRows(t *testing.T) {
	nov := time.Date(2026, 11, 30, 0, 0, 0, 0, time.UTC)
	row := Row{Date: nov, Amount: decimal.RequireFromString("21.51")}
	daily := func(day int, amount string) *existingRow {
		return &existingRow{day: time.Date(2026, 11, day, 0, 0, 0, 0, time.UTC),
			amount: decimal.RequireFromString(amount), description: "Savings Interest (Interest)"}
	}

	if got := monthlyInterestLeft(nil, row); !got.Equal(row.Amount) {
		t.Fatalf("with no daily rows all of it is new, got %s", got)
	}
	if got := monthlyInterestLeft([]*existingRow{daily(1, "0.10"), daily(2, "0.10")}, row); !got.Equal(decimal.RequireFromString("21.31")) {
		t.Fatalf("got %s", got)
	}
	if got := monthlyInterestLeft([]*existingRow{daily(1, "21.51")}, row); !got.IsZero() {
		t.Fatalf("fully covered should leave nothing, got %s", got)
	}
}
