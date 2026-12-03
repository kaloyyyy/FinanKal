# User login and per-user data access

Date: 2026-12-03. Status: awaiting approval.

## Intent

FinanKal will eventually be published. People sign in, and each person can read and change only their own
financial data.

## Goals

- Sign in and sign out through a hosted provider.
- Every API request proves who is asking. Every account, transaction, schedule, loan, card and statement it
  touches must belong to that person.
- Anyone can sign up and gets an empty account.
- The existing data stays under its current user id and is linked to the owner's login.

## Non-goals

- Roles, admin screens, sharing data between users. "RBAC" here means ownership; there is one kind of user.
- Passwords, reset, email verification or 2FA in our code. The provider does these.
- A manual "add account" screen. A new user gets accounts by importing a statement or adding a card, as today.
- Deployment: hosting, TLS, secrets, rate limits, upload limits, account deletion, privacy policy. These are
  still needed before publishing and get their own design.

## Anti-goals

- A login screen in front of an API that still answers anyone.
- Any path that falls back to a default user.

## Today

- No login. UI server routes hardcode one user id.
- Spring has no security library and takes the user id from the path, query or form.
- No user in the request at all: GetBalance, GetAccountSummary, GetLedgerEntries, GetTransaction,
  CreateTransaction, CreateCreditCard, RecordCreditCardTransaction, PayCreditCardStatement,
  GetCreditCardStatement.
- CreateCreditCard for a new account assigns it to `DefaultUserID` (`engine-go/internal/credit/service.go`).

## Approaches

| | How | Trade-off |
|---|---|---|
| **A. Hosted provider (chosen)** | Provider handles login, Spring verifies its token | Outside dependency and free-tier limits; we hold no passwords |
| B. Our own passwords | Spring Security with password hashes | No dependency; we build reset, verification, 2FA and protect the hashes |
| C. Login in the UI only (rejected) | Spring unchanged | Anyone reaching Spring reads anyone's data |

The owner picked A.

## Design

Provider: **Auth0** (my call). Only standard OIDC is used, so another provider is a configuration change.

**UI (SvelteKit, server side only)**
- Authorization-code login with Auth0. Tokens live in an encrypted, httpOnly, secure, SameSite=Lax cookie and
  never reach browser JavaScript.
- A server hook redirects signed-out visitors to login. A sign-out control ends the session.
- The API client sends the access token as `Authorization: Bearer`, including on file uploads.
- All hardcoded user ids are removed.

**Spring**
- `spring-boot-starter-oauth2-resource-server`; check signature, issuer, audience and expiry.
- Everything under `/api` requires a token. Health stays open; API docs are off outside local development.
- The user id comes only from the token. It is removed from paths (`/api/users/{userId}/…` becomes
  `/api/me/…`), query parameters, form fields and request bodies.
- The token's subject is turned into our user id by a new engine call, `ResolveUser`, which creates the user
  on first sign-in.

**Database**
- Migration `012`: `users.auth_subject varchar(255) unique`, nullable. Also add it to `schema.sql`.
- A new user's `username` is the subject. `name` comes from the token when present.
- Linking the existing data is a one-time `UPDATE` of the owner's row, run by hand with their subject, before
  their first sign-in. It is not automatic by email.

**Go engine**
- The calls listed under Today gain `user_id`.
- Every id in every request is checked against that user, including calls that already carry `user_id`:
  source and target accounts, cards, statements, transactions, schedules, occurrences, linked transactions.
- Someone else's id returns NOT_FOUND (HTTP 404), the same as a missing one.
- The check runs in the engine, next to the query, and before any cache read keyed only by account or card id.
- `DefaultUserID` is removed.
- The engine trusts the `user_id` Spring sends, so its port must never be public.

## Errors

- Missing, expired or invalid token: 401. The UI sends the user to login.
- Provider unreachable: sign-in fails with a message. Nothing is served unauthenticated.

## Proof it works

- Engine tests with two users: for each call that takes an id, user B using user A's id gets NOT_FOUND and
  nothing changes, including after A's request has filled the cache.
- Spring tests: no token gives 401; a user id supplied by the client is ignored.
- By hand: sign up a second user, see an empty app; sign in as the owner, see the existing data.

## Setup the owner does

Create the Auth0 tenant, a web application and an API (audience), and set callback and logout URLs. Client id,
secret, domain and audience go in uncommitted env files.

## Left to the builder

The SvelteKit auth library (check current docs), how the token reaches the API client, the order of work.
Suggested order: engine ownership, then Spring, then UI.
