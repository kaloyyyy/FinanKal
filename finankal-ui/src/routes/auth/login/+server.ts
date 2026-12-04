import { redirect } from '@sveltejs/kit';
import { loginRedirect } from '$lib/server/auth/oidc';
import type { RequestHandler } from './$types';

export const GET: RequestHandler = async ({ url, cookies }) => {
	redirect(303, await loginRedirect(cookies, url, url.searchParams.get('returnTo') ?? '/'));
};
