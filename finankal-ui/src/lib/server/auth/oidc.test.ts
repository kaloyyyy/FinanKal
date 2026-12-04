import { describe, expect, test, vi } from 'vitest';

const env = vi.hoisted(() => ({}) as Record<string, string>);
vi.mock('$app/environment', () => ({ dev: true }));
vi.mock('$env/dynamic/private', () => ({ env }));

import { originFor, safePath } from './oidc';

describe('safePath', () => {
	test('accepts a site path', () => expect(safePath('/accounts?x=1')).toBe('/accounts?x=1'));
	test.each(['https://evil.example', '//evil.example', '/\\evil.example', '', undefined])('rejects %s', (p) =>
		expect(safePath(p)).toBe('/')
	);
});

describe('originFor', () => {
	env.ORIGIN = 'http://localhost:5173, https://box.tail1.ts.net/';
	test('uses the address the request came in on', () =>
		expect(originFor(new URL('http://box.tail1.ts.net/auth/login'))).toBe('https://box.tail1.ts.net'));
	test('localhost stays localhost', () =>
		expect(originFor(new URL('http://localhost:5173/auth/login'))).toBe('http://localhost:5173'));
	test('an unknown host falls back to the first address', () =>
		expect(originFor(new URL('http://evil.example/auth/login'))).toBe('http://localhost:5173'));
});
