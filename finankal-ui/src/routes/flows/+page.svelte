<script lang="ts">
    import { goto } from "$app/navigation";
    import { currency } from "$lib/utils/currency";
    import { formatMonth } from "$lib/utils/date";
    import { COLUMNS, moneyFlowGraph, type GraphNode } from "$lib/utils/moneyFlowGraph";
    import PageHeader from "$lib/components/layout/PageHeader.svelte";

    let { data } = $props();

    let boxWidth = $state(0);
    let boxHeight = $state(0);
    // The layout takes the box's shape: a narrower viewBox gets centred, pulling the columns away from their titles.
    const graph = $derived.by(() => {
        const fitted = moneyFlowGraph(data.accounts, data.flows);
        const width = boxHeight ? (fitted.height * boxWidth) / boxHeight : 0;
        return width > fitted.width ? moneyFlowGraph(data.accounts, data.flows, width) : fitted;
    });
    let focus = $state<string | null>(null); // hovered / focused account: dims everything it doesn't touch

    // Account type → colour; arrows take the colour of where the money came from.
    const COLORS: Record<string, string> = {
        // The page palette (layout.css) as hex; cards take a violet of their own so they stand apart from banks.
        INCOME: "#83d890",
        EQUITY: "#a8a8a8",
        ASSET: "#dedede",
        CREDIT_CARD: "#b0a8e7",
        EXPENSE: "#ee8679"
    };
    const color = (type: string) => COLORS[type] ?? "#898989";

    const touches = (from: string, to: string) => !focus || focus === from || focus === to;
    const through = (n: GraphNode) => Math.max(n.inflow, n.outflow);

    function labelPosition(n: GraphNode) {
        if (n.column === 0) return { x: n.x - n.r - 10, y: n.y, anchor: "end" };
        if (n.column === 4) return { x: n.x + n.r + 10, y: n.y, anchor: "start" };
        return { x: n.x, y: n.y + n.r + 16, anchor: "middle" };
    }

    function pickMonth(event: Event) {
        const month = (event.currentTarget as HTMLSelectElement).value;
        goto(month ? `?month=${month}` : "?", { keepFocus: true, noScroll: true });
    }
</script>

<svelte:head>
    <title>Money flow | FinanKal</title>
</svelte:head>

<div class="space-y-8">
    <PageHeader title="Money flow" description="Where your money comes from and where it goes. Bigger circles move more money; thicker arrows carry more.">
        <label class="flex items-center gap-3 text-sm text-slate-400">
            Period
            <select
                    value={data.month}
                    onchange={pickMonth}
                    class="rounded-xl border border-slate-700 bg-slate-950 px-3 py-2 text-white outline-none focus:border-accent-500"
            >
                <option value="">All time</option>
                {#each data.months as month}
                    <option value={month}>{formatMonth(`${month}-01`)}</option>
                {/each}
            </select>
        </label>
    </PageHeader>

    {#if graph.edges.length}
        <!-- Breaks out of the page's padded column: the graph needs the full window width, the lists below don't. -->
        <section class="relative left-1/2 w-[calc(100vw-var(--rail-w))] -translate-x-1/2 border-y border-slate-800 bg-slate-900/50 py-6 sm:py-10">
            <div class="mx-auto max-w-[1800px] px-4 sm:px-8">
            <div class="relative mb-4 hidden h-5 text-sm text-slate-500 sm:block" aria-hidden="true">
                {#each COLUMNS as c}
                    <span class="absolute -translate-x-1/2 whitespace-nowrap" style:left={`${c.at * 100}%`}>{c.title}</span>
                {/each}
            </div>

            <p class="mb-3 text-xs text-slate-500 sm:hidden">Swipe sideways to see the whole graph.</p>
            <div class="overflow-x-auto" bind:clientWidth={boxWidth} bind:clientHeight={boxHeight}>
                <svg
                        viewBox={`0 0 ${graph.width} ${graph.height}`}
                        class="block w-full min-w-[900px] sm:h-[calc(100dvh-11rem)] sm:min-h-[420px]"
                        role="img"
                        aria-label="Money flow between your accounts"
                >
                    {#each graph.edges as edge (edge.id)}
                        <g
                                opacity={touches(edge.from.id, edge.to.id) ? 0.85 : 0.08}
                                class="transition-opacity"
                        >
                            <title>{edge.from.name} → {edge.to.name}: {currency.format(edge.amount)} ({edge.transactions} {edge.transactions === 1 ? "transaction" : "transactions"})</title>
                            <path
                                    d={edge.path}
                                    fill="none"
                                    stroke={color(edge.from.type)}
                                    stroke-width={edge.width}
                                    stroke-linecap="round"
                            />
                            <polygon points={edge.arrow} fill={color(edge.from.type)} />
                        </g>
                    {/each}

                    {#each graph.nodes as n (n.id)}
                        {@const label = labelPosition(n)}
                        <g
                                role="button"
                                tabindex="0"
                                aria-label={`${n.name}: ${currency.format(n.inflow)} in, ${currency.format(n.outflow)} out`}
                                class="cursor-pointer outline-none"
                                onmouseenter={() => (focus = n.id)}
                                onmouseleave={() => (focus = null)}
                                onfocus={() => (focus = n.id)}
                                onblur={() => (focus = null)}
                                onclick={() => goto(`/accounts/${n.id}`)}
                                onkeydown={(e) => e.key === "Enter" && goto(`/accounts/${n.id}`)}
                                opacity={!focus || focus === n.id || graph.edges.some((e) => (e.from.id === focus && e.to.id === n.id) || (e.to.id === focus && e.from.id === n.id)) ? 1 : 0.3}
                        >
                            <title>{n.name}: {currency.format(n.inflow)} in, {currency.format(n.outflow)} out</title>
                            <circle cx={n.x} cy={n.y} r={n.r} fill="#181818" stroke={color(n.type)} stroke-width="3" />
                            <circle cx={n.x} cy={n.y} r={n.r - 3} fill={color(n.type)} opacity="0.18" />
                            <text x={label.x} y={label.y} text-anchor={label.anchor} dominant-baseline="middle" class="fill-white text-[13px] font-semibold" stroke="#0e0e0e" stroke-width="4" paint-order="stroke">
                                {n.name}
                            </text>
                            <text x={label.x} y={label.y + 16} text-anchor={label.anchor} dominant-baseline="middle" class="fill-slate-400 text-[12px] tabular-nums" stroke="#0e0e0e" stroke-width="4" paint-order="stroke">
                                {currency.format(through(n))}
                            </text>
                        </g>
                    {/each}
                </svg>
            </div>
            </div>
        </section>

        <!-- The same numbers as text, biggest first -->
        <section class="rounded-2xl border border-slate-800 bg-slate-900" aria-labelledby="flows-heading">
            <h2 id="flows-heading" class="px-4 pt-5 text-lg font-semibold text-white sm:px-6 sm:pt-6">Biggest movements</h2>
            <ul class="mt-3 divide-y divide-slate-800 border-t border-slate-800">
                {#each [...graph.edges].sort((a, b) => b.amount - a.amount).slice(0, 12) as edge (edge.id)}
                    <li class="flex items-center justify-between gap-4 px-4 py-3 text-sm sm:px-6">
                        <span class="min-w-0 truncate text-slate-300">
                            <span style:color={color(edge.from.type)}>{edge.from.name}</span>
                            <span class="text-slate-600">→</span>
                            <span style:color={color(edge.to.type)}>{edge.to.name}</span>
                        </span>
                        <span class="shrink-0 text-right tabular-nums">
                            <span class="font-semibold text-white">{currency.format(edge.amount)}</span>
                            <span class="block text-xs text-slate-500">{edge.transactions} {edge.transactions === 1 ? "transaction" : "transactions"}</span>
                        </span>
                    </li>
                {/each}
            </ul>
        </section>
    {:else}
        <p class="rounded-2xl border border-slate-800 bg-slate-900 p-12 text-center text-sm text-slate-400">
            No money moved {data.month ? `in ${formatMonth(`${data.month}-01`)}` : "yet"}. Import a statement to see where it goes.
        </p>
    {/if}
</div>
