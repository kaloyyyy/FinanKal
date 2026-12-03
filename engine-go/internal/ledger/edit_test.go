package ledger

import (
	"testing"

	"github.com/google/uuid"
)

func TestCheckEdit(t *testing.T) {
	a, b := Entry{ID: uuid.New(), Type: DEBIT}, Entry{ID: uuid.New(), Type: CREDIT}
	current := []TransactionEntry{{ID: a.ID}, {ID: b.ID}}
	for name, c := range map[string]struct {
		edited []Entry
		ok     bool
	}{
		"unchanged":     {[]Entry{a, b}, true},
		"fee added":     {[]Entry{a, b, {Type: DEBIT}}, true},
		"credit added":  {[]Entry{a, b, {Type: CREDIT}}, false},
		"entry removed": {[]Entry{a, {Type: DEBIT}}, false},
		"entry twice":   {[]Entry{a, a, b}, false},
		"unknown entry": {[]Entry{a, b, {ID: uuid.New(), Type: DEBIT}}, false},
	} {
		if err := checkEdit(current, c.edited); (err == nil) != c.ok {
			t.Errorf("%s: got %v", name, err)
		}
	}
}
