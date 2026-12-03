/** One unpaid installment, as GET /api/users/{id}/payables returns it. dueDate is yyyy-MM-dd. */
export interface Payable {
    name: string;
    accountId: string;
    accountName: string;
    dueDate: string;
    scheduledDate?: string;
    amount: number;
    installmentNumber: number | null;
    installments: number | null;
    sourceAccountId?: string | null;
    scheduleId?: string | null;
    occurrenceId?: string | null;
    /** How much of the amount holds a card's limit until paid (installment principal); unset = all of it. */
    principal?: number | null;
    /** The plan's monthly interest rate, e.g. 1.78805; unset = none. */
    monthlyRatePercent?: number | null;
    /** A card installment already in a card bill listed alongside (same due date): shown in its plan, never summed. */
    onBill?: boolean;
    /** Paikot: set when a card is linked to pay this account's dues. Charge it from payFrom to payBy and the due moves to dueDate. */
    paikot?: { cardId: string; cardName: string; payFrom: string; payBy: string; dueDate: string; fee: number } | null;
}

/** Each due where it lands once its linked card pays it: on the card's next due date, with the fee added. */
export const applyPaikot = (payables: Payable[]): Payable[] =>
    payables.map((p) =>
        p.paikot
            ? { ...p, dueDate: p.paikot.dueDate, amount: Math.round((Number(p.amount) + Number(p.paikot.fee)) * 100) / 100 }
            : p
    );

/** A card's spending limit now and as its dues get paid. Amounts are what's left to spend. */
export interface CardLimit {
    id: string;
    name: string;
    limit: number;
    now: number;
    afterThisMonth: number; // once this month's dues on the card are paid
    afterNextMonth: number; // and next month's
    afterPaikot: number; // and after the paikot charges put on it in that time
    short: { amount: number; date: string } | null; // the first paikot charge that doesn't fit
}

/**
 * What the card owes and its unpaid installments hold the limit: their principal when the plan has a monthly
 * rate, like the bank counts it, else the whole installment. Each due paid frees what it held (on its due
 * date, or when another card pays it), and a paikot charge on the card takes the amount plus the fee.
 */
export function cardLimits(
    accounts: { id: string; name: string; type: string; balance: number; creditLimit?: number }[],
    payables: Payable[],
    thisMonth: string,
    nextMonth: string
): CardLimit[] {
    const cents = (n: number) => Math.round(Number(n) * 100);
    const held = (p: Payable) => cents(p.principal ?? p.amount);
    const total = (items: Payable[]) => items.reduce((c, p) => c + held(p), 0);
    const until = (p: Payable, month: string) => p.dueDate.slice(0, 7) <= month;
    return accounts
        .filter((a) => a.type === "CREDIT_CARD" && a.creditLimit != null)
        .map((card) => {
            const own = payables.filter((p) => p.accountId === card.id);
            // The card's dues are its bills (what it owes) plus its unpaid installments, some already on the current bill.
            const now = cents(card.creditLimit!) - Math.max(-cents(card.balance), total(own));
            const afterThisMonth = now + total(own.filter((p) => until(p, thisMonth)));
            const afterNextMonth = now + total(own.filter((p) => until(p, nextMonth)));
            // In date order, payments before charges on the same day: repay first, then borrow again.
            const events = [
                ...own.filter((p) => until(p, nextMonth)).map((p) => ({ date: p.paikot?.payBy ?? p.dueDate, cents: held(p) })),
                ...payables
                    .filter((p) => p.paikot?.cardId === card.id && until(p, nextMonth))
                    .map((p) => ({ date: p.paikot!.payBy, cents: -cents(p.amount) - cents(p.paikot!.fee) }))
            ].sort((a, b) => a.date.localeCompare(b.date) || b.cents - a.cents);
            let left = now;
            let short: CardLimit["short"] = null;
            for (const e of events) {
                left += e.cents;
                if (e.cents < 0 && left < 0 && !short) short = { amount: -left / 100, date: e.date };
            }
            return {
                id: card.id, name: card.name, limit: Number(card.creditLimit),
                now: now / 100, afterThisMonth: afterThisMonth / 100, afterNextMonth: afterNextMonth / 100,
                afterPaikot: left / 100, short
            };
        });
}

export interface PayableMonth {
    month: string; // yyyy-MM
    total: number;
    items: Payable[];
}

/**
 * What's owed in total, in the current month and in the next one (Philippine calendar).
 * Overdue installments from earlier months count as this month's: they're due now.
 */
export function summarizePayables(payables: Payable[], today: Date) {
    const thisMonth = monthKey(today);
    const ahead = (n: number) => monthKey(new Date(Date.UTC(today.getUTCFullYear(), today.getUTCMonth() + n, 1)));
    const nextMonth = ahead(1);
    const monthAfter = ahead(2);
    const pick = (match: (month: string) => boolean): PayableMonth => {
        const items = payables.filter((p) => match(p.dueDate.slice(0, 7)));
        return { month: "", total: sum(items), items };
    };
    return {
        total: sum(payables),
        thisMonth: { ...pick((m) => m <= thisMonth), month: thisMonth },
        nextMonth: { ...pick((m) => m === nextMonth), month: nextMonth },
        monthAfter: { ...pick((m) => m === monthAfter), month: monthAfter }
    };
}

export interface ForecastMonth {
    start: number; // what you have, then what the month before leaves
    salary: number; // predicted pay landing since the month before's bills
    due: number;
    value: number; // start + salary − due
}

export interface NetPositions {
    money: number; // in your bank and wallet accounts
    debt: number; // owed on loan and card accounts
    salaryEndOnly: boolean; // this month's mid pay is in and its end pay isn't
    salaryMonths: number; // how many months the salary averages are over (0 = no salary history)
    net: number; // money − debt
    months: ForecastMonth[]; // this month, then the ones after it
}

/** Runs the money forward month by month: each month starts with what the one before it leaves. */
export function runForecast(money: number, months: { salary: number; due: number }[]): ForecastMonth[] {
    const cents = (n: number) => Math.round(Number(n) * 100);
    let left = cents(money);
    return months.map(({ salary, due }) => {
        const start = left;
        left += cents(salary) - cents(due);
        return { start: start / 100, salary: cents(salary) / 100, due: cents(due) / 100, value: left / 100 };
    });
}

/**
 * Money is what bank and wallet accounts hold; debt is what loan and card accounts owe (balances are
 * debits − credits, so an amount owed is negative). Mid-month and end-of-month pay differ, so each is
 * averaged on its own, over past months that had it. dues holds this month's total, then each later month's.
 * Bills fall at the start of a month and its salary counts at the end, so a month's pay covers the next one's bills.
 */
export function netPositions(
    accounts: { type: string; balance: number }[],
    payHistory: { mid: number; end: number }[],
    thisMonthPay: { mid: number; end: number } | undefined,
    dues: number[]
): NetPositions {
    const cents = (n: number) => Math.round(Number(n) * 100);
    const money = accounts.filter((a) => a.type === "ASSET").reduce((c, a) => c + cents(a.balance), 0);
    const debt = accounts
        .filter((a) => a.type === "LIABILITY" || a.type === "CREDIT_CARD")
        .reduce((c, a) => c + Math.max(0, -cents(a.balance)), 0);
    const average = (amounts: number[]) => {
        const paid = amounts.filter((s) => s > 0);
        return paid.length ? Math.round(paid.reduce((c, s) => c + cents(s), 0) / paid.length) : 0;
    };
    const mid = average(payHistory.map((p) => p.mid));
    const end = average(payHistory.map((p) => p.end));
    // This month only has what hasn't arrived yet; later months get a full month.
    // None of it helps with this month's bills.
    const remaining = thisMonthPay ? (thisMonthPay.mid > 0 ? 0 : mid) + (thisMonthPay.end > 0 ? 0 : end) : 0;
    return {
        money: money / 100,
        debt: debt / 100,
        salaryEndOnly: !!thisMonthPay && thisMonthPay.mid > 0 && thisMonthPay.end <= 0,
        salaryMonths: payHistory.filter((p) => p.mid > 0 || p.end > 0).length,
        net: (money - debt) / 100,
        months: runForecast(money / 100, dues.map((due, i) => ({ salary: (i === 0 ? 0 : i === 1 ? remaining : mid + end) / 100, due })))
    };
}

export interface PositionTile {
    label: string;
    hint: string;
    question: string; // what this position answers, in plain words
    when: string; // the period it covers
    value: number;
    terms: { sign: "" | "+" | "−"; label: string; amount: number }[];
}

/** Net position now, then each forecast month, as labelled sums, so each result can be checked at a glance. */
export function positionTiles(positions: NetPositions, monthKeys: string[], monthLabel: (m: string) => string): PositionTile[] {
    const history = `${positions.salaryMonths} ${positions.salaryMonths === 1 ? "month" : "months"}`;
    return [
        {
            label: "Net position",
            hint: "Everything you have, minus everything you owe",
            question: "If you paid every debt today",
            when: "All loans and cards",
            value: positions.net,
            terms: [
                { sign: "", label: "You have", amount: positions.money },
                { sign: "−", label: "You owe", amount: positions.debt }
            ]
        },
        ...positions.months.map((m, i): PositionTile => {
            const name = monthLabel(monthKeys[i]);
            const before = i > 0 ? monthLabel(monthKeys[i - 1]) : "";
            const pay = i > 1 ? "a full month's salary" : positions.salaryEndOnly ? "the end-of-month pay" : "the salary still to come";
            const hint = !positions.salaryMonths
                ? "No salary history yet, so none is predicted"
                : i === 0
                    ? "Bills come first: this month's salary counts at its end"
                    : m.salary === 0
                        ? `No more salary expected in ${before}`
                        : `With ${pay} at the end of ${before}, averaged over the last ${history}`;
            return {
                label: i === 0 ? `This month · ${name}` : i === 1 ? `Next month · ${name}` : name,
                hint,
                question: i === 0 ? "After this month's bills" : i === 1 ? "After next month's bills" : `After ${name} bills`,
                when: name,
                value: m.value,
                terms: [
                    { sign: "", label: i === 0 ? "You have" : `Left after ${monthLabel(monthKeys[i - 1])}`, amount: m.start },
                    { sign: "+", label: before ? `Salary at end of ${before}` : "Predicted salary", amount: m.salary },
                    { sign: "−", label: "Due", amount: m.due }
                ]
            };
        })
    ];
}

/** One account's share of a term in a position's split bar. */
export interface Slice {
    id: string;
    name: string;
    amount: number;
    predicted?: boolean; // not in the account yet (predicted salary)
    label?: string; // shown in the legend instead of name (name still picks the bank colour)
}

/** Installments grouped by the account they pay down, biggest first, as bar slices. */
export function slicesByAccount(items: Payable[]): Slice[] {
    const byAccount = new Map<string, Slice>();
    for (const p of items) {
        const slice = byAccount.get(p.accountId) ?? { id: `due-${p.accountId}`, name: p.accountName, amount: 0 };
        slice.amount = Math.round((slice.amount + Number(p.amount)) * 100) / 100;
        byAccount.set(p.accountId, slice);
    }
    return [...byAccount.values()].sort((a, b) => b.amount - a.amount);
}

/**
 * How much of what's going out the money coming in covers, for a position's meter.
 * fill is 0–1; text says it in words. Small shares keep one decimal ("1.5%") so they don't read as 0%.
 */
export function coverage(tile: PositionTile): { fill: number; covered: boolean; text: string } {
    const cents = (n: number) => Math.round(n * 100);
    const have = tile.terms.filter((t) => t.sign !== "−").reduce((c, t) => c + cents(t.amount), 0);
    const owe = tile.terms.filter((t) => t.sign === "−").reduce((c, t) => c + cents(t.amount), 0);
    if (owe <= 0) return { fill: 1, covered: true, text: "Nothing due" };
    if (have >= owe) return { fill: 1, covered: true, text: `Covered, with ${money(have - owe)} to spare` };
    const share = (Math.max(have, 0) / owe) * 100;
    const pct = share < 10 ? Math.round(share * 10) / 10 : Math.round(share);
    return { fill: Math.max(have, 0) / owe, covered: false, text: `Covers ${pct}% of it, ${money(owe - have)} short` };
}

const money = (cents: number) =>
    new Intl.NumberFormat("en-PH", { style: "currency", currency: "PHP" }).format(cents / 100);

// Sum in centavos so 943.37 + 3723.50 is exactly 4666.87.
const sum = (items: Payable[]) => items.reduce((cents, p) => cents + Math.round(Number(p.amount) * 100), 0) / 100;

const monthKey = (d: Date) => d.toISOString().slice(0, 7);
