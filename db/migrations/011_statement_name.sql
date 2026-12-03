-- The user's name as bank statements print it ("Juan Dela" also matches "Juan Dela Cruz"). A transfer row
-- naming them may carry a ₱10–15 fee and still be joined to the other account's row. NULL turns that off.
BEGIN;

ALTER TABLE users ADD COLUMN IF NOT EXISTS statement_name VARCHAR(255);

COMMIT;
