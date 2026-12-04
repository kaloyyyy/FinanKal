import { api } from "./client";

/** GET /api/me: the signed-in user's id (the dashboard keys browser-side plans by it). */
export const getMe = () => api<{ userId: string }>(`/api/me`);

export async function getUserFinancialSummary() {
    const [totalCredit, totalDebit, netWorth] = await Promise.all([
        api<number>(`/api/me/total-credit`),
        api<number>(`/api/me/total-debit`),
        api<number>(`/api/me/net-worth`)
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
