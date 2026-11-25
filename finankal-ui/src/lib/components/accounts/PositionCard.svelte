<script lang="ts">
    import { currency } from "$lib/utils/currency";
    import { type PositionTile, type Slice } from "$lib/utils/payables";
    import { bankBackground } from "$lib/utils/bankColors";

    let {
        tile,
        slices = {}
    }: {
        tile: PositionTile;
        /** Per term index, the accounts that make it up; a term without slices is one line. */
        slices?: Record<number, Slice[]>;
    } = $props();

    // The sum as a tally, one line per account where known, like adding it up on paper.
    const lines = $derived(
        tile.terms.flatMap((term, i) => {
            const minus = term.sign === "−";
            const parts = slices[i]?.length
                ? slices[i]
                      .filter((s) => s.amount !== 0)
                      .map((s) => ({
                          id: s.id,
                          label: s.label ?? s.name,
                          amount: s.amount,
                          background: bankBackground(s.name, minus ? "owed" : s.predicted ? "predicted" : "held")
                      }))
                : [{ id: `term-${i}`, label: term.label, amount: term.amount, background: null }];
            return parts.map((p) => ({ ...p, sign: term.sign }));
        })
    );

    // Money on one side, what goes out on the other; bars share one scale so the sides compare.
    const sides = $derived([
        { title: "Money", items: lines.filter((l) => l.sign !== "−" && l.amount !== 0), minus: false },
        { title: "Going out", items: lines.filter((l) => l.sign === "−" && l.amount !== 0), minus: true }
    ]);
    const largest = $derived(Math.max(1, ...lines.map((l) => Math.abs(l.amount))));
    const total = (items: { amount: number }[]) => items.reduce((c, l) => c + Math.round(l.amount * 100), 0) / 100;
</script>

<div class="p-5 sm:p-6">
    <h3 class="font-semibold text-white">{tile.question}</h3>
    <p class="text-sm text-slate-400">{tile.when}</p>

    <div class="mt-5 grid gap-x-12 gap-y-8 md:grid-cols-2">
        {#each sides as side (side.title)}
            <table class="w-full self-start text-sm">
                <caption class="border-b border-slate-700 pb-2 text-left">
                    <span class="flex items-baseline justify-between gap-3">
                        <span class="font-semibold text-slate-200">{side.title}</span>
                        <span class={`text-base font-semibold tabular-nums ${side.minus ? "text-rose-300" : "text-emerald-300"}`}>{currency.format(total(side.items))}</span>
                    </span>
                </caption>
                <tbody>
                    {#each side.items as line (line.id)}
                        <tr>
                            <th scope="row" class="pt-3 pr-3 text-left font-normal text-slate-300">
                                {line.label}
                                <span class="mt-1.5 block h-2 rounded-sm bg-slate-800" aria-hidden="true">
                                    <span class={`block h-full rounded-sm ${line.background ? "" : side.minus ? "bg-rose-500" : "bg-emerald-500"}`}
                                          style:width={`${Math.max((Math.abs(line.amount) / largest) * 100, 1)}%`}
                                          style:background={line.background}></span>
                                </span>
                            </th>
                            <td class="w-px pt-3 align-top whitespace-nowrap text-right text-slate-100 tabular-nums">{currency.format(line.amount)}</td>
                        </tr>
                    {:else}
                        <tr><td class="pt-3 text-slate-500">Nothing {side.minus ? "due" : "here"}.</td></tr>
                    {/each}
                </tbody>
            </table>
        {/each}
    </div>
</div>
