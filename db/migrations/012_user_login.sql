-- Login: Auth0 identity on users, every transaction owned, installment plans deleted with their user,
-- and loan files unique per user instead of globally (two users may import the same file).
BEGIN;

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS auth_subject varchar(255) UNIQUE,
    ADD COLUMN IF NOT EXISTS email        varchar(255),
    ADD COLUMN IF NOT EXISTS disabled_at  timestamptz;

UPDATE transactions t
SET user_id = (SELECT a.user_id FROM entries e JOIN accounts a ON a.id = e.account_id
               WHERE e.transaction_id = t.id LIMIT 1)
WHERE t.user_id IS NULL;

DO $$
DECLARE n bigint;
BEGIN
    SELECT count(*) INTO n FROM transactions WHERE user_id IS NULL;
    IF n > 0 THEN
        RAISE EXCEPTION '% transactions still have no user_id after the backfill', n;
    END IF;
END $$;

ALTER TABLE transactions ALTER COLUMN user_id SET NOT NULL;

-- The constraint names are looked up, since older databases may not use the defaults.
DO $$
DECLARE c text;
BEGIN
    FOR c IN SELECT conname FROM pg_constraint
             WHERE conrelid = 'scheduled_transactions'::regclass AND contype = 'f'
               AND conkey = ARRAY[(SELECT attnum FROM pg_attribute WHERE attrelid = 'scheduled_transactions'::regclass AND attname = 'user_id')]
    LOOP
        EXECUTE format('ALTER TABLE scheduled_transactions DROP CONSTRAINT %I', c);
    END LOOP;
    FOR c IN SELECT conname FROM pg_constraint
             WHERE conrelid = 'loans'::regclass AND contype = 'u'
               AND conkey = ARRAY[(SELECT attnum FROM pg_attribute WHERE attrelid = 'loans'::regclass AND attname = 'file_sha256')]
    LOOP
        EXECUTE format('ALTER TABLE loans DROP CONSTRAINT %I', c);
    END LOOP;
END $$;

ALTER TABLE scheduled_transactions
    ADD CONSTRAINT scheduled_transactions_user_id_fkey FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;

CREATE INDEX IF NOT EXISTS idx_scheduled_transactions_user_id ON scheduled_transactions (user_id);

COMMIT;
