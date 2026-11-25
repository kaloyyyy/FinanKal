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
