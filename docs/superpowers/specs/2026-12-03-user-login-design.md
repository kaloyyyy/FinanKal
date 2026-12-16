# User login and per-user data access

Date: 2026-12-03. Status: awaiting approval.

## Intent

FinanKal will eventually be published for many users. People sign in, and each person can read and change only
their own financial data. Because one missed check would expose many people's money data, ownership is enforced
twice: in the engine's code and by the database itself.

## Goals

- Sign in and sign out through a hosted provider. Optional 2FA.
- Anyone can sign up with a verified email and gets an empty account.
- Every API request proves who is asking. Every account, transaction, schedule, loan, card and statement it
  touches must belong to that person, checked in code and by Postgres row-level security (RLS).
- The existing data stays under its current user id and is linked to the owner's login.
- Abuse controls: verified email, bot and brute-force protection, per-user rate limits, a way to disable a user.
- A settings page: the name printed on bank statements, export my data, delete my account.

## Non-goals

- Roles, admin screens, sharing data between users. "RBAC" here means ownership; there is one kind of user.
- Passwords, reset, email verification or 2FA in our code. The provider does these.
- A manual "add account" screen. A new user gets accounts by importing a statement or adding a card, as today.
- Deployment: hosting, TLS, secrets, backups, monitoring, privacy policy. Still needed before publishing; they
  get their own design.

## Anti-goals

- A login screen in front of an API that still answers anyone.
- Any path that falls back to a default user, or a switch that turns login off.
- A database connection that can see other users' rows because no user was set.

## Today

- No login. UI server routes hardcode one user id.
- Spring has no security library and takes the user id from the path, query or form.
- No user in the request at all: GetBalance, GetAccountSummary, GetLedgerEntries, GetTransaction,
  CreateTransaction, CreateCreditCard, RecordCreditCardTransaction, PayCreditCardStatement,
  GetCreditCardStatement.
- CreateCreditCard for a new account assigns it to `DefaultUserID` (`engine-go/internal/credit/service.go`).
- The paths reviewed that already take a user (transaction edit and delete, installments, loan update and
  delete, card settings, paikot link, chosen-account import) check ownership. Not every read query was reviewed.
- `loans.file_sha256` is unique across all users, and the loan "already imported" check matches it globally.
- Spring maps engine NOT_FOUND to 400 or 500 depending on the path, and its catch-all handler returns the raw
  exception message.
- The UI calls the API from `client.ts`, `users.ts`, `transactions.ts` and `bankStatements.ts`, each with a
  hardcoded `http://localhost:8080`. Only UI server code calls the API.
- `users.statement_name` is read by the engine but nothing in the app sets it.
- `scheduled_transactions.user_id` has no `on delete cascade`, so deleting a user fails today.
- Tables are owned by `postgres`. A table owner bypasses RLS.
- The engine uses `pgxpool` (pgx v5.8.0) directly, mostly outside transactions.

## Approaches

**Sign-in**

| | How | Trade-off |
|---|---|---|
| **A. Hosted provider (chosen)** | Provider handles login, Spring verifies its token | Outside dependency, cost per active user; we hold no passwords |
| B. Our own passwords | Spring Security with password hashes | No dependency; we build reset, verification, 2FA and protect the hashes |
| C. Login in the UI only (rejected) | Spring unchanged | Anyone reaching Spring reads anyone's data |

The owner picked A.

**Ownership enforcement**

| | How | Trade-off |
|---|---|---|
| Checks in engine code only | Two-user tests on every call | Nothing new to run; a new query without the filter leaks data |
| **Code checks plus RLS (chosen)** | Postgres hides other users' rows too | A separate database role, a per-connection user setting, slower join-based policies |

The owner picked code checks plus RLS, in this project.

## Design

```
Browser ─cookie─> SvelteKit ─Bearer token─> Spring ─gRPC + user id─> Go engine ─(app.user_id)─> Postgres (RLS)
                    │                          │                                └─> Redis
                    ├ sign-in ──> Auth0        └ checks token locally, subject → user id (cached 5 min)
                    └ renewal ~1 h ──> Auth0
Only SvelteKit is public. Spring, the engine, Postgres and Redis stay private.
```

### Auth0 (setup, no code)

- One tenant per environment: development and production. Local development uses the development tenant and
  needs internet; there is no bypass.
- A web application (the UI), an API (the audience), callback and logout URLs.
- Email verification required. Bot detection and brute-force protection on. 2FA offered, not forced.
- Refresh token rotation on, with a short reuse interval so parallel requests at expiry do not sign the user out.
- An Action adds `email`, `email_verified` and `name` to the access token under a namespaced claim.
- A machine-to-machine application allowed only to delete users, for account deletion.
- Check the free tier's monthly active user limit and paid pricing before launch.

### UI (SvelteKit, server side only)

- Authorization-code login with Auth0. Tokens live in an encrypted, httpOnly, secure, SameSite=Lax cookie and
  never reach browser JavaScript. If the tokens exceed one cookie, the library's chunking is used.
- A server hook redirects signed-out visitors to login. A sign-out control ends the session.
- Every API call goes through one function that sends the access token as `Authorization: Bearer`, including
  file uploads. The API address comes from configuration.
- The token is read per request. It is never held in a module-level variable or shared store on the server.
- Access tokens last at most 1 hour and are renewed with the refresh token in the session cookie. A session ends
  after 7 days (my call). A failed renewal sends the user to login.
- A 403 "email not verified" shows a page asking the user to verify and sign in again.
- A settings page: statement name, export, delete account (with typed confirmation).
- All hardcoded user ids are removed.

### Spring

- `spring-boot-starter-oauth2-resource-server`; check signature, issuer, audience and expiry. Signing keys are
  cached by the library.
- Everything under `/api` requires a token. Health stays open; API docs are off outside local development.
- Unverified email (`email_verified` false): 403.
- The user id comes only from the token. It is removed from paths (`/api/users/{userId}/…` becomes
  `/api/me/…`), query parameters, form fields and request bodies.
- The token's subject becomes our user id through the engine's `ResolveUser`, cached in memory for 5 minutes per
  subject (my call). The cache means one lookup per active user every 5 minutes, and a disabled user is
  stopped within 5 minutes.
- Every gRPC call carries the user id in the request message. The engine uses that field for RLS.
- Per-user rate limits, in memory: 500 requests a minute overall, 100 statement imports an hour. Over
  the limit: 429. No new dependency for this. `shortcut:` in-memory limits are per instance; move them to Redis
  when there is more than one Spring instance.
- One shared handler maps engine errors to HTTP: NOT_FOUND 404, INVALID_ARGUMENT 400, ALREADY_EXISTS 409,
  FAILED_PRECONDITION 400, PERMISSION_DENIED 403. It replaces the per-service mappings, and the UI is updated
  where it expects the old codes. Unexpected errors return a generic message; details go only to the log.
- New endpoints: `PUT /api/me/statement-name`, `GET /api/me/export`, `DELETE /api/me`.
- Logs record failed token checks, 403s, 429s and denied ids. Tokens are never logged.

### Database

Migration `012` (and `schema.sql` to match):
- `users.auth_subject varchar(255) unique` (nullable), `users.email varchar(255)`,
  `users.disabled_at timestamptz`.
- Drop the global unique constraint on `loans.file_sha256`; the "already imported" check matches the file only
  among the user's own loans.
- `scheduled_transactions.user_id` gets `on delete cascade`, and every other path from `users` to its data is
  checked for the same.
- RLS, below.

New users: `username` is the subject, `name` and `email` come from the token claims, with `name` falling back to
the email when missing. `ResolveUser` inserts with `ON CONFLICT DO NOTHING` and then reads the row, so
concurrent first requests yield one user. A disabled user gets PERMISSION_DENIED.

Linking the existing data is a one-time `UPDATE` of the owner's row, run by hand with their subject, before their
first sign-in. It is not automatic by email. If they signed in first, delete that new user (only after confirming
it owns no data), then run the update.

Sign-ins by different methods with the same email are separate users. `auth_subject` is specific to Auth0:
moving providers later means re-linking users by verified email, which is why `email` is stored.

### Row-level security

- A new role, `finankal_app`, without ownership and without `BYPASSRLS`. The engine connects as it.
  Migrations, `migrate_to_cloud.sh` and manual fixes keep using the owner. The role is created in every
  database, including the cloud one.
- Every table has RLS enabled and forced, with policies for both reading (`USING`) and writing (`WITH CHECK`):
  - by its own `user_id`: `accounts`, `transactions`, `scheduled_transactions`; `users` by `id`.
  - through `accounts` (an `EXISTS` on the account, which RLS already filters): `credit_cards`,
    `credit_card_statements`, `bank_statements`, `loans`, `category_rules`, `paikot_links`.
  - through their parent: `entries` (transaction), `credit_card_entries`, `loan_charges`,
    `scheduled_transaction_occurrences` (schedule).
  - Any table found later follows the same rule. `paikot_links` is missing from `schema.sql`; add it.
- The policies compare against `NULLIF(current_setting('app.user_id', true), '')::uuid`. No user set means no
  rows, never all rows.
- How the user is set (my call): a gRPC server interceptor puts the request message's `user_id` into the request
  context.
  The pool's `PrepareConn` hook sets `app.user_id` from that context on every acquire, to empty when there is
  none, and `AfterRelease` resets it, destroying the connection if the reset fails. Existing queries stay as
  they are.
- `ResolveUser` runs before a user is known. It uses a `SECURITY DEFINER` function owned by the table owner
  that only finds or creates a user by subject and returns its id and disabled flag.
- Account deletion and export run as the user, so RLS applies to them too.
- Columns used by the policies' joins are indexed.
- RLS does not cover Redis. Code checks still run before any cache read keyed by account or card id.

### Go engine

- The calls listed under Today gain `user_id`.
- Every id in every request is checked against that user, including calls that already carry `user_id`:
  source and target accounts, cards, statements, transactions, schedules, occurrences, linked transactions.
- Someone else's id returns NOT_FOUND (HTTP 404), the same as a missing one. This includes accounts inside a
  transaction, which today answer "all accounts must belong to the same user".
- The check runs next to the query, and before any cache read keyed only by account or card id.
- New calls: `ResolveUser`, `SetStatementName`, `ExportUserData` (JSON of all the user's rows, my call),
  `DeleteUser` (one database transaction, then the engine clears the user's Redis keys; Spring then deletes the
  Auth0 user and drops its cached lookup).
- The engine refuses to start if its database role is a superuser or can bypass RLS.
- `DefaultUserID` is removed. `engine-go/cmd/server/server_test.go` uses the same value as a card id; check it.
- The engine trusts the user Spring sends, so its port must never be public.

## Errors

- Missing, expired or invalid token: 401. The UI sends the user to login.
- Unverified email or disabled user: 403.
- Too many requests: 429 with `Retry-After`.
- Provider unreachable: sign-in fails with a message. Nothing is served unauthenticated.
- Auth0 deletion fails after our data is deleted: logged and retried by hand; the user's data is already gone,
  and signing in again would create a new empty user.

## Proof it works

- Engine tests with two users: for each call that takes an id, user B using user A's id gets NOT_FOUND and
  nothing changes, including after A's request has filled the cache.
- RLS tests, as `finankal_app`: with no user set every table returns no rows; with user B set, A's rows are not
  visible and cannot be inserted, updated or deleted, for every table.
- A connection returned to the pool keeps no user, including after a failed reset.
- Two users can import the same loan file; parallel `ResolveUser` calls give one user; a disabled user is refused.
- Deleting a user removes all their rows and no one else's.
- Spring tests: no token 401; unverified email 403; a user id supplied by the client is ignored; another user's
  id 404; over the limit 429; an unexpected error does not expose its message.
- By hand: sign up a second user, see an empty app; sign in as the owner, see the existing data; renew the token
  while several requests are in flight without being signed out.

## Order of work

The app must keep working between steps.
1. Proto, Spring, engine and UI together: `user_id` on the nine calls and engine ownership checks. The UI still
   passes the hardcoded user.
2. Migration `012`.
3. Migration `013`, the `finankal_app` role, RLS and the pool hook.
4. Engine user calls (`ResolveUser` and the settings calls).
5. UI login, sending tokens that Spring does not check yet.
6. Link the existing data, then Spring takes the user from the token, with the error handler and `/api/me` paths.
7. Rate limits.
8. The settings page.

Release: run the migration first, then deploy engine, API and UI together. Publish only when all steps are done.

## Setup the owner does

The Auth0 items above. Client ids, secrets, domain and audience go in uncommitted env files. The
`finankal_app` password goes in the engine's env file.

## Left to the builder

The SvelteKit auth library (check current docs), the exact Auth0 Action, the export's shape beyond "all the
user's rows", and the full list of tables and foreign keys from `schema.sql` and the migrations.

## Revisit as it grows

- Several Spring instances: move rate limits to Redis.
- Existing shortcuts that get expensive with many active users: loan interest recalculated on every payables
  read, the account page loading all of a user's transactions.
- Slow imports: move them to a background queue.
