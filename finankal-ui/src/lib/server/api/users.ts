import { api } from "./client";

export async function getUserFinancialSummary(userId: string) {
    const [totalCredit, totalDebit, netWorth] = await Promise.all([
        api<number>(`/api/users/${userId}/total-credit`),
        api<number>(`/api/users/${userId}/total-debit`),
        api<number>(`/api/users/${userId}/net-worth`)
    ]);

    return {
        // Money received / assets side
        totalCredit,

        // Money owed / liabilities side
        totalDebit,

        // Assets - liabilities
        netWorth
    };
}
