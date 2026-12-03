<script lang="ts">
    import PositionCard from "./PositionCard.svelte";
    import { coverage, type PositionTile, type Slice } from "$lib/utils/payables";
    import { currency } from "$lib/utils/currency";

    let { slides }: { slides: { tile: PositionTile; slices?: Record<number, Slice[]> }[] } = $props();

    // Today, then each month in turn. This month opens first.
    let picked = $state(1);
    const active = $derived(Math.min(picked, slides.length - 1));
</script>

<section aria-labelledby="where-you-stand" class="overflow-hidden rounded-3xl border border-slate-800 bg-slate-900">
    <h2 id="where-you-stand" class="sr-only">Where you stand</h2>

    <!-- One strip to compare the results; the picked one's sum is worked out below. -->
    <div class="grid grid-cols-2 gap-px bg-slate-800 lg:grid-cols-4">
        {#each slides as slide, i (slide.tile.question)}
            {@const meter = coverage(slide.tile)}
            <button type="button" onclick={() => (picked = i)} aria-pressed={i === active}
                    class={`flex flex-col items-start gap-1 p-4 text-left transition-colors focus-visible:outline-2 focus-visible:-outline-offset-4 focus-visible:outline-accent-400 sm:p-5 ${i === active ? "bg-slate-900" : "bg-slate-950 hover:bg-slate-900/70"}`}>
                <span class={`text-sm ${i === active ? "text-white" : "text-slate-400"}`}>{i === 0 ? "Paying all debt today" : slide.tile.question}</span>
                <span class={`text-base min-[400px]:text-lg font-extrabold tracking-tight whitespace-nowrap tabular-nums font-stretch-condensed sm:text-3xl lg:text-2xl xl:text-3xl ${slide.tile.value < 0 ? "text-rose-300" : "text-white"}`}>
                    {currency.format(slide.tile.value)}
                </span>
                <span class="mt-2 h-1 w-full overflow-hidden rounded-full bg-slate-800" aria-hidden="true">
                    <span class={`block h-full rounded-full ${meter.covered ? "bg-emerald-400" : "bg-rose-400"}`} style:width={`${meter.fill * 100}%`}></span>
                </span>
                <span class={`text-xs ${meter.covered ? "text-emerald-300" : "text-rose-300"}`}>{meter.text}</span>
            </button>
        {/each}
    </div>

    {#if slides[active]}
        <PositionCard tile={slides[active].tile} slices={slides[active].slices} />
    {/if}
</section>
