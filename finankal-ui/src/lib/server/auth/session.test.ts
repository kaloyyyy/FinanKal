import { describe, expect, test, vi } from 'vitest';
import { SESSION_MAX_AGE_MS, needsRefresh, openSession, refreshOnce, sealSession, type Session } from './session';

const key = new Uint8Array(32).fill(1);
const otherKey = new Uint8Array(32).fill(2);
const now = 1_800_000_000_000;
const s: Session = { accessToken: 'at', refreshToken: 'rt', expiresAt: now + 3_600_000, startedAt: now };
const next: Session = { ...s, accessToken: 'at2' };

describe('session', () => {
	test('round trip', async () => expect(await openSession(await sealSession(s, key), key, now)).toEqual(s));
	test('tampered value', async () => {
		const sealed = await sealSession(s, key);
		expect(await openSession(sealed.slice(0, -2) + 'xx', key, now)).toBeNull();
	});
	test('other secret', async () => expect(await openSession(await sealSession(s, key), otherKey, now)).toBeNull());
	test('missing value', async () => expect(await openSession(undefined, key, now)).toBeNull());
	test('older than 7 days', async () => {
		const sealed = await sealSession(s, key);
		expect(await openSession(sealed, key, s.startedAt + SESSION_MAX_AGE_MS + 1)).toBeNull();
	});
	test('refresh window', () => {
		expect(needsRefresh(s, s.expiresAt - 60_000)).toBe(true);
		expect(needsRefresh(s, s.expiresAt - 61_000)).toBe(false);
	});
	test('one refresh for parallel calls', async () => {
		const run = vi.fn(async () => next);
		const [x, y] = await Promise.all([refreshOnce('r', run), refreshOnce('r', run)]);
		expect(run).toHaveBeenCalledTimes(1);
		expect(x).toBe(y);
		await refreshOnce('r', run);
		expect(run).toHaveBeenCalledTimes(2);
	});
	test('a failed refresh is not remembered', async () => {
		await expect(refreshOnce('f', async () => { throw new Error('x'); })).rejects.toThrow('x');
		expect(await refreshOnce('f', async () => next)).toBe(next);
	});
});
