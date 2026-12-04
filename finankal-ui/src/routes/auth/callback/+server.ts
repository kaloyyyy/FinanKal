import { error, redirect } from '@sveltejs/kit';
import { SESSION_COOKIE, authSecret, completeLogin, sessionCookieOptions } from '$lib/server/auth/oidc';
import { sealSession } from '$lib/server/auth/session';
import type { RequestHandler } from './$types';

export const GET: RequestHandler = async ({ url, cookies }) => {
	let result;
	try {
		result = await completeLogin(url, cookies);
	} catch (e) {
		console.error('Sign-in failed:', (e as Error).message);
		error(400, 'Sign-in failed. Go back and try again.');
	}
	cookies.set(SESSION_COOKIE, await sealSession(result.session, authSecret()), sessionCookieOptions);
	redirect(303, result.returnTo);
};
