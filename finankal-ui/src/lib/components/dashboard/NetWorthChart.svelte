<script lang="ts">
    type Point = { label: string; value: number };

    let { points = [] }: { points: Point[] } = $props();

    const W = 600;
    const H = 220;
    const PAD = 20;

    // Map values into the SVG box; flat series sits mid-height.
    const coords = $derived.by(() => {
        if (points.length < 2) return [];
        const values = points.map((p) => p.value);
        const min = Math.min(...values);
        const range = Math.max(...values) - min || 1;
        return points.map((p, i) => [
            (i / (points.length - 1)) * W,
            H - PAD - ((p.value - min) / range) * (H - PAD * 2)
        ]);
    });

    const line = $derived(coords.map(([x, y]) => `${x},${y}`).join(" "));
    const area = $derived(coords.length ? `M0,${H} L${line.replaceAll(" ", " L")} L${W},${H} Z` : "");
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
            <svg viewBox="0 0 {W} {H}" class="h-40 w-full sm:h-56" preserveAspectRatio="none" role="img" aria-label="Net worth trend">
                <defs>
                    <linearGradient id="netWorthFill" x1="0" y1="0" x2="0" y2="1">
                        <stop offset="0%" stop-color="#dedede" stop-opacity="0.22" />
                        <stop offset="100%" stop-color="#dedede" stop-opacity="0" />
                    </linearGradient>
                </defs>
                {#each [20, 70, 120, 170] as y}
                    <line x1="0" y1={y} x2={W} y2={y} stroke="#292929" stroke-width="1" />
                {/each}
                <path d={area} fill="url(#netWorthFill)" />
                <polyline points={line} fill="none" stroke="#dedede" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round" vector-effect="non-scaling-stroke" />
            </svg>
            <div class="mt-2 flex justify-between text-xs text-slate-500 tabular-nums">
                {#each points as p}<span>{p.label}</span>{/each}
            </div>
        </div>
    {/if}
</div>
