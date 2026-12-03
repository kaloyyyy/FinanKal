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

<!-- Bottom padding keeps the last of the page clear of the mobile tab bar -->
<main class="min-h-screen overflow-x-clip bg-slate-950 pb-[calc(4rem+env(safe-area-inset-bottom))] md:pb-0">

    <div class={`mx-auto w-full px-4 py-5 sm:py-8 sm:px-6 lg:px-8 ${wide ? "max-w-[132rem]" : "max-w-7xl"}`}>
        {@render children()}
    </div>

</main>