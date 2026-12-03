<script lang="ts">
    import { onMount } from "svelte";
    import Chart from "chart.js/auto";
    import { FORECAST_MONTHS, FORECAST_START, SCENARIOS, forecastNetWorth } from "$lib/utils/forecast";

    type Point = { month: string; label: string; value: number };

    let { history = [], spending = [] }: { history: Point[]; spending: Point[] } = $props();

    let netCanvas: HTMLCanvasElement;
    let spendCanvas: HTMLCanvasElement;

    // The page palette (layout.css) as hex: canvas can't read CSS variables.
    const TICK = "#a7b1a9";
    const GRID = "#24312b";
    const ACTUAL = "#d4aa60";
    const peso = (v: number) => (v < 0 ? "-" : "") + "₱" + Math.round(Math.abs(v) / 1000).toLocaleString("en-PH") + "k";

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
            const values = new Map(forecastNetWorth(spend).map((v, i) => [forecastMonths[i], v]));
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
                        { type: "bar", label: "Actual", data: spending.map((p) => p.value), backgroundColor: ACTUAL, borderRadius: 4, maxBarThickness: 24 },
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
        return () => charts.forEach((c) => c.destroy());
    });
</script>

<div class="rounded-2xl border border-slate-800 bg-slate-900 p-4 sm:p-6">
    <h2 class="text-lg font-semibold text-white">Forecast vs reality</h2>
    <p class="mt-1 max-w-[65ch] text-sm text-slate-400">
        Net worth and monthly spending (excluding transfers and loan costs) against three spending scenarios.
    </p>

    <div class="mt-6 h-64 sm:h-80"><canvas bind:this={netCanvas} role="img" aria-label="Actual net worth against forecast scenarios A, B and C to 2030"></canvas></div>
    <h3 class="mt-8 text-sm font-medium text-slate-300">Monthly spending</h3>
    <div class="mt-2 h-60"><canvas bind:this={spendCanvas} role="img" aria-label="Actual monthly spending against each scenario's budget"></canvas></div>
</div>
