-- A fifth due rule, Maya Black's:
--   DAYS_SKIP_HOLIDAY payment_due_days calendar days after the statement date, or the next business day
--   when that's a weekend or a regular holiday
BEGIN;

ALTER TABLE credit_cards DROP CONSTRAINT IF EXISTS credit_cards_due_rule_check;
ALTER TABLE credit_cards ADD CONSTRAINT credit_cards_due_rule_check
    CHECK (due_rule IN ('DAYS', 'DAY_OF_MONTH', 'BUSINESS_DAYS', 'DAYS_SKIP_WEEKEND', 'DAYS_SKIP_HOLIDAY'));

COMMIT;
