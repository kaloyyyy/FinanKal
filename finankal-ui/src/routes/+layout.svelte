<script lang="ts">
	import './layout.css';
	import favicon from '$lib/assets/favicon.svg';
    import Navbar from "$lib/components/layout/Navbar.svelte";
    import { page } from "$app/state";

	let { children } = $props();
    // An open account adds a column (18-24rem) and 2rem gap on each side; the columns take only the room beyond the usual 80rem page.
    const wide = $derived(page.route.id === "/accounts/[id]");
</script>

<svelte:head><link rel="icon" href={favicon} /></svelte:head>
<Navbar />

<!-- Phones keep the last of the page clear of the tab bar; desktops clear the rail on the left. -->
<main class="min-h-screen overflow-x-clip pb-[calc(4rem+env(safe-area-inset-bottom))] lg:pb-0 lg:pl-(--rail-w)">

    <div class={`mx-auto w-full px-4 py-5 sm:px-6 sm:py-8 lg:px-8 lg:py-10 ${wide ? "max-w-[132rem]" : "max-w-7xl"}`}>
        <p class="mb-2 text-right text-xs"><a href="/settings" class="mr-3 text-slate-400 underline hover:text-slate-200">Settings</a><a href="/auth/logout" data-sveltekit-reload class="text-slate-400 underline hover:text-slate-200">Sign out</a></p>
        {@render children()}
    </div>

</main>
