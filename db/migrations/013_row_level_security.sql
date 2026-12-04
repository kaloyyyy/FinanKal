-- Row-level security: the engine connects as finankal_app, and every table only shows the rows of the user
-- named in app.user_id (set per connection by the engine). No user set means no rows. Safe to re-run.
-- Set the role's password separately: ALTER ROLE finankal_app PASSWORD '...'.
BEGIN;

DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'finankal_app') THEN
        CREATE ROLE finankal_app LOGIN;
    END IF;
END $$;

GRANT USAGE ON SCHEMA public TO finankal_app;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO finankal_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO finankal_app;

CREATE OR REPLACE FUNCTION app_user_id() RETURNS uuid
    LANGUAGE sql STABLE
AS $$ SELECT NULLIF(current_setting('app.user_id', true), '')::uuid $$;

-- The engine finds or creates the signed-in user before it knows who they are, so this runs as its owner and is
-- the only way the engine role can insert into users. FORCE row-level security applies to table owners too, so the
-- function only works if its owner is a superuser or has BYPASSRLS; the check below enforces that.
CREATE OR REPLACE FUNCTION resolve_user(p_subject text, p_email text, p_name text)
RETURNS TABLE (user_id uuid, disabled boolean) LANGUAGE sql SECURITY DEFINER SET search_path = public, pg_temp AS $$
  INSERT INTO users (name, username, auth_subject, email)
  VALUES (COALESCE(NULLIF(p_name, ''), NULLIF(p_email, ''), p_subject), p_subject, p_subject, NULLIF(p_email, ''))
  ON CONFLICT DO NOTHING;
  SELECT id, disabled_at IS NOT NULL FROM users WHERE auth_subject = p_subject;
$$;
REVOKE ALL ON FUNCTION resolve_user(text, text, text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION resolve_user(text, text, text) TO finankal_app;

DO $$
DECLARE
    fn_owner text;
BEGIN
    SELECT r.rolname INTO fn_owner
    FROM pg_proc p JOIN pg_roles r ON r.oid = p.proowner
    WHERE p.oid = 'resolve_user(text, text, text)'::regprocedure AND NOT (r.rolsuper OR r.rolbypassrls);
    IF fn_owner IS NOT NULL THEN
        RAISE EXCEPTION 'resolve_user is owned by %, which is neither a superuser nor BYPASSRLS, so row-level security would block it; run ALTER FUNCTION resolve_user(text, text, text) OWNER TO <a superuser or BYPASSRLS role>', fn_owner;
    END IF;
END $$;

-- One policy per table. Rows without their own user_id follow the parent rows the user can already see.
DO $$
DECLARE
    t record;
BEGIN
    FOR t IN SELECT * FROM (VALUES
        ('users',                  'id = app_user_id()'),
        ('accounts',               'user_id = app_user_id()'),
        ('transactions',           'user_id = app_user_id()'),
        ('scheduled_transactions', 'user_id = app_user_id()'),
        ('credit_cards',           'EXISTS (SELECT 1 FROM accounts a WHERE a.id = credit_cards.id) AND EXISTS (SELECT 1 FROM accounts a WHERE a.id = clearing_account_id)'),
        ('credit_card_statements', 'EXISTS (SELECT 1 FROM credit_cards c WHERE c.id = credit_card_id)'),
        ('credit_card_entries',    'EXISTS (SELECT 1 FROM credit_card_statements s WHERE s.id = statement_id)'),
        ('bank_statements',        'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('loans',                  'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('loan_charges',           'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('category_rules',         'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('paikot_links',           'EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id) AND EXISTS (SELECT 1 FROM accounts a WHERE a.id = card_id)'),
        ('entries',                'EXISTS (SELECT 1 FROM transactions t WHERE t.id = transaction_id) AND EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)'),
        ('scheduled_transaction_occurrences', 'EXISTS (SELECT 1 FROM scheduled_transactions s WHERE s.id = scheduled_transaction_id)')
    ) AS v(tbl, p)
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', t.tbl);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', t.tbl);
        EXECUTE format('DROP POLICY IF EXISTS owner ON %I', t.tbl);
        EXECUTE format('CREATE POLICY owner ON %I FOR ALL USING (%s) WITH CHECK (%s)', t.tbl, t.p, t.p);
    END LOOP;
END $$;

-- A table added later without a policy must fail this migration, not silently stay open.
DO $$
DECLARE
    missing text;
BEGIN
    SELECT string_agg(c.relname, ', ') INTO missing
    FROM pg_class c JOIN pg_namespace n ON n.oid = c.relnamespace
    WHERE n.nspname = 'public' AND c.relkind = 'r' AND (NOT c.relrowsecurity OR NOT c.relforcerowsecurity);
    IF missing IS NOT NULL THEN
        RAISE EXCEPTION 'tables without forced row-level security: %', missing;
    END IF;
END $$;

COMMIT;
