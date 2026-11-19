package statement

import "testing"

func TestNamesMariBankBySeaBankCode(t *testing.T) {
	cases := []struct {
		description string
		want        bool
	}{
		{"Sent via InstaPay POB IBFT BN-20260325- SEA ****2043 01807052 IBTW", true},
		{"Payment to Lawson Sea Oil 123", false},
	}
	for _, c := range cases {
		if got := names(c.description, "MARIBANK"); got != c.want {
			t.Errorf("names(%q, MARIBANK) = %v, want %v", c.description, got, c.want)
		}
	}
}

func TestLearnedCategoryNeedsAClearMajority(t *testing.T) {
	l := learned{
		learnedKey("Ricardo (Transfer)", true):                {accounts: map[string]int{"Utilities": 2}, unlabeled: 1},
		learnedKey("Transfer from 0915 to 09167175191", true): {accounts: map[string]int{"Food": 3}, unlabeled: 40},
		learnedKey("Grab 12345", true):                        {accounts: map[string]int{"Food": 2, "Transportation": 1}},
	}
	for description, want := range map[string]string{
		"Ricardo (Transfer)":                       "Utilities",
		"Transfer from 09152486588 to 09999999999": "", // numbers dropped, but most such transfers are unlabelled
		"Grab 99999":                               "", // labelled two ways
		"Ricardo (Transfer) refund":                "", // a different description
	} {
		if got := l.category(description, true); got != want {
			t.Errorf("category(%q) = %q, want %q", description, got, want)
		}
	}
}

func TestMentionsAccountNumber(t *testing.T) {
	if !mentions("Received from 14606752043 9 IBTD Other Bank", "14606752043") {
		t.Error("BDO's row should mention the MariBank account number")
	}
	if mentions("Payment 0609", "0609") {
		t.Error("a card's last four is too short to count")
	}
}
