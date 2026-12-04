import { redirect, type Handle } from '@sveltejs/kit';
import { SESSION_COOKIE, authSecret, refreshSession, sessionCookieOptions } from '$lib/server/auth/oidc';
import { needsRefresh, openSession, refreshOnce, sealSession } from '$lib/server/auth/session';

export const handle: Handle = async ({ event, resolve }) => {
	const { url, cookies } = event;
	if (url.pathname.startsWith('/auth/')) return resolve(event);

	const toLogin = () => redirect(303, `/auth/login?returnTo=${encodeURIComponent(url.pathname + url.search)}`);
	let session = await openSession(cookies.get(SESSION_COOKIE), authSecret(), Date.now());
	if (!session) {
		cookies.delete(SESSION_COOKIE, { path: '/' });
		toLogin();
	}

	let changed = false;
	if (needsRefresh(session!, Date.now())) {
		try {
			const old = session!;
			session = await refreshOnce(old.refreshToken, () => refreshSession(old));
			changed = true;
		} catch (e) {
			console.error('Token refresh failed:', (e as Error).message);
			cookies.delete(SESSION_COOKIE, { path: '/' });
			toLogin();
		}
	}
	if (changed) cookies.set(SESSION_COOKIE, await sealSession(session!, authSecret()), sessionCookieOptions);
	event.locals.accessToken = session!.accessToken;
	return resolve(event);
};
