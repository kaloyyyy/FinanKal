import { fail } from "@sveltejs/kit";
import type { Actions, PageServerLoad } from "./$types";
import { setPaikotLink } from "$lib/server/api/payables";
import { getUserFinancialSummary } from "$lib/server/api/users";
import {getRecentTransactions} from "$lib/server/api/transactions";
import { getLedgerEntries, getUserAccounts } from "$lib/server/api/accounts";
import { formatDate, formatMonth } from "$lib/utils/date";
import { loadNetPositions } from "$lib/server/netPosition";


const USER_ID =
    "bcc539f6-fc94-4a2e-9ce6-3c03c0560204";


export const load: PageServerLoad = async () => {

    const [summary, recentTransactions, accounts] = await Promise.all([
        getUserFinancialSummary(USER_ID),
        getRecentTransactions(USER_ID, 5),
        getUserAccounts(USER_ID)
    ]);

    const [netWorth, flowHistory, netPosition] = await Promise.all([
        loadNetWorthHistory(accounts).catch((error) => {
            console.error("Net worth history failed to load:", error);
            return { netWorthHistory: [], netWorthWeekly: [], netWorthDaily: [] };
        }),
        loadFlowHistory(accounts).catch((error) => {
            console.error("Spending and gains history failed to load:", error);
            return { spendingHistory: [], gainsHistory: [], weeklyGains: [] };
        }),
        loadNetPositions(USER_ID, accounts)
    ]);
    return { summary, recentTransactions, accounts, ...netWorth, ...flowHistory, userId: USER_ID, netPosition };
};

const MANILA = 8 * 60 * 60 * 1000;
const DAY = 24 * 60 * 60 * 1000;
const HISTORY_MONTHS = 12;
const HISTORY_WEEKS = 26;
const NET_WORTH_POINTS = 6; // days or weeks on the net worth chart
const dayOf = (createdAt?: string) => {
    const at = Date.parse(createdAt ?? "");
    return Number.isNaN(at) ? null : new Date(at + MANILA).toISOString().slice(0, 10);
};
const lastDays = (n: number) => Array.from({ length: n }, (_, i) => dayOf(new Date(Date.now() - (n - 1 - i) * DAY).toISOString())!);
const monthOf = (createdAt?: string) => {
    const at = Date.parse(createdAt ?? "");
    return Number.isNaN(at) ? null : new Date(at + MANILA).toISOString().slice(0, 7);
};
const lastMonths = (n: number) => {
    const today = new Date(Date.now() + MANILA);
    return Array.from({ length: n }, (_, i) => new Date(Date.UTC(today.getUTCFullYear(), today.getUTCMonth() - (n - 1) + i, 1)).toISOString().slice(0, 7));
};
/** Debt costs and transfers aren't living costs: transfers mostly cancel out, loan interest is booked up front. */
const NOT_SPENDING = new Set(["Outgoing Transfers", "Incoming Transfers", "Loan Interest", "Loan Fees", "Opening Balance Equity"]);

/** The Monday (yyyy-MM-dd) that starts createdAt's Philippine week. */
const weekOf = (createdAt?: string) => {
    const at = Date.parse(createdAt ?? "");
    if (Number.isNaN(at)) return null;
    const day = new Date(at + MANILA);
    return new Date(day.getTime() - ((day.getUTCDay() + 6) % 7) * DAY).toISOString().slice(0, 10);
};
const lastWeeks = (n: number) => {
    const monday = Date.parse(weekOf(new Date().toISOString())!);
    return Array.from({ length: n }, (_, i) => new Date(monday - (n - 1 - i) * 7 * DAY).toISOString().slice(0, 10));
};

/**
 * From the income and expense ledgers, for each of the last twelve months (this month: so far): what you spent on
 * everything but debt costs and transfers, and what you gained (income) and lost (every expense, debt costs included).
 * Also what you gained and lost in each of the last HISTORY_WEEKS weeks, Monday to Sunday. Opening balances and loan
 * proceeds are booked to Opening Balance Equity, so they're neither a gain nor a loss.
 */
async function loadFlowHistory(accounts: { id: string; name: string; type: string }[]) {
    const flows = accounts.filter((a) => a.type === "INCOME" || a.type === "EXPENSE");
    const ledgers = await Promise.all(flows.map((a) => getLedgerEntries(a.id)));
    const spent = new Map<string, number>();
    const gained = new Map<string, number>(), lost = new Map<string, number>();
    const gainedWeekly = new Map<string, number>(), lostWeekly = new Map<string, number>();
    const add = (sums: Map<string, number>, key: string, amount: number) => sums.set(key, (sums.get(key) ?? 0) + amount);
    flows.forEach((account, i) => {
        const income = account.type === "INCOME";
        const spending = !income && !NOT_SPENDING.has(account.name);
        for (const entry of ledgers[i]) {
            const month = monthOf(entry.createdAt), week = weekOf(entry.createdAt);
            if (!month || !week) continue;
            const debit = (entry.type === "DEBIT" ? 1 : -1) * Number(entry.amount);
            if (spending) add(spent, month, debit);
            // Income is credited, expenses debited.
            if (income) { add(gained, month, -debit); add(gainedWeekly, week, -debit); }
            else { add(lost, month, debit); add(lostWeekly, week, debit); }
        }
    });
    const first = (...sums: Map<string, number>[]) => sums.flatMap((s) => [...s.keys()]).sort()[0];
    const at = (sums: Map<string, number>, key: string) => Math.round(sums.get(key) ?? 0);
    const months = (from?: string) => lastMonths(HISTORY_MONTHS).filter((month) => from && month >= from);
    const weeksFrom = first(gainedWeekly, lostWeekly);
    return {
        spendingHistory: months(first(spent)).map((month) => ({ month, label: formatMonth(`${month}-01`), value: at(spent, month) })),
        gainsHistory: months(first(gained, lost))
            .map((month) => ({ month, label: formatMonth(`${month}-01`), gained: at(gained, month), lost: at(lost, month) })),
        weeklyGains: lastWeeks(HISTORY_WEEKS)
            .filter((week) => weeksFrom && week >= weeksFrom)
            .map((week) => ({ week, label: formatDate(week).slice(0, 6), gained: at(gainedWeekly, week), lost: at(lostWeekly, week) }))
    };
}

/**
 * Net worth at the end of each of the last twelve months, and of the last NET_WORTH_POINTS weeks and days (the
 * current one: so far), like the engine's net worth: debits − credits over what you have and what you owe.
 * Periods before the first entry are left out.
 * shortcut: reads every such account's whole ledger on each load; add an engine endpoint that sums by month if the dashboard gets slow.
 */
async function loadNetWorthHistory(accounts: { id: string; type: string }[]) {
    const ledgers = await Promise.all(
        accounts.filter((a) => ["ASSET", "LIABILITY", "CREDIT_CARD"].includes(a.type)).map((a) => getLedgerEntries(a.id))
    );
    const entries = ledgers.flat();
    const series = (keyOf: (createdAt?: string) => string | null, keys: string[]) => {
        // The change in each Philippine calendar period, in centavos.
        const changes = new Map<string, number>();
        for (const entry of entries) {
            const key = keyOf(entry.createdAt);
            if (!key) continue;
            changes.set(key, (changes.get(key) ?? 0) + (entry.type === "DEBIT" ? 1 : -1) * Math.round(Number(entry.amount) * 100));
        }
        const first = [...changes.keys()].sort()[0];
        return keys
            .filter((key) => first && key >= first)
            .map((key) => ({ key, value: [...changes].reduce((cents, [k, change]) => (k <= key ? cents + change : cents), 0) / 100 }));
    };
    const byDay = (p: { key: string; value: number }) => ({ label: formatDate(p.key).slice(0, 6), value: p.value });
    return {
        netWorthHistory: series(monthOf, lastMonths(HISTORY_MONTHS))
            .map(({ key, value }) => ({ month: key, label: formatMonth(`${key}-01`), value })),
        netWorthWeekly: series(weekOf, lastWeeks(NET_WORTH_POINTS)).map(byDay),
        netWorthDaily: series(dayOf, lastDays(NET_WORTH_POINTS)).map(byDay)
    };
}

export const actions: Actions = {
    /** Links an account's dues to the card that can pay them (paikot); without a card, removes the link. */
    setPaikot: async ({ request }) => {
        const fields = await request.formData();
        const accountId = fields.get("accountId");
        const cardId = fields.get("cardId");
        if (typeof accountId !== "string" || !accountId) return fail(400, { paikotError: "Choose the loan or card to pay." });
        try {
            await setPaikotLink(USER_ID, accountId, typeof cardId === "string" && cardId ? cardId : null, Number(fields.get("feePercent")) || 0);
        } catch (e) {
            console.error("Saving the paikot link failed:", e);
            return fail(400, { paikotError: "Couldn't save the link. Pay a loan or card with a different card, at a fee of 0 to 100%." });
        }
    }
};
