<script lang="ts">
    import type { Snippet } from "svelte";

    // Every page's title row: the title and what the page is for, with its actions on the right (below it on phones).
    let { title, description, children }: { title: string; description?: string; children?: Snippet } = $props();
</script>

<header class="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
    <div class="min-w-0">
        <h1 class="text-[1.75rem] leading-tight font-semibold tracking-tight break-words text-white font-stretch-semi-expanded sm:text-4xl">
            {title}
        </h1>
        {#if description}
            <p class="mt-2 max-w-[65ch] text-slate-400">{description}</p>
        {/if}
    </div>
    {#if children}
        <div class="flex shrink-0 flex-wrap items-center gap-3">{@render children()}</div>
    {/if}
</header>
