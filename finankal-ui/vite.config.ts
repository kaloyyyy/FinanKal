import tailwindcss from '@tailwindcss/vite';
import adapter from '@sveltejs/adapter-auto';
import { sveltekit } from '@sveltejs/kit/vite';
import { defineConfig } from 'vite';

export default defineConfig({
	// Listen on all interfaces so other devices on the LAN can reach the UI (sign-in protects the app, so keep the LAN to people you trust).
	// Must be IPv4: with `true`, Windows only forwards WSL's port on ::1 and the LAN portproxy fails.
	// allowedHosts lets `tailscale serve` reach the UI under its *.ts.net name.
	// NO_HMR=1 drops the hot-reload socket: a phone that opens its file picker loses it, and Vite reloads the page when it reconnects.
	server: { host: '0.0.0.0', allowedHosts: ['.ts.net'], hmr: process.env.NO_HMR ? false : undefined },
	plugins: [
		tailwindcss(),
		sveltekit({
			compilerOptions: {
				// Force runes mode for the project, except for libraries. Can be removed in svelte 6.
				runes: ({ filename }) =>
					filename.split(/[/\\]/).includes('node_modules') ? undefined : true
			},

			// adapter-auto only supports some environments, see https://svelte.dev/docs/kit/adapter-auto for a list.
			// If your environment is not supported, or you settled on a specific environment, switch out the adapter.
			// See https://svelte.dev/docs/kit/adapters for more information about adapters.
			adapter: adapter()
		})
	]
});
