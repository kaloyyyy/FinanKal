# Auth0 setup (owner runbook)

Do this once per tenant, then fill `finankal-ui/.env` from `finankal-ui/.env.example`.
`ORIGIN` below is the UI's public address, for example `https://finankal.example.ts.net`. It may list several,
comma-separated (e.g. `http://localhost:5173,https://finankal.example.ts.net`): sign-in returns to whichever one the
browser used. List every one of them in Auth0's callback, logout and web-origin URLs.

## 1. Tenants

Create two tenants: one for dev, one for prod. Repeat the steps below in each, with that environment's `ORIGIN`.

## 2. Regular Web Application

Applications > Create Application > Regular Web Applications.

- Allowed Callback URLs: `ORIGIN/auth/callback` (one per address)
- Allowed Logout URLs: `ORIGIN` (one per address)
- Allowed Web Origins: `ORIGIN` (one per address)
- Copy Domain, Client ID and Client Secret into `AUTH0_DOMAIN`, `AUTH0_CLIENT_ID`, `AUTH0_CLIENT_SECRET`.
- Advanced > Grant Types: Authorization Code and Refresh Token.
- Refresh Token Rotation: on. Reuse Interval: 10 s.
- Refresh Token Expiration: absolute lifetime 7 days (604800 s). Inactivity expiration may stay off.

## 3. API

Applications > APIs > Create API.

- Identifier (audience): for example `https://api.finankal`. Put it in `AUTH0_AUDIENCE` and in Spring's audience setting.
- Signing algorithm: RS256.
- Access Token Lifetime: 3600 s.
- Allow Offline Access: on (this is what issues refresh tokens).
- Authorize the Regular Web Application for user access: in the API's "Application Access" tab (older dashboards: "Machine to Machine Applications"), authorize that application for user access, or set the API's User Access policy to "Allow". Without this, sign-in fails with `invalid_request ... Client "..." is not authorized to access resource server`.

## 4. Tenant security

- Authentication > Database: require email verification (users who have not verified get `email_not_verified` from the API).
- Security > Attack Protection: Bot Detection on, Brute-Force Protection on.
- Multi-factor: optional (Security > Multi-factor Auth, policy "Never" or "Adaptive"; users may enroll).

## 5. Action: put the claims in the access token

Actions > Library > Build Custom > trigger "Login / Post Login", then deploy it and add it to the Login flow.

```js
exports.onExecutePostLogin = async (event, api) => {
  const ns = 'https://finankal/';
  api.accessToken.setCustomClaim(ns + 'email', event.user.email);
  api.accessToken.setCustomClaim(ns + 'email_verified', event.user.email_verified);
  api.accessToken.setCustomClaim(ns + 'name', event.user.name);
};
```

## 6. Machine-to-machine app (account deletion)

Applications > Create Application > Machine to Machine, authorized for the Auth0 Management API with only the `delete:users` permission. Spring uses its client id and secret to delete a user in Auth0.

## 7. Disabling a user

Both, in this order:

1. `UPDATE users SET disabled_at = now() WHERE id = '<user id>';`
2. Auth0 dashboard > User Management > Users > the user > Actions > Block.

The database change stops them within 5 minutes (Spring caches each user lookup for 5 minutes); the block stops new sign-ins.

## 8. Free-tier limits

Limits change. Before relying on this, check the current Auth0 pricing page for monthly active users, the number of tenants, social/enterprise connection limits and rate limits, and confirm both tenants fit.

## Local `.env`

`AUTH_SECRET` is base64 of 32 random bytes (`openssl rand -base64 32`). `.env` is git-ignored; never commit it.

## Local Spring

Spring reads the repo-root `.env` through `spring.config.import` (`application-local.yml`), so start it from the repo root. Values must be plain `KEY=value`: no quotes, no `export `. Keys needed there: `AUTH0_DOMAIN`, `AUTH0_AUDIENCE`, `AUTH0_MGMT_CLIENT_ID`, `AUTH0_MGMT_CLIENT_SECRET`.

## Linking the owner's existing data

Run `db/link_owner.sql` BEFORE starting the new Spring (or at least before the first sign-in with it running), as the postgres superuser, because `DATABASE_URL` is now `finankal_app` and cannot change users:

```
docker exec -i finance_postgres psql -U postgres -d finankal -v subject='auth0|...' -v user_id='<existing user id>' < db/link_owner.sql
```

It refuses, changing nothing, if the row is already linked; re-pointing needs a manual `UPDATE`. If a sign-in already created a separate empty user for that subject, the script says so and explains the recovery (confirm it owns no data, delete it, run the script again).

## Known gap: account deletion

After an account is deleted, an access token still valid on another device (up to 1 hour) calls `resolve_user` again and creates a fresh, empty user if the Auth0 delete failed or the token outlives it.
