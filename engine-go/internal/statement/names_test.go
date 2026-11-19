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
