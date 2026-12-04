-- One-time: attach the owner's existing user row to their Auth0 login, so the data they already have shows up
-- when they sign in. Run as the database owner, BEFORE their first sign-in:
--   psql "$DATABASE_URL" -v subject='auth0|...' -v user_id='bcc539f6-fc94-4a2e-9ce6-3c03c0560204' [-v email='me@example.com' ] -f db/link_owner.sql
-- It refuses, changing nothing, if that subject already belongs to some user or the row is already linked.
\set ON_ERROR_STOP on
\if :{?email}
\else
  \set email ''
\endif
-- psql variables are not expanded inside $$ ... $$, so pass them in as settings.
SELECT set_config('link.subject', :'subject', false), set_config('link.user_id', :'user_id', false),
       set_config('link.email', :'email', false) \gset

DO $$
DECLARE
    s   text := current_setting('link.subject');
    uid uuid := current_setting('link.user_id')::uuid;
    holder uuid;
BEGIN
    SELECT id INTO holder FROM users WHERE auth_subject = s;
    IF holder = uid THEN
        RAISE EXCEPTION 'User % is already linked to this login; nothing changed.', uid;
    END IF;
    IF holder IS NOT NULL THEN
        RAISE EXCEPTION 'Subject % already belongs to user % (a different user, created by signing in before linking). If that is a new, empty user: confirm it owns no data (accounts, transactions), DELETE FROM users WHERE id = ''%'', then run this script again.', s, holder, holder;
    END IF;
    IF EXISTS (SELECT 1 FROM users WHERE id = uid AND auth_subject IS NOT NULL) THEN
        RAISE EXCEPTION 'User % is already linked to a login; nothing changed.', uid;
    END IF;
    UPDATE users SET auth_subject = s, email = COALESCE(NULLIF(current_setting('link.email'), ''), email) WHERE id = uid;
    IF NOT FOUND THEN
        RAISE EXCEPTION 'No user %', uid;
    END IF;
END $$;
