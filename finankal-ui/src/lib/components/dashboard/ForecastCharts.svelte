<script lang="ts">
    import { onMount } from "svelte";
    import Chart from "chart.js/auto";
    import { FORECAST_MONTHS, FORECAST_START, SCENARIOS, forecastNetWorth } from "$lib/utils/forecast";
    import { currency } from "$lib/utils/currency";

    type Point = { month: string; label: string; value: number };
    type Flow = { label: string; gained: number; lost: number };

    let { history = [], spending = [], gains = [], weeklyGains = [] }: {
        history: Point[]; spending: Point[]; gains: (Flow & { month: string })[]; weeklyGains: Flow[];
    } = $props();

    let weekly = $state(false);

    let netCanvas: HTMLCanvasElement;
    let spendCanvas: HTMLCanvasElement;
    let gainCanvas: HTMLCanvasElement;
    let weekCanvas: HTMLCanvasElement;

    // The page palette as hex: canvas can't read CSS variables.
    const TICK = "#94a3b8";
    const GRID = "#1e293b";
    const ACTUAL = "#3b82f6";
    const GAINED = "#059669"; // emerald-600: money in
    const LOST = "#dc2626"; // red-600: money out
    const peso = (v: number) => (v < 0 ? "-" : "") + "₱" + Math.round(Math.abs(v) / 1000).toLocaleString("en-PH") + "k";
    const signed = (v: number) => (v > 0 ? "+" : "") + currency.format(v);

    function addMonths(month: string, n: number) {
        const [y, m] = month.split("-").map(Number);
        return new Date(Date.UTC(y, m - 1 + n, 1)).toISOString().slice(0, 7);
    }
    const monthLabel = (month: string) =>
        new Date(`${month}-01T00:00:00Z`).toLocaleString("en-US", { month: "short", year: "2-digit", timeZone: "UTC" });

    onMount(() => {
        Chart.defaults.font.family = "Archivo, system-ui, sans-serif";
        const charts: Chart[] = [];
        const forecastMonths = Array.from({ length: FORECAST_MONTHS }, (_, i) => addMonths(FORECAST_START, i));
        const months = [...new Set([...history.map((p) => p.month), ...forecastMonths])].sort();
        const labels = months.map(monthLabel);
        const actual = new Map(history.map((p) => [p.month, p.value]));
        const last = history.at(-1);

        const scenarioLine = (spend: number) => {
            const values = new Map(forecastNetWorth(spend).slice(1).map((v, i) => [forecastMonths[i], v]));
            if (last) values.set(last.month, last.value); // start each line from where you are
            return months.map((m) => values.get(m) ?? null);
        };

        if (history.length) {
            charts.push(new Chart(netCanvas, {
                type: "line",
                data: {
                    labels,
                    datasets: [
                        ...SCENARIOS.map((s) => ({
                            label: s.label, data: scenarioLine(s.spend), borderColor: s.color, borderDash: [...s.dash],
                            borderWidth: 2, pointRadius: 0, pointHoverRadius: 4, tension: 0.2
                        })),
                        {
                            label: "Actual", data: months.map((m) => actual.get(m) ?? null), borderColor: ACTUAL,
                            borderWidth: 3, pointRadius: 0, pointHoverRadius: 4, tension: 0.2
                        }
                    ]
                },
                options: {
                    responsive: true, maintainAspectRatio: false, interaction: { mode: "index", intersect: false },
                    plugins: { legend: { labels: { color: TICK, boxWidth: 12 } }, tooltip: { callbacks: { label: (c) => `${c.dataset.label}: ${peso(c.parsed.y ?? 0)}` } } },
                    scales: {
                        x: { ticks: { color: TICK, maxTicksLimit: 10, maxRotation: 0 }, grid: { display: false } },
                        // Scenario A runs to millions of debt; clip it so the others stay readable.
                        y: { min: -1_500_000, ticks: { color: TICK, callback: (v) => peso(Number(v)) }, grid: { color: GRID } }
                    }
                }
            }));
        }

        if (spending.length) {
            const budget = (spend: number) => spending.map(() => spend);
            charts.push(new Chart(spendCanvas, {
                data: {
                    labels: spending.map((p) => p.label),
                    datasets: [
                        { type: "bar", order: 1, label: "Actual", data: spending.map((p) => p.value), backgroundColor: ACTUAL, borderRadius: 4, maxBarThickness: 24 },
                        ...SCENARIOS.map((s) => ({
                            type: "line" as const, label: s.label, data: budget(s.spend), borderColor: s.color,
                            borderDash: [...s.dash], borderWidth: 2, pointRadius: 0
                        }))
                    ]
                },
                options: {
                    responsive: true, maintainAspectRatio: false, interaction: { mode: "index", intersect: false },
                    plugins: { legend: { labels: { color: TICK, boxWidth: 12 } }, tooltip: { callbacks: { label: (c) => `${c.dataset.label}: ${peso(c.parsed.y ?? 0)}` } } },
                    scales: {
                        x: { ticks: { color: TICK }, grid: { display: false } },
                        y: { beginAtZero: true, ticks: { color: TICK, callback: (v) => peso(Number(v)) }, grid: { color: GRID } }
                    }
                }
            }));
        }

        // Gained above the line, lost below, net as a line; the zero line is drawn brighter than the grid.
        // Chart.js draws a higher order first, so order 1 on the bars keeps every line in front of them.
        const flowBars = (flows: (Flow | undefined)[]) => [
            { type: "bar" as const, order: 1, label: "Gained", data: flows.map((f) => f?.gained ?? null), backgroundColor: GAINED, borderRadius: 4, maxBarThickness: 24 },
            { type: "bar" as const, order: 1, label: "Lost", data: flows.map((f) => (f ? -f.lost : null)), backgroundColor: LOST, borderRadius: 4, maxBarThickness: 24 },
            {
                type: "line" as const, label: "Net", data: flows.map((f) => (f ? f.gained - f.lost : null)), borderColor: ACTUAL,
                backgroundColor: ACTUAL, borderWidth: 2, pointRadius: 3, pointHoverRadius: 5
            }
        ];
        const gainOptions = () => ({
            responsive: true, maintainAspectRatio: false, interaction: { mode: "index" as const, intersect: false },
            plugins: { legend: { labels: { color: TICK, boxWidth: 12 } }, tooltip: { callbacks: { label: (c: { dataset: { label?: string }; parsed: { y: number | null } }) => `${c.dataset.label}: ${signed(c.parsed.y ?? 0)}` } } },
            scales: {
                // Stacked on x only: a month's two bars share one slot, one up and one down, without adding up.
                x: { stacked: true, ticks: { color: TICK, maxTicksLimit: 12, maxRotation: 0 }, grid: { display: false } },
                y: { ticks: { color: TICK, callback: (v: string | number) => peso(Number(v)) }, grid: { color: (c: { tick?: { value: number } }) => (c.tick?.value === 0 ? TICK : GRID) } }
            }
        });

        if (gains.length) {
            // The next 12 forecast months only: scenario A's losses grow past ₱160k a month by 2030 and would flatten the rest.
            const gainMonths = [...new Set([...gains.map((p) => p.month), ...forecastMonths.slice(0, 12)])].sort();
            const actualFlow = new Map(gains.map((p) => [p.month, p]));
            const scenarioGains = (spend: number) => {
                const worth = forecastNetWorth(spend);
                const change = new Map(forecastMonths.map((m, i) => [m, worth[i + 1] - worth[i]]));
                return gainMonths.map((m) => change.get(m) ?? null);
            };
            charts.push(new Chart(gainCanvas, {
                data: {
                    labels: gainMonths.map(monthLabel),
                    datasets: [
                        ...flowBars(gainMonths.map((m) => actualFlow.get(m))),
                        ...SCENARIOS.map((s) => ({
                            type: "line" as const, label: s.label, data: scenarioGains(s.spend), borderColor: s.color,
                            borderDash: [...s.dash], borderWidth: 2, pointRadius: 0, pointHoverRadius: 4
                        }))
                    ]
                },
                options: gainOptions()
            }));
        }

        if (weeklyGains.length) {
            charts.push(new Chart(weekCanvas, {
                data: { labels: weeklyGains.map((p) => p.label), datasets: flowBars(weeklyGains) },
                options: gainOptions()
            }));
        }
        return () => charts.forEach((c) => c.destroy());
    });
</script>

<div class="rounded-2xl border border-slate-800 bg-slate-900 p-4 sm:p-6">
    <h2 class="text-lg font-semibold text-white">Forecast vs reality</h2>
    <p class="mt-1 max-w-[65ch] text-sm text-slate-400">
        Net worth and monthly spending (excluding transfers and loan costs) against three spending scenarios.
    </p>

    <div class="mt-6 h-64 sm:h-80" role="img" aria-label="Actual net worth against forecast scenarios A, B and C to 2030"><canvas bind:this={netCanvas}></canvas></div>
    <h3 class="mt-8 text-sm font-medium text-slate-300">Monthly spending</h3>
    <div class="mt-2 h-60" role="img" aria-label="Actual monthly spending against each scenario's budget"><canvas bind:this={spendCanvas}></canvas></div>

    <div class="mt-8 flex flex-wrap items-center justify-between gap-3">
        <h3 class="text-sm font-medium text-slate-300">Gained or lost each {weekly ? "week" : "month"}</h3>
        <div class="flex gap-1 rounded-lg border border-slate-800 p-1" role="group" aria-label="Gained or lost period">
            {#each [[false, "Monthly"], [true, "Weekly"]] as const as [id, name]}
                <button
                    type="button"
                    aria-pressed={weekly === id}
                    onclick={() => (weekly = id)}
                    class={`rounded-md px-3 py-1 text-xs font-medium ${weekly === id ? "bg-slate-700 text-white" : "text-slate-400 hover:text-white"}`}
                >{name}</button>
            {/each}
        </div>
    </div>
    <p class="mt-1 text-xs text-slate-500">{weekly ? "Monday to Sunday, last 26 weeks." : "Gained: income. Lost: every expense, loan interest and fees included. Net against each scenario's change in net worth."}</p>
    <!-- Both stay mounted so each chart is built once; Chart.js resizes a canvas when it is shown. -->
    <div class="mt-2 h-60" class:hidden={weekly} role="img" aria-label="Income and expenses each month, the net, and each scenario's monthly change in net worth for the next 12 months"><canvas bind:this={gainCanvas}></canvas></div>
    <div class="mt-2 h-60" class:hidden={!weekly} role="img" aria-label="Income, expenses and the net in each of the last 26 weeks"><canvas bind:this={weekCanvas}></canvas></div>
</div>
