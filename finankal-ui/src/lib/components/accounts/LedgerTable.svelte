<script lang="ts">
    import { formatDate, formatMonth, statementDate } from "$lib/utils/date";
    import type {LedgerEntryDto} from "$lib/types/ledger";
    import {currency} from "$lib/utils/currency.ts";

    const roundMoney = (amount: number) => Math.round(amount * 100) / 100;
    const oldestFirst = (a: LedgerEntryDto, b: LedgerEntryDto) =>
        Date.parse(a.createdAt ?? "") - Date.parse(b.createdAt ?? "") || (a.transactionId ?? "").localeCompare(b.transactionId ?? "");
    const newestFirst = (a: LedgerEntryDto, b: LedgerEntryDto) => oldestFirst(b, a);

    interface Props {
        entries: LedgerEntryDto[];
        billingDay?: number;
        statementShift?: string;
        signed?: boolean; // +/− on accounts that hold or owe money; categories show plain amounts
        selected?: string | null; // the transaction open in the side panel
        onopen: (transactionId: string) => void;
        only?: (transactionId?: string) => boolean; // hides other rows; month totals still count every entry
    }

    let {entries, billingDay, statementShift, signed = true, selected = null, onopen, only}: Props = $props();

    // A plain click opens the side panel; Ctrl/⌘/middle click still opens the full page in a new tab.
    function open(event: MouseEvent, transactionId: string) {
        if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey || event.button !== 0) return;
        event.preventDefault();
        onopen(transactionId);
    }
    const byStatement = $derived(Number(billingDay) > 0);

    interface Month {
        label: string; // "NOV 2026"
        key: string;
        start: number;
        end: number;
        spent: number;
        paid: number;
        entries: LedgerEntryDto[];
    }

    function statementDateFor(value: string | undefined): string {
        const date = new Date(value ?? "");
        if (Number.isNaN(date.getTime())) return "";
        const parts = manilaDateParts(date);
        const month = Number(parts.month) - 1;
        const entryDate = `${parts.year}-${parts.month}-${parts.day}`;
        const close = statementClose(Number(parts.year), month);
        return entryDate <= close ? close : statementClose(Number(parts.year), month + 1);
    }

    function manilaDateParts(date: Date) {
        return Object.fromEntries(new Intl.DateTimeFormat("en-CA", {
            timeZone: "Asia/Manila", year: "numeric", month: "2-digit", day: "2-digit"
        }).formatToParts(date).map((part) => [part.type, part.value]));
    }

    function calendarMonthKey(value: string | undefined): string {
        const date = new Date(value ?? "");
        if (Number.isNaN(date.getTime())) return "";
        const parts = manilaDateParts(date);
        return `${parts.year}-${parts.month}`;
    }

    const statementClose = (year: number, month: number) => statementDate(year, month, Number(billingDay), statementShift);

    function statementGroup(entry: LedgerEntryDto): string {
        const nextClose = statementDateFor(entry.createdAt);
        // Card repayments are DEBIT entries: debits increase the card's signed balance toward zero.
        if (entry.type !== "DEBIT" || entry.description === "Opening balance" || !nextClose) return nextClose;
        const parts = manilaDateParts(new Date(entry.createdAt ?? ""));
        const entryDate = `${parts.year}-${parts.month}-${parts.day}`;
        const year = Number(parts.year), month = Number(parts.month) - 1;
        const thisClose = statementClose(year, month);
        if (entryDate >= thisClose) return thisClose;
        return statementClose(year, month - 1);
    }

    // Card payments settle closed statements oldest-first; any excess rolls forward to the next statement.
    const months = $derived.by(() => {
        const chronologicalEntries = [...entries].sort(oldestFirst);
        type Group = Month & { openingBalance: number; payments: LedgerEntryDto[] };
        const grouped = new Map<string, Group>();
        const groupFor = (key: string): Group => {
            let group = grouped.get(key);
            if (!group) {
                group = { key, label: byStatement ? `Statement ending ${formatDate(key)}` : formatMonth(`${key}-01`), start: 0, end: 0, spent: 0, paid: 0, entries: [], openingBalance: 0, payments: [] };
                grouped.set(key, group);
            }
            return group;
        };
        for (const entry of chronologicalEntries) {
            const key = byStatement
                ? entry.type === "DEBIT" && entry.description !== "Opening balance"
                    ? statementGroup(entry)
                    : statementDateFor(entry.createdAt)
                : calendarMonthKey(entry.createdAt);
            const group = groupFor(key);
            const amount = Number(entry.amount);
            if (byStatement && entry.type === "DEBIT" && entry.description !== "Opening balance") {
                group.payments.push(entry);
            } else {
                if (!byStatement) group.end += (entry.type === "DEBIT" ? 1 : -1) * amount;
                if (entry.description === "Opening balance") group.openingBalance += (entry.type === "DEBIT" ? 1 : -1) * amount;
                else if (byStatement && entry.type === "CREDIT") group.spent = roundMoney(group.spent + amount);
                group.entries.push(entry);
            }
        }

        const result = [...grouped.values()].sort((a, b) => a.key.localeCompare(b.key));
        if (!byStatement) {
            let monthBalance = 0;
            for (const group of result) {
                const change = group.end;
                group.start = monthBalance + group.openingBalance;
                monthBalance += change;
                group.end = monthBalance;
                group.entries.sort(newestFirst);
            }
            return result.reverse();
        }
        let balance = 0;
        let carriedPayments: { entry: LedgerEntryDto; amount: number }[] = [];
        for (const group of result) {
            group.start = balance + group.openingBalance;
            const dueBeforePayments = group.start - group.spent;
            const paymentQueue = [
                ...carriedPayments,
                ...group.payments.sort(oldestFirst).map((entry) => ({ entry, amount: Number(entry.amount) }))
            ];
            carriedPayments = [];
            let remainingDue = Math.max(0, -dueBeforePayments);
            for (const payment of paymentQueue) {
                const applied = roundMoney(Math.min(payment.amount, remainingDue));
                if (applied > 0) {
                    const description = payment.amount < Number(payment.entry.amount) ? `${payment.entry.description ?? "Payment"} · statement allocation` : payment.entry.description;
                    group.entries.push({ ...payment.entry, amount: applied, description });
                    group.paid = roundMoney(group.paid + applied);
                    remainingDue = roundMoney(remainingDue - applied);
                }
                if (payment.amount > applied) carriedPayments.push({ entry: payment.entry, amount: roundMoney(payment.amount - applied) });
            }
            group.end = dueBeforePayments + group.paid;
            balance = group.end;
            group.entries.sort(newestFirst);
        }

        if (byStatement && carriedPayments.length && result.length) {
            const last = result[result.length - 1];
            const nextDate = new Date(`${last.key}T00:00:00Z`);
            nextDate.setUTCDate(nextDate.getUTCDate() + 1);
            const nextKey = statementDateFor(nextDate.toISOString().slice(0, 10));
            const future = groupFor(nextKey);
            future.start = balance;
            future.paid = carriedPayments.reduce((sum, payment) => sum + payment.amount, 0);
            future.end = balance + future.paid;
            future.entries = carriedPayments.map(({ entry, amount }) => ({
                ...entry, amount,
                description: amount < Number(entry.amount) ? `${entry.description ?? "Payment"} · statement allocation` : entry.description
            }));
            future.entries.sort(newestFirst);
            result.push(future);
        }
        return result.reverse();
    });

    // Filtered after grouping, so balances and statement allocation stay those of the whole account.
    const shown = $derived(only
        ? months.map((m) => ({ ...m, entries: m.entries.filter((e) => only(e.transactionId)) })).filter((m) => m.entries.length)
        : months);
</script>

<div class="space-y-8">
    {#each shown as month}
        <section>
            <header class="border-b border-slate-700 pb-3">
                <div class="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-1">
                    <h3 class="font-semibold text-white">{month.label}</h3>
                    {#if byStatement}
                        <span class={`text-sm font-semibold tabular-nums ${Math.abs(month.end) < 0.005 ? "text-emerald-300" : month.end < 0 ? "text-amber-300" : "text-brass-300"}`}>
                            {Math.abs(month.end) < 0.005 ? "Paid" : month.end < 0 ? `Still owed ${currency.format(-month.end)}` : `Credit balance ${currency.format(month.end)}`}
                        </span>
                    {:else}
                        <span class="font-semibold text-white tabular-nums">{currency.format(month.end)}</span>
                    {/if}
                </div>
                <p class="mt-1 flex flex-wrap gap-x-4 text-xs text-slate-400 tabular-nums">
                    <span>Start {currency.format(month.start)}</span>
                    {#if byStatement}
                        <span>Spent {currency.format(month.spent)}</span>
                        <span>Paid {currency.format(month.paid)}</span>
                        <span>After payments {currency.format(month.end)}</span>
                    {/if}
                </p>
            </header>

            <ul class="divide-y divide-slate-800/70">
                {#each month.entries as entry}
                    <li>
                        {#if entry.transactionId}
                            <a href={`/transactions/${entry.transactionId}?from=${encodeURIComponent(`/accounts/${entry.accountId}`)}`}
                               onclick={(e) => open(e, entry.transactionId!)}
                               aria-haspopup="dialog"
                               class={`-mx-3 flex items-center gap-4 rounded-lg px-3 py-3 transition focus-visible:outline-2 focus-visible:outline-brass-500 ${selected === entry.transactionId ? "bg-brass-500/15" : "hover:bg-slate-900"}`}>
                                {@render row(entry)}
                            </a>
                        {:else}
                            <div class="-mx-3 flex items-center gap-4 px-3 py-3">{@render row(entry)}</div>
                        {/if}
                    </li>
                {/each}
            </ul>
        </section>
    {:else}
        <p class="rounded-2xl border border-dashed border-slate-700 px-6 py-12 text-center text-sm text-slate-400">
            No transactions yet. Add one with New Transaction.
        </p>
    {/each}
</div>

{#snippet row(entry: LedgerEntryDto)}
    {@const [mon, day] = formatDate(entry.createdAt).split(" ")}
    <span class="w-9 shrink-0 text-center leading-tight">
        <span class="block text-lg font-semibold text-slate-200 tabular-nums">{day ?? "—"}</span>
        <span class="block text-xs text-slate-500 capitalize">{day ? mon.toLowerCase() : ""}</span>
    </span>
    <span class="min-w-0 flex-1 break-words text-slate-100">{entry.description || "No description"}</span>
    <span class={`shrink-0 font-semibold whitespace-nowrap tabular-nums ${entry.type === "DEBIT" ? "text-emerald-400" : "text-slate-100"}`}>
        <span class="sr-only">{entry.type === "DEBIT" ? "Debit" : "Credit"}</span>
        {signed ? (entry.type === "DEBIT" ? "+" : "−") : ""}{currency.format(Number(entry.amount))}
    </span>
{/snippet}
