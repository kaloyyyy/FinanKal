import type { Account } from "$lib/server/api/accounts";

// Balances come from the engine as debit − credit, so what you owe is negative.
const OWED = ["CREDIT_CARD", "LIABILITY", "PAYABLE"];
const HELD = ["ASSET", "RECEIVABLE"];
const HIDDEN = ["CLEARING", "EQUITY"];

// Income and expense categories read the other way round: earned is positive, spent is negative.
export const shownBalance = (a: Pick<Account, "type" | "balance">) =>
    a.type === "INCOME" || a.type === "EXPENSE" ? 0 - Number(a.balance) : Number(a.balance);

/** Accounts as the lists show them: what you have, what you owe (as a positive amount) and the rest. */
export function groupAccounts(all: Account[]) {
    const accounts = all.filter((a) => !HIDDEN.includes(a.type)).map((a) => ({ ...a, balance: Number(a.balance) }));
    const held = accounts.filter((a) => HELD.includes(a.type)).map((a) => ({ ...a, amount: a.balance }));
    const owed = accounts.filter((a) => OWED.includes(a.type)).map((a) => ({ ...a, amount: 0 - a.balance } /* not -balance: that shows -₱0.00 */));
    const other = accounts.filter((a) => !HELD.includes(a.type) && !OWED.includes(a.type)).map((a) => ({ ...a, amount: shownBalance(a) }));
    const sum = (list: { amount: number }[]) => list.reduce((t, a) => t + a.amount, 0);
    return {
        accounts,
        held,
        owed,
        groups: [
            { title: "What you have", items: held, total: sum(held) },
            { title: "What you owe", items: owed, total: sum(owed) },
            { title: "Other accounts", items: other, total: null }
        ].filter((g) => g.items.length > 0)
    };
}
