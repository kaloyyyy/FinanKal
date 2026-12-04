import { fail, isRedirect } from "@sveltejs/kit";
import type { Actions } from "./$types";

import { clearUserTransactions, getUserTransactions } from "$lib/server/api/transactions";
import { getUserAccounts } from "$lib/server/api/accounts";


export async function load() {
    // Accounts let the page show names instead of account ids on each entry.
    const [result, accounts] = await Promise.all([
        getUserTransactions(),
        getUserAccounts()
    ]);

    return {
        transactions: result.transactions,
        total: result.total,
        accounts
    };
}

export const actions: Actions = {
    clear: async () => {
        try {
            const { deletedTransactions } = await clearUserTransactions();
            return { cleared: deletedTransactions };
        } catch (error) { if (isRedirect(error)) throw error;
            console.error("Clearing transactions failed:", error);
            return fail(500, { clearError: "Transactions couldn't be cleared. Check that the API is running and try again." });
        }
    }
};
