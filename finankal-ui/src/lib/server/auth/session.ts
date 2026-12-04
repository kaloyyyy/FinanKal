import { EncryptJWT, jwtDecrypt } from 'jose';

export type Session = { accessToken: string; refreshToken: string; expiresAt: number; startedAt: number };

export const SESSION_MAX_AGE_MS = 7 * 24 * 60 * 60 * 1000;

export function sealSession(s: Session, secret: Uint8Array): Promise<string> {
	return new EncryptJWT({ ...s }).setProtectedHeader({ alg: 'dir', enc: 'A256GCM' }).encrypt(secret);
}

export async function openSession(value: string | undefined, secret: Uint8Array, now: number): Promise<Session | null> {
	if (!value) return null;
	try {
		const { payload: p } = await jwtDecrypt(value, secret, { keyManagementAlgorithms: ['dir'], contentEncryptionAlgorithms: ['A256GCM'] });
		if (typeof p.accessToken !== 'string' || typeof p.refreshToken !== 'string' || typeof p.expiresAt !== 'number' || typeof p.startedAt !== 'number') return null;
		if (now > p.startedAt + SESSION_MAX_AGE_MS) return null;
		return { accessToken: p.accessToken, refreshToken: p.refreshToken, expiresAt: p.expiresAt, startedAt: p.startedAt };
	} catch {
		return null;
	}
}

export const needsRefresh = (s: Session, now: number): boolean => s.expiresAt - 60_000 <= now;

// Parallel requests holding the same refresh token share one refresh (rotation would reject the second).
// shortcut: in-process only, fine for one server; use a shared lock if the UI runs on several.
const inflight = new Map<string, Promise<Session>>();

export function refreshOnce(key: string, run: () => Promise<Session>): Promise<Session> {
	let p = inflight.get(key);
	if (!p) {
		p = run().finally(() => inflight.delete(key));
		inflight.set(key, p);
	}
	return p;
}
