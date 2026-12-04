import { describe, expect, test, vi } from 'vitest';

vi.mock('$app/environment', () => ({ dev: true }));
vi.mock('$env/dynamic/private', () => ({ env: {} }));

import { safePath } from './oidc';

describe('safePath', () => {
	test('accepts a site path', () => expect(safePath('/accounts?x=1')).toBe('/accounts?x=1'));
	test.each(['https://evil.example', '//evil.example', '/\\evil.example', '', undefined])('rejects %s', (p) =>
		expect(safePath(p)).toBe('/')
	);
});
