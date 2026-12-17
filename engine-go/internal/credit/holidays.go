package credit

import "time"

// eidHolidays are the lunar-calendar regular holidays, which are proclaimed year by year.
// shortcut: 2027 dates are estimates; correct them and add each new year once Malacañang proclaims it.
var eidHolidays = map[string]bool{
	"2026-03-20": true, "2026-05-27": true,
	"2027-03-10": true, "2027-05-17": true,
}

// isRegularHoliday reports whether t is a Philippine regular holiday (special non-working days don't count).
func isRegularHoliday(t time.Time) bool {
	switch t.Format("01-02") {
	case "01-01", "04-09", "05-01", "06-12", "11-30", "12-25", "12-30":
		return true
	}
	// National Heroes Day: the last Monday of August.
	if t.Month() == time.August && t.Weekday() == time.Monday && t.Day() > 24 {
		return true
	}
	// Maundy Thursday and Good Friday, 3 and 2 days before Easter.
	easter := easterSunday(t.Year(), t.Location())
	if t.YearDay() == easter.YearDay()-3 || t.YearDay() == easter.YearDay()-2 {
		return true
	}
	return eidHolidays[t.Format("2006-01-02")]
}

// easterSunday is the anonymous Gregorian computus.
func easterSunday(year int, loc *time.Location) time.Time {
	a, b, c := year%19, year/100, year%100
	h := (19*a + b - b/4 - (b-(b+8)/25+1)/3 + 15) % 30
	l := (32 + 2*(b%4) + 2*(c/4) - h - c%4) % 7
	n := h + l - 7*((a+11*h+22*l)/451) + 114
	return time.Date(year, time.Month(n/31), n%31+1, 0, 0, 0, 0, loc)
}
