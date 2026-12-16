# User Login and Per-User Data Access Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** People sign in through Auth0 and can read and change only their own data, enforced in engine code and by Postgres row-level security.

**Architecture:** SvelteKit does the Auth0 login on the server and sends the access token to Spring. Spring verifies it, turns its subject into our user id through the engine (cached 5 min), and passes that id on every gRPC call. The engine checks ownership in code. A gRPC interceptor also puts the request's `user_id` into the context, and a pool hook sets it as `app.user_id` on each database connection, where RLS policies filter every table.

**Tech Stack:** Go (pgx v5.8.0, gRPC), Spring Boot 3.5.15 / Java 21 (spring-security oauth2 resource server), SvelteKit 2 / Svelte 5 (`openid-client` v6, `jose`, `vitest`), Postgres 16, Auth0.

**Spec:** `docs/superpowers/specs/2026-12-03-user-login-design.md`

## Global Constraints

- Another user's id behaves exactly like an id that doesn't exist: same gRPC code and message, same HTTP status and body, nothing changes.
- No default user, and no setting that turns login off.
- Access tokens last at most 1 hour. A session ends 7 days after sign-in.
- Spring caches subject → user id for 5 minutes.
- Rate limits per user: 500 requests a minute, 100 statement-import requests an hour (one `POST /api/bank-statements/import` = one import).
- Token claims use the namespace `https://finankal/`: `email`, `email_verified`, `name`.
- Engine errors → HTTP: NOT_FOUND 404, INVALID_ARGUMENT 400, ALREADY_EXISTS 409, FAILED_PRECONDITION 400, PERMISSION_DENIED 403, anything else 500 with a generic message.
- Tokens never reach browser JavaScript, are never logged, and are never kept in module-level state on the server.
- Only SvelteKit is public. Spring, the engine, Postgres and Redis stay private.
- The engine's database role never bypasses RLS. The engine refuses to start if it does.
- Owner rules: ask before running any build, test or lint command; one commit per task on `main` through WSL git, no push, no branches; run `graphify update .` after code changes.
- Integration tests: `TEST_DATABASE_URL` points at a throwaway superuser database loaded from `db/schema.sql`. App-role tests connect to the same URL with `options=-c role=finankal_app` added.
- Known limit: after account deletion, a token that is still valid (up to 1 hour, on another device) can recreate an empty user row.

## Review Focus

1. **Parallel requests at token expiry** (several tabs, or a page loading many things): exactly one refresh per session per server, with no sign-out. Test: `refreshOnce` in Task 5.
2. **A pooled connection keeps the previous request's user:** the next request without a user must see no rows. Test: `TestConnectionForgetsUser` in Task 3.
3. **A data query from a call with no `user_id`** (HealthCheck, ResolveUser, a new RPC that forgets the field) sees nothing. Test: `TestNoUserSeesNoRows` in Task 3.
4. **The owner signs in before linking:** the link script refuses, and the runbook says how to recover. Test: `link_owner.sql` refusal check in Task 6.
5. **An unverified user uploads statements:** 403 before any parsing or engine call. Test: `unverifiedImportGives403BeforeParsing` in Task 6.

---

### Task 1: Engine checks the user on every call

**Files:**
- Modify: `proto/finance.proto` (9 request messages)
- Modify: `engine-go/cmd/server/server.go` (handlers for those 9)
- Modify: `engine-go/internal/ledger/service.go`
- Modify: `engine-go/internal/credit/service.go`, `transaction.go`, `payment.go`, `models.go`
- Modify: `engine-go/internal/schedule/repository.go` (`PayCardInstallment`)
- Modify: `api-spring/.../service/{AccountService,LedgerEntryService,CreditCardService,TransactionService}.java`, `mapper/TransactionMapper.java`, `controller/{AccountController,LedgerEntryController,CreditCardController,TransactionController}.java`
- Modify: `finankal-ui/src/lib/server/api/{accounts,transactions}.ts` and their callers
- Modify: existing `*_test.go` callers of changed signatures
- Create: `engine-go/cmd/server/ownership_integration_test.go`

**Interfaces:**
- Produces (proto): `string user_id` added as the next free field to `GetBalanceRequest` (2), `GetAccountSummaryRequest` (2), `GetLedgerEntriesRequest` (2), `GetTransactionRequest` (2), `CreateTransactionRequest` (4), `CreateCreditCardRequest` (6), `RecordCreditCardTransactionRequest` (5), `PayCreditCardStatementRequest` (6), `GetCreditCardStatementRequest` (2).
- Produces (Go):
  - `ledger.(*Service).CreateTransaction(ctx, userID uuid.UUID, description string, entries []Entry, occurredAt *time.Time) (uuid.UUID, error)`
  - `GetBalance`, `GetAccountSummary`, `GetLedgerEntries`: `(ctx, userID, accountID uuid.UUID)`
  - `GetTransaction(ctx, userID, transactionID uuid.UUID)`
  - private `ownAccount(ctx, userID, accountID uuid.UUID) error`, which returns `pgx.ErrNoRows` when the account isn't the user's
  - `credit.(*Service).CreateCreditCard(ctx, userID, accountID uuid.UUID, accountName string, creditLimit decimal.Decimal, billingDay, paymentDueDays int) (uuid.UUID, error)`
  - `credit.CreditCardTransactionRequest.UserID`, `credit.CreditCardPaymentRequest.UserID` (`uuid.UUID`)
  - `credit.(*Service).GetStatement(ctx, userID, statementID uuid.UUID)`
  - `newTestServer(t *testing.T) (*Server, *pgxpool.Pool)`, wired like `main.go`. It skips without `TEST_DATABASE_URL` and uses Redis when `TEST_REDIS_ADDR` is set.
- Produces (Spring, temporary until Task 6): the affected endpoints take `@RequestParam UUID userId`, like `PUT /api/transactions/{id}` does today.

- [ ] **Step 1: Write the failing test** `TestOtherUsersIDsLookMissing` in `ownership_integration_test.go`. Run it as the superuser so RLS (Task 3) can't hide a missing code check. Say so in a comment.

```go
// Seed through the server's own RPCs: user A gets a bank account, an expense account, a transaction,
// a card with a statement (RecordCreditCardTransaction), a loan account with an installment schedule,
// and a paikot link. User B gets a bank account and one schedule of their own.
// Each case calls an RPC first as A (filling the cache), then as B with A's id, then as B with uuid.New().
for _, c := range cases { // one case per RPC that takes an id; see the list below
	_ = c.call(a, c.aID) // fills the cache
	before := snapshot(t, pool, a) // A's balances, transaction count and schedule state
	errOther := c.call(b, c.aID)
	errMissing := c.call(b, uuid.NewString())
	if status.Code(errOther) != status.Code(errMissing) || status.Convert(errOther).Message() != status.Convert(errMissing).Message() {
		t.Errorf("%s: other user's id %v, missing id %v", c.name, errOther, errMissing)
	}
	if after := snapshot(t, pool, a); !reflect.DeepEqual(before, after) {
		t.Errorf("%s changed user A's data", c.name)
	}
}
```

Cases: GetBalance, GetAccountSummary, GetLedgerEntries, GetTransaction, CreateTransaction (B's bank with A's expense), UpdateTransaction, DeleteTransaction, CreateCreditCard (A's card account), RecordCreditCardTransaction, PayCreditCardStatement (A's card and statement, B's bank), GetCreditCardStatement, GetLoan, UpdateLoan, DeleteLoan, UpdateCreditCard, SetPaikotLink, CreateInstallments (A's loan account), UpdateInstallments, DeleteInstallments, PayInstallment (A's occurrence), PayInstallment (B's occurrence linked to A's transaction id), ImportBankStatement (A's account id).

Also `TestNewCardAccountBelongsToCaller`: CreateCreditCard as B with no account id. The new account's `user_id` is B.

- [ ] **Step 2: Run it to verify it fails.** With the owner's OK:
  `wsl.exe -d ubuntu --cd /home/kaloy/dev/FinanKal/engine-go -- env TEST_DATABASE_URL=… go test ./cmd/server -run 'OtherUsersIDs|NewCardAccount' -v`
  Expected: it fails to compile (no `UserId` field), or fails on GetBalance.
- [ ] **Step 3: Add `user_id` to the 9 messages** and regenerate with `protoc` as `dev.sh build_engine` does.
- [ ] **Step 4: Implement the Go signatures above.**
  - Check ownership before any cache read.
  - Any foreign account in Create/UpdateTransaction returns `pgx.ErrNoRows`, replacing "all accounts must belong to the same user".
  - `validatePaymentAccount` returns `pgx.ErrNoRows` when the owner differs, and keeps `ErrInvalidPaymentAccount` for the wrong type.
  - Delete `DefaultUserID`. The literal in `server_test.go` is only a card id; leave it.
  - In `PayCardInstallment`, the linked-transaction lock becomes `SELECT 1 FROM transactions WHERE id=$1 AND user_id=$2 FOR UPDATE`. No row returns `pgx.ErrNoRows`.
  - Update the callers in the existing `*_test.go` files.
- [ ] **Step 5: Spring and UI pass the user.** Each of the 9 endpoints takes `@RequestParam UUID userId` and sets it on the request. UI `getAccount`, `getAccountBalance`, `getLedgerEntries`, `createTransaction` and `getTransaction` take `userId` first and add `?userId=`. Their callers pass their existing `USER_ID`.
- [ ] **Step 6: Run the test to verify it passes.** Same command as Step 2, then `go test ./...`. Expected: PASS.
- [ ] **Step 7: Commit:** `git add -A proto engine-go api-spring finankal-ui && git commit -m "Check the user on every engine call"`

### Task 2: Migration 012 and per-user loan files

**Files:**
- Create: `db/migrations/012_user_login.sql`
- Modify: `db/schema.sql` (same changes, plus the missing `paikot_links` table from `007_paikot_links.sql`)
- Modify: `engine-go/internal/loan/service.go` (`Import`'s "already imported" query)
- Test: `engine-go/cmd/server/ownership_integration_test.go`

**Interfaces:**
- Produces: `users.auth_subject varchar(255) unique`, `users.email varchar(255)`, `users.disabled_at timestamptz`, all nullable. `transactions.user_id` becomes NOT NULL. `scheduled_transactions.user_id` gets `on delete cascade`. `loans.file_sha256` is no longer unique. Index `idx_scheduled_transactions_user_id`.

- [ ] **Step 1: Write the failing test** `TestTwoUsersImportSameLoanFile`: ImportLoan with the same `file_sha256` and account number as A, then as B. Both return OK. A second import as A returns `codes.AlreadyExists`.
- [ ] **Step 2: Run it to verify it fails.** Expected: B gets AlreadyExists.
- [ ] **Step 3: Write `012_user_login.sql`** in one transaction:
  - Add the three `users` columns.
  - Backfill `transactions.user_id` from the owner of each transaction's entries' accounts. Then a `DO` block raises an exception naming the count if any transaction still has a null `user_id`. Then `SET NOT NULL`.
  - Replace the `scheduled_transactions` user foreign key with one that has `ON DELETE CASCADE`, and add the index.
  - Drop the `loans` file-hash unique constraint.
  - Check the constraint names with `\d` first; the defaults are `scheduled_transactions_user_id_fkey` and `loans_file_sha256_key`.
  - Mirror all of it in `schema.sql`.
- [ ] **Step 4: Scope the loan check to the user:** `WHERE a.user_id = $1 AND (l.file_sha256 = $2 OR a.account_number = $3)`.
- [ ] **Step 5: Owner step.** Ask the owner to run 012 on their local database and reload the test database from `schema.sql`.
- [ ] **Step 6: Run the test to verify it passes.**
- [ ] **Step 7: Commit:** `git commit -m "Add login columns and per-user loan files"`

### Task 3: Row-level security

**Files:**
- Create: `db/migrations/013_row_level_security.sql`. It must be safe to re-run: `IF NOT EXISTS`, `CREATE OR REPLACE`, `DROP POLICY IF EXISTS`.
- Modify: `db/schema.sql` (the same, at the end)
- Modify: `db/migrate_to_cloud.sh` (header note: re-run 013 on the cloud database afterwards, because `--no-privileges` drops the grants)
- Modify: `engine-go/internal/db/db.go`, `engine-go/cmd/server/main.go`
- Create: `engine-go/internal/testdb/testdb.go`
- Test: `engine-go/internal/db/rls_integration_test.go`

**Interfaces:**
- Produces (Go, package `db`):
  - `NewPool(ctx context.Context, url string) (*pgxpool.Pool, error)`
    - `PrepareConn` runs `set_config('app.user_id', <id or ''>, false)` from the context on every acquire.
    - `AfterRelease` resets it to `''` and returns false (destroying the connection) if that fails.
    - `NewDB()` uses it.
  - `WithUser(ctx context.Context, userID uuid.UUID) context.Context`
  - `UserFrom(ctx context.Context) (uuid.UUID, bool)`
  - `CheckNoRLSBypass(ctx context.Context, pool *pgxpool.Pool) error`: an error when `current_user` is a superuser or has BYPASSRLS.
- Produces (Go, package `main`): `userInterceptor` (`grpc.UnaryServerInterceptor`). If `req` implements `interface{ GetUserId() string }` and it parses as a UUID, the context gets `db.WithUser`. Register it in `grpc.NewServer`. `main` calls `CheckNoRLSBypass` after connecting and `log.Fatal`s on error.
  - Deviation from the spec: the spec says a `user-id` header. This reads the request's own `user_id`, so no header is needed and the two can't disagree. The spec is updated to match.
- Produces (package `testdb`):
  - `Pools(t *testing.T) (owner, app *pgxpool.Pool)`: skips without `TEST_DATABASE_URL`. `app` comes from `db.NewPool` with `options=-c role=finankal_app`.
  - `Seed(t *testing.T, owner *pgxpool.Pool) Seeded`, which inserts one user with a row in every table and returns their ids keyed by table.
- Produces (SQL): role `finankal_app` (LOGIN, no password set here) with `USAGE` on schema `public`, `SELECT, INSERT, UPDATE, DELETE` on all tables, and default privileges for future tables. Function `app_user_id() RETURNS uuid` (`STABLE`): `SELECT NULLIF(current_setting('app.user_id', true), '')::uuid`.

Policies: one per table, named `owner`, `FOR ALL USING (p) WITH CHECK (p)`. Every table gets `ENABLE` and `FORCE ROW LEVEL SECURITY`.

| Table | `p` |
|---|---|
| `users` | `id = app_user_id()` |
| `accounts`, `transactions`, `scheduled_transactions` | `user_id = app_user_id()` |
| `credit_cards` | `EXISTS (SELECT 1 FROM accounts a WHERE a.id = credit_cards.id) AND EXISTS (SELECT 1 FROM accounts a WHERE a.id = clearing_account_id)` |
| `credit_card_statements` | `EXISTS (SELECT 1 FROM credit_cards c WHERE c.id = credit_card_id)` |
| `credit_card_entries` | `EXISTS (SELECT 1 FROM credit_card_statements s WHERE s.id = statement_id)` |
| `bank_statements`, `loans`, `loan_charges`, `category_rules` | `EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)` |
| `paikot_links` | both `account_id` and `card_id` visible in `accounts` |
| `entries` | `EXISTS (SELECT 1 FROM transactions t WHERE t.id = transaction_id) AND EXISTS (SELECT 1 FROM accounts a WHERE a.id = account_id)` |
| `scheduled_transaction_occurrences` | `EXISTS (SELECT 1 FROM scheduled_transactions s WHERE s.id = scheduled_transaction_id)` |

The migration ends with a `DO` block that raises an exception listing any `public` table where `relrowsecurity` or `relforcerowsecurity` is false.

- [ ] **Step 1: Write the failing tests** in `rls_integration_test.go`. Seed user A with `testdb.Seed`.

```go
TestNoUserSeesNoRows:        for each table: count(*) via app pool, context.Background() == 0
TestOwnUserSeesOwnRows:      db.WithUser(ctx, A): count for each seeded table > 0
TestOtherUserCannotTouch:    db.WithUser(ctx, B): each table count of A's ids == 0;
                             UPDATE accounts SET name='x' WHERE id=A.account -> RowsAffected 0;
                             DELETE FROM accounts WHERE id=A.account -> RowsAffected 0;
                             INSERT INTO accounts (user_id,name,type) VALUES (A,'x','ASSET') -> pg error 42501
TestConnectionForgetsUser:   app pool with MaxConns=1; query as A, then
                             SELECT current_setting('app.user_id', true) with no user == ""
TestEveryTableHasForcedRLS:  no row in pg_class (public, relkind 'r') with NOT relrowsecurity OR NOT relforcerowsecurity
TestBypassRoleRefused:       CheckNoRLSBypass(owner) != nil; CheckNoRLSBypass(app) == nil
```

- [ ] **Step 2: Run to verify they fail.** Expected: `NewPool` is undefined.
- [ ] **Step 3: Write 013** and mirror it in `schema.sql`.
- [ ] **Step 4: Implement `NewPool`, `WithUser`, `UserFrom`, `CheckNoRLSBypass` and `userInterceptor`.** Check the pgx v5.8 docs for `PrepareConn` (it replaced `BeforeAcquire`).
- [ ] **Step 5: Owner steps.** Ask the owner to:
  - Run 013 locally.
  - Run `ALTER ROLE finankal_app PASSWORD '…'`.
  - Point the engine's `DATABASE_URL` (`.env` and `.env.docker`) at `finankal_app`.
  - Reload the test database.
- [ ] **Step 6: Run** `go test ./...`, including Task 1's tests, which still run as the superuser. Expected: PASS.
- [ ] **Step 7: Commit:** `git commit -m "Enforce ownership with row-level security"`

### Task 4: Engine user calls

**Files:**
- Modify: `proto/finance.proto`, `engine-go/cmd/server/server.go` (handlers, `toStatus`), `engine-go/cmd/server/main.go` (wiring)
- Modify: `db/migrations/013_row_level_security.sql`, `db/schema.sql` (`resolve_user`)
- Create: `engine-go/internal/users/service.go`
- Test: `engine-go/internal/users/service_integration_test.go`

**Interfaces:**
- Produces (proto):

```proto
rpc ResolveUser(ResolveUserRequest) returns (ResolveUserResponse);
rpc GetProfile(GetProfileRequest) returns (Profile);
rpc SetStatementName(SetStatementNameRequest) returns (SetStatementNameResponse);
rpc ExportUserData(ExportUserDataRequest) returns (ExportUserDataResponse);
rpc DeleteUser(DeleteUserRequest) returns (DeleteUserResponse);
message ResolveUserRequest { string auth_subject = 1; string email = 2; string name = 3; }
message ResolveUserResponse { string user_id = 1; }
message GetProfileRequest { string user_id = 1; }
message Profile { string name = 1; string email = 2; string statement_name = 3; }
message SetStatementNameRequest { string user_id = 1; string statement_name = 2; }
message SetStatementNameResponse {}
message ExportUserDataRequest { string user_id = 1; }
message ExportUserDataResponse { bytes json = 1; }
message DeleteUserRequest { string user_id = 1; }
message DeleteUserResponse {}
```

- Produces (package `users`):
  - `NewService(db *pgxpool.Pool, redis *redis.Client) *Service`
  - `Resolve(ctx, subject, email, name string) (uuid.UUID, error)`: `ErrDisabled` when the user is disabled, `ErrInvalidUser` for an empty subject.
  - `Profile(ctx, userID uuid.UUID) (Profile, error)`, where `Profile{Name, Email, StatementName string}`
  - `SetStatementName(ctx, userID uuid.UUID, name string) error`: trims the name, stores `""` as NULL, and returns `ErrInvalidUser` above 255 characters.
  - `Export(ctx, userID uuid.UUID) ([]byte, error)`: a JSON object keyed by table name, each value `COALESCE(json_agg(t), '[]')` over the whole table, all in one read-only transaction. It refuses when `CheckNoRLSBypass` fails or `app_user_id()` isn't `userID`.
  - `Delete(ctx, userID uuid.UUID) error`: collects the user's account ids, runs `DELETE FROM users WHERE id = $1` (no row returns `pgx.ErrNoRows`), then clears the user's Redis keys and each account's and card's keys.
- `toStatus`: `users.ErrDisabled` → `PermissionDenied` "account disabled"; `users.ErrInvalidUser` → `InvalidArgument`.
- SQL, added to 013, pinned by the spec (name falls back to email, then subject; parallel calls give one row):

```sql
CREATE OR REPLACE FUNCTION resolve_user(p_subject text, p_email text, p_name text)
RETURNS TABLE (user_id uuid, disabled boolean) LANGUAGE sql SECURITY DEFINER SET search_path = public AS $$
  INSERT INTO users (name, username, auth_subject, email)
  VALUES (COALESCE(NULLIF(p_name, ''), NULLIF(p_email, ''), p_subject), p_subject, p_subject, NULLIF(p_email, ''))
  ON CONFLICT DO NOTHING;
  SELECT id, disabled_at IS NOT NULL FROM users WHERE auth_subject = p_subject;
$$;
REVOKE ALL ON FUNCTION resolve_user(text, text, text) FROM PUBLIC;
GRANT EXECUTE ON FUNCTION resolve_user(text, text, text) TO finankal_app;
```

- [ ] **Step 1: Write the failing tests.** They use the app pool from `testdb.Pools`.

```go
TestResolveParallelGivesOneUser: 10 goroutines Resolve("auth0|x", "x@e.com", "") -> all ids equal;
                                 owner pool: count(*) users WHERE auth_subject='auth0|x' == 1; name == "x@e.com"
TestResolveRefusesDisabled:      set disabled_at via owner pool -> errors.Is(err, users.ErrDisabled)
TestStatementName:               Set "  Juan Dela  " -> Profile.StatementName == "Juan Dela"; Set "" -> ""; 256 chars -> ErrInvalidUser
TestExportHasOnlyOwnRows:        Seed A and B; Export(WithUser(A), A): every id in the JSON is one of A's seeded ids, and every table appears
TestExportRefusesBypassRole:     Export through the owner pool returns an error
TestDeleteRemovesOnlyOwnRows:    Seed A and B; Delete(A); owner pool: none of A's seeded ids remain in any table, all of B's do
```

- [ ] **Step 2: Run them to verify they fail.**
- [ ] **Step 3: Implement the proto, `resolve_user`, the `users` service, the handlers and the `toStatus` cases.**
- [ ] **Step 4: Run** `go test ./...`. Expected: PASS.
- [ ] **Step 5: Commit:** `git commit -m "Add engine calls for users"`

### Task 5: UI sign-in (Spring still ignores the token)

**Files:**
- Create: `docs/auth0-setup.md` (owner runbook)
- Modify: `finankal-ui/package.json` (dependencies `openid-client`, `jose`; dev dependency `vitest`; script `"test": "vitest run"`)
- Create: `finankal-ui/src/lib/server/auth/session.ts`, `session.test.ts`, `oidc.ts`
- Create: `finankal-ui/src/hooks.server.ts`
- Create: `finankal-ui/src/routes/auth/login/+server.ts`, `auth/callback/+server.ts`, `auth/logout/+server.ts`, `auth/verify-email/+page.svelte`
- Create: `finankal-ui/.env.example`
- Modify: `finankal-ui/src/app.d.ts` (`Locals { accessToken: string }`), `src/routes/+layout.svelte` (Sign out link), `vite.config.ts` (drop the "there is no login" comment)
- Modify: `finankal-ui/src/lib/server/api/client.ts`; rewrite `users.ts`, `transactions.ts` and `bankStatements.ts` onto `api()`; adapt `routes/transactions/import/+page.server.ts` and `routes/accounts/[id]/+page.server.ts` error helpers

**Interfaces:**
- `docs/auth0-setup.md` covers:
  - Tenants: dev and prod.
  - A Regular Web Application, with callback `ORIGIN/auth/callback` and logout `ORIGIN`.
  - An API with audience, access token lifetime 3600 s, and offline access allowed.
  - Refresh token rotation on, reuse interval 10 s, absolute lifetime 7 days.
  - Email verification, bot detection and brute-force protection on. MFA optional.
  - The Action below.
  - A machine-to-machine app with only `delete:users` on the Management API.
  - How to disable a user (`UPDATE users SET disabled_at = now() WHERE id = …`, plus block in Auth0).
  - A check of current free-tier limits.

```js
exports.onExecutePostLogin = async (event, api) => {
  const ns = 'https://finankal/';
  api.accessToken.setCustomClaim(ns + 'email', event.user.email);
  api.accessToken.setCustomClaim(ns + 'email_verified', event.user.email_verified);
  api.accessToken.setCustomClaim(ns + 'name', event.user.name);
};
```

- `session.ts`:
  - `type Session = { accessToken: string; refreshToken: string; expiresAt: number; startedAt: number }` (ms since epoch)
  - `SESSION_MAX_AGE_MS = 7 * 24 * 60 * 60 * 1000`
  - `sealSession(s: Session, secret: Uint8Array): Promise<string>` (jose `EncryptJWT`, `dir` / `A256GCM`)
  - `openSession(value: string | undefined, secret: Uint8Array, now: number): Promise<Session | null>`: null when tampered, of the wrong shape, or past `startedAt + SESSION_MAX_AGE_MS`
  - `needsRefresh(s: Session, now: number): boolean`: `expiresAt - 60_000 <= now`
  - `refreshOnce(key: string, run: () => Promise<Session>): Promise<Session>`: concurrent calls with the same key share one `run`
- `oidc.ts` (openid-client v6; scopes `openid profile email offline_access`, plus the `audience` parameter):
  - `loginRedirect(cookies: Cookies, returnTo: string): Promise<URL>`: stores the PKCE verifier, state and `returnTo` in the httpOnly cookie `finankal_login` for 10 minutes
  - `completeLogin(url: URL, cookies: Cookies): Promise<{ session: Session; returnTo: string }>`
  - `refreshSession(s: Session): Promise<Session>`: keeps `startedAt`, and keeps the old refresh token if none is returned
  - `logoutUrl(): URL`: Auth0 `/v2/logout` with `client_id` and `returnTo=ORIGIN`
- Session cookie `finankal_session`: `{ path: '/', httpOnly: true, sameSite: 'lax', secure: !dev, maxAge: 7 days in seconds }`. `returnTo` must be a path starting with `/` (no open redirect).
- `hooks.server.ts` `handle`:
  - Paths under `/auth/` pass through.
  - No session → 303 to `/auth/login?returnTo=<path+search>`.
  - When `needsRefresh`, refresh through `refreshOnce(session.refreshToken, …)`. On failure, clear the cookie and send to login.
  - Write the cookie when it changes, and set `event.locals.accessToken`.
- `client.ts`:
  - `class ApiError extends Error { status: number; body: unknown }`
  - `api<T>(url: string, options?: RequestInit): Promise<T>`
    - Takes the token from `getRequestEvent().locals.accessToken` (`$app/server`) and the base from `$env/dynamic/private` `API_URL`.
    - Sets JSON `Content-Type` unless the body is `FormData`.
    - 401 → `redirect(303, '/auth/login')`. 403 with `body.error === 'email_not_verified'` → `redirect(303, '/auth/verify-email')`.
    - Any other non-OK → `ApiError` with the parsed body. 204 → `undefined`.
  - `StatementImportError` is replaced by `ApiError`.
- Env (`.env.example`): `AUTH0_DOMAIN`, `AUTH0_CLIENT_ID`, `AUTH0_CLIENT_SECRET`, `AUTH0_AUDIENCE`, `AUTH_SECRET` (base64, 32 bytes), `API_URL`, `ORIGIN`.

- [ ] **Step 1: Owner step.** The owner sets up Auth0 from `docs/auth0-setup.md` and fills the UI `.env`.
- [ ] **Step 2: Write the failing tests** in `session.test.ts`:

```ts
test('round trip', async () => expect(await openSession(await sealSession(s, key), key, now)).toEqual(s));
test('tampered value', async () => expect(await openSession(sealed.slice(0, -2) + 'xx', key, now)).toBeNull());
test('other secret', async () => expect(await openSession(sealed, otherKey, now)).toBeNull());
test('older than 7 days', async () => expect(await openSession(sealed, key, s.startedAt + SESSION_MAX_AGE_MS + 1)).toBeNull());
test('refresh window', () => { expect(needsRefresh(s, s.expiresAt - 60_000)).toBe(true); expect(needsRefresh(s, s.expiresAt - 61_000)).toBe(false); });
test('one refresh for parallel calls', async () => {
  const run = vi.fn(async () => next);
  const [x, y] = await Promise.all([refreshOnce('r', run), refreshOnce('r', run)]);
  expect(run).toHaveBeenCalledTimes(1); expect(x).toBe(y);
  await refreshOnce('r', run); expect(run).toHaveBeenCalledTimes(2);
});
```

- [ ] **Step 3: Run** `npm test` (with the owner's OK). Expected: FAIL, because the module is missing.
- [ ] **Step 4: Implement `session.ts`, `oidc.ts`, the hook, the auth routes, `client.ts`, and move every API call onto `api()`.** Calls keep their `userId` arguments until Task 6.
- [ ] **Step 5: Run** `npm test` and `npm run check`. Expected: PASS.
- [ ] **Step 6: Check by hand with the owner:** sign in, use the app, sign out, and sign in again. With the API token lifetime briefly set to 120 s, keep using the app across expiry with several tabs open. The user should not be signed out.
- [ ] **Step 7: Commit:** `git commit -m "Sign in with Auth0 in the UI"`

### Task 6: Spring takes the user from the token

**Files:**
- Modify: `api-spring/pom.xml` (`spring-boot-starter-oauth2-resource-server`; test `spring-security-test`)
- Modify: `api-spring/src/main/resources/application.yml`
  - `spring.security.oauth2.resourceserver.jwt.issuer-uri: https://${AUTH0_DOMAIN}/`, `audiences: ${AUTH0_AUDIENCE}`
  - `springdoc.api-docs.enabled: false`, `springdoc.swagger-ui.enabled: false`
- Modify: `application-local.yml` (springdoc back on)
- Create: `api-spring/.../config/SecurityConfig.java`
- Create: `api-spring/.../security/{Claims,UserDirectory,UserFilter}.java`
- Modify: every controller, `config/GlobalExceptionHandler.java`, `service/UserService.java` (remove `apiError`), `service/TransactionService.java` (remove `rejected`), `src/main/resources/openapi.yaml` (paths only; it documents the API, controllers don't implement it)
- Modify: `finankal-ui/src/lib/server/api/*.ts` and every route: drop `userId` and `USER_ID`. Paths `/api/users/${userId}/…` become `/api/me/…`, and `?userId=` goes away.
- Create: `db/link_owner.sql`
- Test: `api-spring/src/test/java/com/finankal/api/security/{ApiSecurityTest,UserDirectoryTest}.java`

**Interfaces:**
- Consumes: the `ResolveUser` RPC from Task 4.
- `Claims`: `NS = "https://finankal/"`, `EMAIL`, `EMAIL_VERIFIED`, `NAME`.
- `UserDirectory(FinanceEngineGrpc.FinanceEngineBlockingStub stub, Clock clock)`:
  - `UUID resolve(String subject, String email, String name)`: caches for `Duration.ofMinutes(5)`. A `PERMISSION_DENIED` from the engine propagates and isn't cached.
  - `void evict(String subject)`
- `UserFilter extends OncePerRequestFilter`, added after `BearerTokenAuthenticationFilter`. `public static final String USER_ID = "finankal.userId"`.
  - Unverified email → 403 `{"status":403,"error":"email_not_verified","message":"Verify your email address, then sign in again."}`.
  - Disabled user → 403 `{"status":403,"error":"account_disabled","message":"This account is disabled."}`.
  - Otherwise it sets the request attribute.
  - Logs a warning on each 403 with the subject, never the token.
- `SecurityConfig`: CSRF off, stateless, `/actuator/health` open, everything else authenticated, `oauth2ResourceServer().jwt()`.
- Controllers: the user comes only from `@RequestAttribute(UserFilter.USER_ID) UUID userId`. `UserController` maps to `/api/me` with no user path segment. `StatementImportController` drops its `userId` parameter. Every `@RequestParam UUID userId` from Task 1 is removed.
- `GlobalExceptionHandler`: handles `StatusRuntimeException` with the mapping in Global Constraints. NOT_FOUND's message is "Not found", PERMISSION_DENIED's is "Forbidden", others use the engine's description. The catch-all message becomes "Something went wrong.". `StatementImportService`'s per-file handling stays.
- `link_owner.sql` takes `psql -v subject=… -v user_id=…`. It raises an exception if another user already has that subject, with the recovery from the spec in the message. Otherwise it sets `auth_subject` and `email` on that user.

- [ ] **Step 1: Write the failing tests** (`@SpringBootTest`, `@AutoConfigureMockMvc`, `@MockitoBean FinanceEngineBlockingStub stub`, `grpc.client.host=localhost`):

```java
noTokenGives401:                    GET /api/me/accounts -> 401
unverifiedEmailGives403:            jwt().jwt(j -> j.claim(NS+"email_verified", false)) -> 403, $.error == "email_not_verified"; verifyNoInteractions(stub)
unverifiedImportGives403BeforeParsing: multipart POST /api/bank-statements/import, unverified -> 403; verifyNoInteractions(stub)
disabledUserGives403:               stub.resolveUser throws PERMISSION_DENIED -> 403, $.error == "account_disabled"
userIdComesFromToken:               resolveUser -> U; GET /api/me/accounts?userId=<other> -> getUserAccounts captured user_id == U
otherUsersIdGives404:               stub.getBalance throws NOT_FOUND -> GET /api/accounts/{id}/balance -> 404
unexpectedErrorHidesMessage:        stub.getUserAccounts throws RuntimeException("secret detail") -> 500, body does not contain "secret detail"
healthIsOpen:                       GET /actuator/health without token -> 200
UserDirectoryTest.cachesFiveMinutes: two resolves -> stub.resolveUser once; clock +5 min +1 s -> called again; evict -> called again
```

- [ ] **Step 2: Run** `mvn -q -pl api-spring test` (with the owner's OK). Expected: FAIL.
- [ ] **Step 3: Implement the Spring side.**
- [ ] **Step 4: Update the UI calls and routes.**
- [ ] **Step 5: Run** the Spring tests and `npm run check`. Expected: PASS.
- [ ] **Step 6: Owner step, before starting the new API.**
  - Run `link_owner.sql` with their Auth0 subject (from the Auth0 dashboard) and `bcc539f6-fc94-4a2e-9ce6-3c03c0560204`.
  - Set `AUTH0_DOMAIN` and `AUTH0_AUDIENCE` for Spring.
  - Sign in and confirm the existing data shows.
  - Sign up a second user and confirm the app is empty.
  - Run the script a second time to confirm it refuses.
- [ ] **Step 7: Commit:** `git commit -m "Take the user from the login token"`

### Task 7: Rate limits

**Files:**
- Create: `api-spring/.../security/RateLimiter.java`
- Modify: `UserFilter.java`, `application.yml` (`finankal.rate-limit.requests-per-minute: 500`, `finankal.rate-limit.imports-per-hour: 100`)
- Test: `api-spring/src/test/java/com/finankal/api/security/RateLimiterTest.java`, plus one case in `ApiSecurityTest`

**Interfaces:**
- `RateLimiter(int requestsPerMinute, int importsPerHour, Clock clock)`, with `long retryAfterSeconds(UUID userId, boolean isImport)`.
  - Returns 0 when the request is allowed, and counts it.
  - Otherwise returns the seconds until the window resets, and doesn't count the request.
  - Fixed windows. An import counts toward both limits.
  - Mark it `// shortcut: limits are per Spring instance; move them to Redis when there is more than one`.
- `UserFilter`: after resolving the user. `isImport` = `POST /api/bank-statements/import`. Over the limit → 429 with `Retry-After` and `{"status":429,"error":"rate_limited","message":"Too many requests. Try again shortly."}`, logged as a warning.

- [ ] **Step 1: Write the failing tests:**

```java
requestsPerMinute: 500 allowed (0); 501st > 0 and <= 60; clock +60 s -> 0
importsPerHour:    100 allowed; 101st > 0 and <= 3600
usersIndependent:  user A at limit, user B -> 0
ApiSecurityTest.overLimitGives429: property requests-per-minute=1 -> 2nd GET 429 with Retry-After header
```

- [ ] **Step 2: Run to verify they fail.**
- [ ] **Step 3: Implement.**
- [ ] **Step 4: Run to verify they pass.**
- [ ] **Step 5: Commit:** `git commit -m "Limit requests per user"`

### Task 8: Settings: statement name, export, delete account

**Files:**
- Create: `api-spring/.../security/Auth0Admin.java`, `api-spring/.../dto/ProfileDto.java`
- Modify: `UserController.java`, `UserService.java`, `application.yml` (`auth0.domain`, `auth0.management.client-id`, `auth0.management.client-secret` from env)
- Create: `finankal-ui/src/lib/server/api/me.ts`, `src/routes/settings/+page.server.ts`, `+page.svelte`, `src/routes/settings/export/+server.ts`
- Modify: `finankal-ui/src/routes/+layout.svelte` (Settings link)
- Test: `ApiSecurityTest` (or a new `MeControllerTest`)

**Interfaces:**
- Consumes: `GetProfile`, `SetStatementName`, `ExportUserData` and `DeleteUser` from Task 4, and `UserDirectory.evict` from Task 6.
- Spring:
  - `GET /api/me` → `ProfileDto(String name, String email, String statementName)`
  - `PUT /api/me/statement-name` with body `{"statementName": "…"}` → 204
  - `GET /api/me/export` → `application/json` bytes with `Content-Disposition: attachment; filename="finankal-export.json"`
  - `DELETE /api/me` → engine `DeleteUser`, then `Auth0Admin.deleteUser(subject)`, then `evict(subject)`, then 204. If Auth0 fails, log an error and still return 204.
- `Auth0Admin.deleteUser(String subject)`: `RestClient`, client-credentials token from `https://{domain}/oauth/token` (audience `https://{domain}/api/v2/`), then `DELETE https://{domain}/api/v2/users/{subject}`.
- UI `me.ts`: `getProfile(): Promise<Profile>`, `setStatementName(name: string): Promise<void>`, `exportData(): Promise<unknown>`, `deleteAccount(): Promise<void>`.
- Settings page:
  - Shows name and email.
  - A statement-name form: action `statementName`, at most 255 characters, otherwise `fail(400)`.
  - A "Download my data" link to `/settings/export`, which returns the JSON as an attachment.
  - Delete: action `delete`, which requires the field `confirm === "DELETE"` (else `fail(400)`). It calls `deleteAccount()`, clears the session cookie, and redirects to `logoutUrl()`.

- [ ] **Step 1: Write the failing tests:**

```java
deleteUsesTokenUser:          DELETE /api/me -> 204; stub.deleteUser captured user_id == U; auth0Admin.deleteUser(subject); directory re-resolves next time
deleteStillSucceedsIfAuth0Fails: auth0Admin throws -> 204
exportIsAttachment:           GET /api/me/export -> Content-Disposition attachment; body == stub json bytes
statementNameUsesTokenUser:   PUT /api/me/statement-name -> stub.setStatementName captured user_id == U
```

- [ ] **Step 2: Run to verify they fail.**
- [ ] **Step 3: Implement Spring, then the UI page.**
- [ ] **Step 4: Run** the Spring tests and `npm run check`. Expected: PASS.
- [ ] **Step 5: Check by hand with the owner** on a second test user: set the statement name, download the export, delete the account. The user should be signed out, gone from Auth0, and their rows gone.
- [ ] **Step 6: Commit:** `git commit -m "Add settings: statement name, export, delete account"`
