import { redirect } from '@sveltejs/kit';
import { SESSION_COOKIE, logoutUrl } from '$lib/server/auth/oidc';
import type { RequestHandler } from './$types';

export const GET: RequestHandler = ({ url, cookies }) => {
	cookies.delete(SESSION_COOKIE, { path: '/' });
	redirect(303, logoutUrl(url));
};
