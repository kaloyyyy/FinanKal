import { error, fail, redirect, isRedirect } from "@sveltejs/kit";
import { getUserAccounts } from "$lib/server/api/accounts";
import { deleteTransaction, getTransaction, updateTransaction } from "$lib/server/api/transactions";
import type { Actions, PageServerLoad } from "./$types";


/** Where "back" goes: the account ledger the user came from, else the transaction list. */
function backTo(url: URL): string {
    const from = url.searchParams.get("from");
    // Only this app's account pages, so the link can't send the user elsewhere.
    return from && /^\/accounts\/[\w-]+$/.test(from) ? from : "/transactions";
}

export const load: PageServerLoad = async ({ params, url }) => {
    try {
        const [transaction, accounts] = await Promise.all([
            getTransaction(params.id),
            getUserAccounts()
        ]);
        // The API returns entries in no fixed order: money's source (credit) first, then where it went, each by name.
        transaction.entries?.sort(
            (a, b) => a.type.localeCompare(b.type) || (a.accountName ?? "").localeCompare(b.accountName ?? "") || (a.id ?? "").localeCompare(b.id ?? "")
        );
        return {
            transaction,
            accounts: accounts.map(({ id, name, type }) => ({ id, name, type })),
            back: backTo(url)
        };
    } catch (e) { if (isRedirect(e)) throw e;
        console.error(e);
        throw error(404, "Transaction not found");
    }
};

export const actions: Actions = {
    update: async ({ request, params }) => {
        const raw = (await request.formData()).get("transaction");
        if (typeof raw !== "string") {
            return fail(400, { error: "The changes didn't reach the server. Try again." });
        }
        try {
            await updateTransaction(params.id, JSON.parse(raw));
            return { saved: true };
        } catch (e) { if (isRedirect(e)) throw e;
            console.error("Updating transaction failed:", e);
            return fail(400, { error: (e as Error).message });
        }
    },

    delete: async ({ params, url }) => {
        try {
            await deleteTransaction(params.id);
        } catch (e) { if (isRedirect(e)) throw e;
            console.error("Deleting transaction failed:", e);
            return fail(400, { error: (e as Error).message });
        }
        throw redirect(303, backTo(url));
    }
};
