import * as client from 'openid-client';
import type { Cookies } from '@sveltejs/kit';
import { dev } from '$app/environment';
import { env } from '$env/dynamic/private';
import { SESSION_MAX_AGE_MS, type Session } from './session';

export const SESSION_COOKIE = 'finankal_session';
const LOGIN_COOKIE = 'finankal_login';
const SCOPE = 'openid profile email offline_access';

export const sessionCookieOptions = { path: '/', httpOnly: true, sameSite: 'lax', secure: !dev, maxAge: SESSION_MAX_AGE_MS / 1000 } as const;

export const authSecret = (): Uint8Array => {
	const key = new Uint8Array(Buffer.from(env.AUTH_SECRET ?? '', 'base64'));
	if (key.length !== 32) throw new Error('AUTH_SECRET must be base64 of exactly 32 bytes (openssl rand -base64 32)');
	return key;
};

// ORIGIN lists the UI's public addresses, comma-separated (e.g. localhost and the Tailscale name). Use the one this
// request came in on, matched by host only: behind `tailscale serve` the request itself arrives as plain http.
export const originFor = (url: URL): string => {
	const all = (env.ORIGIN ?? '').split(',').map((o) => o.trim().replace(/\/$/, '')).filter(Boolean);
	return all.find((o) => new URL(o).host === url.host) ?? all[0];
};

// Only a path on this site: no open redirect through returnTo.
export const safePath = (p: string | undefined) => (p && p.startsWith('/') && !p.startsWith('//') && !p.startsWith('/\\') ? p : '/');

let config: Promise<client.Configuration> | undefined;
function oidc() {
	config ??= client
		.discovery(new URL(`https://${env.AUTH0_DOMAIN}`), env.AUTH0_CLIENT_ID!, env.AUTH0_CLIENT_SECRET!)
		.catch((e) => {
			config = undefined;
			throw e;
		});
	return config;
}

function toSession(t: client.TokenEndpointResponse & client.TokenEndpointResponseHelpers, startedAt: number, oldRefresh = ''): Session {
	return {
		accessToken: t.access_token,
		refreshToken: t.refresh_token ?? oldRefresh,
		expiresAt: Date.now() + (t.expires_in ?? 3600) * 1000,
		startedAt
	};
}

export async function loginRedirect(cookies: Cookies, url: URL, returnTo: string): Promise<URL> {
	const verifier = client.randomPKCECodeVerifier();
	const state = client.randomState();
	const redirectUri = `${originFor(url)}/auth/callback`;
	cookies.set(LOGIN_COOKIE, JSON.stringify({ verifier, state, returnTo: safePath(returnTo), redirectUri }), {
		path: '/auth',
		httpOnly: true,
		sameSite: 'lax',
		secure: !dev,
		maxAge: 600
	});
	return client.buildAuthorizationUrl(await oidc(), {
		redirect_uri: redirectUri,
		scope: SCOPE,
		audience: env.AUTH0_AUDIENCE!,
		state,
		code_challenge: await client.calculatePKCECodeChallenge(verifier),
		code_challenge_method: 'S256'
	});
}

export async function completeLogin(url: URL, cookies: Cookies): Promise<{ session: Session; returnTo: string }> {
	const raw = cookies.get(LOGIN_COOKIE);
	cookies.delete(LOGIN_COOKIE, { path: '/auth' });
	if (!raw) throw new Error('No login in progress');
	const { verifier, state, returnTo, redirectUri } = JSON.parse(raw);
	// Must equal the redirect_uri sent at login; behind a proxy the request URL's origin differs, so rebuild it.
	const current = new URL(`${redirectUri ?? `${originFor(url)}/auth/callback`}${url.search}`);
	const tokens = await client.authorizationCodeGrant(await oidc(), current, { pkceCodeVerifier: verifier, expectedState: state });
	return { session: toSession(tokens, Date.now()), returnTo: safePath(returnTo) };
}

export async function refreshSession(s: Session): Promise<Session> {
	return toSession(await client.refreshTokenGrant(await oidc(), s.refreshToken), s.startedAt, s.refreshToken);
}

export function logoutUrl(url: URL): URL {
	const u = new URL(`https://${env.AUTH0_DOMAIN}/v2/logout`);
	u.searchParams.set('client_id', env.AUTH0_CLIENT_ID!);
	u.searchParams.set('returnTo', originFor(url));
	return u;
}
