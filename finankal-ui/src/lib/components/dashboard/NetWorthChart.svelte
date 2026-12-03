<script lang="ts">
    import { currency } from "$lib/utils/currency";

    type Point = { label: string; value: number };

    let { points = [] }: { points: Point[] } = $props();

    const W = 600;
    const H = 220;
    const PAD = 20;

    const compact = new Intl.NumberFormat("en-PH", { style: "currency", currency: "PHP", notation: "compact", maximumFractionDigits: 1 });

    // The scale always includes zero, so debt hangs below the zero line and savings rise above it.
    const scale = $derived.by(() => {
        const values = points.map((p) => p.value);
        const min = Math.min(0, ...values);
        const range = Math.max(0, ...values) - min || 1;
        return (value: number) => H - PAD - ((value - min) / range) * (H - PAD * 2);
    });
    const zero = $derived(scale(0));
    // Each point sits mid-column, above its month and amount.
    const coords = $derived(points.length < 2 ? [] : points.map((p, i) => [((i + 0.5) / points.length) * W, scale(p.value)]));

    const line = $derived(coords.map(([x, y]) => `${x},${y}`).join(" "));
    const area = $derived(coords.length ? `M${coords[0][0]},${zero} L${line.replaceAll(" ", " L")} L${coords.at(-1)![0]},${zero} Z` : "");
</script>

<div class="h-full rounded-2xl border border-slate-800 bg-slate-900 p-4 sm:p-6">
    <div class="flex items-baseline justify-between gap-3">
        <h2 class="text-lg font-semibold text-white">Net worth over time</h2>
        <p class="text-sm text-slate-400">Last {points.length || 6} months</p>
    </div>

    {#if coords.length === 0}
        <div class="mt-6 flex h-56 items-center justify-center rounded-xl border border-dashed border-slate-800 text-sm text-slate-500">
            Not enough history yet to chart your net worth.
        </div>
    {:else}
        <div class="mt-6">
            <div class="relative">
            <span class="absolute left-0 -translate-y-full text-xs text-slate-500" style="top: {(zero / H) * 100}%">₱0</span>
            <svg viewBox="0 0 {W} {H}" class="h-40 w-full sm:h-56" preserveAspectRatio="none" role="img" aria-label="Net worth trend">
                <line x1="0" y1={zero} x2={W} y2={zero} stroke="#64748b" stroke-width="1" stroke-dasharray="4 4" vector-effect="non-scaling-stroke" />
                <path d={area} fill="#3b82f6" fill-opacity="0.15" />
                <polyline points={line} fill="none" stroke="#3b82f6" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" vector-effect="non-scaling-stroke" />
            </svg>
            </div>
            <div class="mt-2 grid auto-cols-fr grid-flow-col text-center text-xs text-slate-500 tabular-nums">
                {#each points as p}
                    <div title={currency.format(p.value)}>
                        <div>{p.label}</div>
                        <div class="font-medium text-slate-200">{compact.format(p.value)}</div>
                    </div>
                {/each}
            </div>
        </div>
    {/if}
</div>
