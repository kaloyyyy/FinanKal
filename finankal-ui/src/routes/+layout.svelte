<script lang="ts">
	import './layout.css';
	import favicon from '$lib/assets/favicon.svg';
    import Navbar from "$lib/components/layout/Navbar.svelte";
    import { page } from "$app/state";

	let { children } = $props();
    // An open account adds an 18rem column and 2rem gap on each side: 80rem + 40rem keeps the middle at the usual width, under the navbar.
    const wide = $derived(page.route.id === "/accounts/[id]");
</script>

<svelte:head><link rel="icon" href={favicon} /></svelte:head>
<Navbar />

<main class="min-h-screen overflow-x-clip bg-slate-950">

    <div class={`mx-auto w-full px-4 py-8 sm:px-6 lg:px-8 ${wide ? "max-w-[120rem]" : "max-w-7xl"}`}>
        {@render children()}
    </div>

</main>