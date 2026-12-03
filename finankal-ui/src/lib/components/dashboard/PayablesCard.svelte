<script lang="ts">
    import { onMount } from "svelte";
    import { currency } from "$lib/utils/currency";
    import { formatDate, formatMonth } from "$lib/utils/date";
    import { positionTiles, runForecast, type CardLimit, type NetPositions, type Payable, type PayableMonth } from "$lib/utils/payables";
    import type { UnionBankInstallmentPlan } from "$lib/utils/unionBankInstallments";
    import type { Account } from "$lib/server/api/accounts";
    import NetPositionTile from "./NetPositionTile.svelte";
    import PaikotCard from "./PaikotCard.svelte";

    let {
        thisMonth,
        nextMonth,
        monthAfter,
        positions,
        paikot,
        paikotThisMonth,
        paikotMonth,
        paikotMoves,
        paikotError = "",
        cardLimits,
        accounts,
        userId
    }: { thisMonth: PayableMonth; nextMonth: PayableMonth; monthAfter: PayableMonth; positions: NetPositions; paikot: PayableMonth; paikotThisMonth: PayableMonth; paikotMonth: string; paikotMoves: Payable[]; paikotError?: string; cardLimits: CardLimit[]; accounts: Account[]; userId: string } = $props();
    const left = (amount: number) => (amount < 0 ? "text-amber-300" : "text-slate-200");

    const month = (key: string) => formatMonth(`${key}-01`);
    const plansKey = `finankal-card-installments-v1-${userId}`;
    let cardPlans = $state<UnionBankInstallmentPlan[]>([]);
    let plansReady = $state(false);
    const planDues = (key: string) => cardPlans.flatMap((plan) => {
        const card = accounts.find((account) => account.id === plan.cardId);
        if (!card) return [];
        return plan.rows.filter((row) => row.number >= plan.nextNumber && row.number > 0).flatMap((row) => {
            const offset = row.number - plan.nextNumber;
            const [year, month, day] = plan.nextDueDate.split("-").map(Number);
            const targetMonth = month - 1 + offset;
            const endDay = new Date(Date.UTC(year, targetMonth + 1, 0)).getUTCDate();
            const dueDate = new Date(Date.UTC(year, targetMonth, Math.min(day, endDay))).toISOString().slice(0, 10);
            return dueDate.slice(0, 7) === key ? [{
                name: plan.name, accountId: card.id, accountName: card.name, dueDate,
                amount: row.principal + row.interest, installmentNumber: row.number, installments: plan.term,
                principal: row.principal, interest: row.interest
            } satisfies Payable & { principal: number; interest: number }] : [];
        });
    });
    const nextInstallments = $derived(planDues(nextMonth.month));
    const dueNextMonth = $derived({ ...nextMonth, total: nextMonth.total + nextInstallments.reduce((sum, item) => sum + item.amount, 0), items: [...nextMonth.items, ...nextInstallments].sort((a, b) => a.dueDate.localeCompare(b.dueDate)) });
    const total = (items: { amount: number }[]) => items.reduce((sum, item) => sum + item.amount, 0);
    const forecastPositions = $derived.by(() => {
        const planned = [0, total(nextInstallments), total(planDues(monthAfter.month))];
        return { ...positions, months: runForecast(positions.money, positions.months.map((m, i) => ({ ...m, due: m.due + planned[i] }))) };
    });
    const tiles = $derived(positionTiles(forecastPositions, [thisMonth.month, nextMonth.month, monthAfter.month], month));
    const dues = $derived([
        { label: "Due this month", ...thisMonth },
        { label: "Due next month", ...dueNextMonth }
    ]);

    onMount(() => {
        try {
            const saved: unknown = JSON.parse(localStorage.getItem(plansKey) ?? "[]");
            if (Array.isArray(saved)) cardPlans = saved.filter((plan): plan is UnionBankInstallmentPlan =>
                !!plan && typeof plan === "object" && typeof (plan as UnionBankInstallmentPlan).id === "string" &&
                typeof (plan as UnionBankInstallmentPlan).cardId === "string" && Array.isArray((plan as UnionBankInstallmentPlan).rows));
        } catch { cardPlans = []; }
        plansReady = true;
    });

    $effect(() => {
        if (plansReady) {
            try { localStorage.setItem(plansKey, JSON.stringify(cardPlans)); } catch { /* forecast remains available until this page closes */ }
        }
    });

</script>

<section class="rounded-2xl border border-slate-800 bg-slate-900" aria-labelledby="positions-heading">
    <div class="p-4 pb-2 sm:p-6 sm:pb-2">
        <h2 id="positions-heading" class="text-lg font-semibold text-white">Net position</h2>
        <p class="mt-1 text-sm text-slate-400">What you have against what you owe, now, this month and over the next two.</p>
    </div>

    <!-- Phones: the tiles are a timeline you swipe through, the next one peeking in at the edge. -->
    <ul class="flex snap-x snap-mandatory scroll-px-4 gap-3 overflow-x-auto p-4 pt-3 [scrollbar-width:none] md:grid md:grid-cols-2 md:gap-4 md:overflow-visible md:p-6 md:pt-4 xl:grid-cols-4">
        {#each tiles as tile}
            <li class="w-[85%] max-w-sm shrink-0 snap-start md:w-auto md:max-w-none">
                <NetPositionTile {tile} />
            </li>
        {/each}
    </ul>

    <div class="grid grid-cols-1 border-t border-slate-800 sm:grid-cols-3 sm:divide-x sm:divide-slate-800">
        {#each dues as due}
            <div class="border-b border-slate-800 p-4 last:border-b-0 sm:border-b-0 sm:p-6">
                <div class="flex items-baseline justify-between gap-3">
                    <p class="text-sm font-medium text-slate-300">
                        {due.label} <span class="text-slate-500">· {month(due.month)}</span>
                    </p>
                    <p class={`text-base font-semibold tabular-nums ${due.total > 0 ? "text-amber-400" : "text-emerald-400"}`}>
                        {currency.format(due.total)}
                    </p>
                </div>

                {#if due.items.length}
                    <ul class="mt-3 space-y-2">
                        {#each due.items as item}
                            <li class="flex items-start justify-between gap-3 text-sm">
                                <span class="min-w-0">
                                    <span class="block truncate text-slate-200">{item.name}</span>
                                    <span class="text-xs text-slate-500 tabular-nums">
                                        Due {formatDate(item.dueDate)}{item.installmentNumber && item.installments ? ` · ${item.installmentNumber}/${item.installments}` : ""}{"principal" in item ? ` · principal ${currency.format(item.principal)}, interest ${currency.format(item.interest)}` : ""}
                                    </span>
                                </span>
                                <span class="shrink-0 text-slate-300 tabular-nums">{currency.format(item.amount)}</span>
                            </li>
                        {/each}
                    </ul>
                {:else}
                    <p class="mt-3 text-sm text-slate-500">Nothing left to pay.</p>
                {/if}

                {#if due.label === "Due next month" && cardPlans.length}
                    <div class="mt-4 space-y-2 border-t border-slate-800 pt-3">
                        <p class="text-xs font-medium text-slate-300">Credit card installment forecasts</p>
                        {#each cardPlans as plan}
                            <div class="flex items-start justify-between gap-2 rounded-lg bg-slate-950/70 p-2 text-xs">
                                <span class="min-w-0"><span class="block truncate text-slate-300">{plan.name} · {plan.reference || "No reference"}</span><span class="text-slate-500">{currency.format(plan.monthlyInstallment)} monthly · next #{plan.nextNumber} {formatDate(plan.nextDueDate)}</span></span>
                                <button class="text-slate-500 hover:text-rose-300" aria-label="Remove installment forecast" onclick={() => cardPlans = cardPlans.filter((entry) => entry.id !== plan.id)}>Remove</button>
                            </div>
                        {/each}
                    </div>
                {/if}
            </div>
        {/each}
        <PaikotCard {paikot} plain={nextMonth} paikotNow={paikotThisMonth} plainNow={thisMonth} month={paikotMonth} moves={paikotMoves} {accounts} error={paikotError} />
    </div>

    {#if cardLimits.length}
        <div class="border-t border-slate-800 p-6">
            <p class="text-sm font-medium text-slate-300">Card spending limits</p>
            <p class="mt-1 text-xs text-slate-500">
                What each card has left to spend as its dues get paid. Unpaid installments hold the limit until they're paid.
            </p>
            <div class="mt-3 overflow-x-auto">
                <table class="w-full min-w-[36rem] text-sm tabular-nums">
                    <thead>
                        <tr class="text-xs text-slate-500">
                            <th scope="col" class="sticky left-0 bg-slate-900 pb-2 text-left font-normal">Card</th>
                            <th scope="col" class="pb-2 text-right font-normal">Limit</th>
                            <th scope="col" class="pb-2 text-right font-normal">Now</th>
                            <th scope="col" class="pb-2 text-right font-normal">After {month(thisMonth.month)} dues</th>
                            <th scope="col" class="pb-2 text-right font-normal">After {month(nextMonth.month)} dues</th>
                            <th scope="col" class="pb-2 text-right font-normal">With paikot</th>
                        </tr>
                    </thead>
                    <tbody class="divide-y divide-slate-800/70">
                        {#each cardLimits as card (card.id)}
                            <tr>
                                <th scope="row" class="sticky left-0 bg-slate-900 py-2 pr-3 text-left font-normal text-slate-200">{card.name}</th>
                                <td class="py-2 text-right text-slate-400">{currency.format(card.limit)}</td>
                                <td class={`py-2 text-right ${left(card.now)}`}>{currency.format(card.now)}</td>
                                <td class={`py-2 text-right ${left(card.afterThisMonth)}`}>{currency.format(card.afterThisMonth)}</td>
                                <td class={`py-2 text-right ${left(card.afterNextMonth)}`}>{currency.format(card.afterNextMonth)}</td>
                                <td class={`py-2 text-right ${card.short ? "text-amber-300" : left(card.afterPaikot)}`}>
                                    {currency.format(card.afterPaikot)}
                                    {#if card.short}
                                        <span class="block text-xs">{currency.format(card.short.amount)} short on {formatDate(card.short.date)}</span>
                                    {/if}
                                </td>
                            </tr>
                        {/each}
                    </tbody>
                </table>
            </div>
        </div>
    {/if}
</section>
