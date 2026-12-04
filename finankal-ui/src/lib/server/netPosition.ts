import { isRedirect } from "@sveltejs/kit";
import { getMoneyFlows } from "$lib/server/api/flows";
import { getPayables } from "$lib/server/api/payables";
import { applyPaikot, cardLimits, netPositions, summarizePayables } from "$lib/utils/payables";

// The income account statement imports file payroll under (BankStatementParser.category).
const SALARY_ACCOUNT = "Salary Income";
const SALARY_MONTHS = 3;

/**
 * Net position now, this month and the next two, plus the installments behind them.
 * Null when payables can't be loaded, so a page can leave the section out instead of failing.
 */
export async function loadNetPositions(
    accounts: { id: string; name: string; type: string; balance: number; creditLimit?: number }[]
) {
    // Philippine calendar, so a month starts at Manila midnight.
    const today = new Date(Date.now() + 8 * 60 * 60 * 1000);
    // This month, then the last few complete ones, each split into its mid-month and end-of-month pay.
    // shortcut: payday is told apart by date (mid ≤ 20th < end); an end pay slipping into the next month counts as mid.
    const salaryRanges = Array.from({ length: SALARY_MONTHS + 1 }, (_, i) => {
        const day = (month: number, date: number) =>
            new Date(Date.UTC(today.getUTCFullYear(), month, date)).toISOString().slice(0, 10);
        const month = today.getUTCMonth() - i;
        return [[day(month, 1), day(month, 20)], [day(month, 21), day(month + 1, 0)]];
    }).flat();

    const [payables, salaryFlows] = await Promise.all([
        // A card installment on a bill is already in that bill's amount.
        getPayables().then((all) => all.filter((p) => !p.onBill)).catch((error) => {
            if (isRedirect(error)) throw error;
            console.error("Payables failed to load:", error);
            return null;
        }),
        Promise.all(salaryRanges.map(([from, to]) => getMoneyFlows(from, to))).catch((error) => {
            if (isRedirect(error)) throw error;
            console.error("Salary history failed to load:", error);
            return [];
        })
    ]);
    if (!payables) return null;

    const due = summarizePayables(payables, today);
    const salaryAccount = accounts.find((a) => a.type === "INCOME" && a.name === SALARY_ACCOUNT);
    const paydays = salaryFlows.map((flows) =>
        flows.filter((f) => f.fromAccountId === salaryAccount?.id).reduce((sum, f) => sum + f.amount, 0)
    );
    // [this month, ...history]; empty when the salary history failed to load.
    const [thisMonthPay, ...payHistory] = Array.from({ length: paydays.length / 2 }, (_, i) => ({
        mid: paydays[i * 2],
        // A past November's end pay carries the 13th-month bonus, a one-off: leave it out of the averages.
        end: i > 0 && (today.getUTCMonth() - i + 12) % 12 === 10 ? 0 : paydays[i * 2 + 1]
    }));

    // The account the salary is paid into: the one that received the most of it.
    const into = new Map<string, number>();
    for (const flows of salaryFlows) {
        for (const f of flows) {
            if (f.fromAccountId === salaryAccount?.id) into.set(f.toAccountId, (into.get(f.toAccountId) ?? 0) + f.amount);
        }
    }
    const salaryAccountId = [...into.entries()].sort((a, b) => b[1] - a[1])[0]?.[0];
    const salaryInto = accounts.find((a) => a.id === salaryAccountId);

    // Paikot is only for the next dues: the month of the earliest unpaid one (this month when overdue).
    // Later dues stay where they are.
    const earliest = payables.reduce((m, p) => (p.dueDate < m ? p.dueDate : m), "9999").slice(0, 7);
    const paikotMonth = earliest > due.thisMonth.month && payables.length ? earliest : due.thisMonth.month;
    const current = payables.map((p) => (p.dueDate.slice(0, 7) <= paikotMonth ? p : { ...p, paikot: null }));
    // Both months again, with each of those moved onto the card that pays it: the cash still needed.
    const moved = summarizePayables(applyPaikot(current), today);

    return {
        thisMonth: due.thisMonth,
        nextMonth: due.nextMonth,
        monthAfter: due.monthAfter,
        paikot: moved.nextMonth,
        paikotThisMonth: moved.thisMonth,
        paikotMonth,
        // Every due a link moves, soonest charge first: what to pay with which card, and when.
        paikotMoves: payables.filter((p) => p.paikot).sort((a, b) => a.paikot!.payBy.localeCompare(b.paikot!.payBy)),
        cardLimits: cardLimits(accounts, current,due.thisMonth.month, due.nextMonth.month),
        positions: netPositions(accounts, payHistory, thisMonthPay,
            [due.thisMonth.total, due.nextMonth.total, due.monthAfter.total]),
        salaryInto: salaryInto ? { id: salaryInto.id, name: salaryInto.name } : null
    };
}
