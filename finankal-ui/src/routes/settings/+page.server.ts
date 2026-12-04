import { fail, isRedirect, redirect } from "@sveltejs/kit";
import type { Actions, PageServerLoad } from "./$types";
import { ApiError } from "$lib/server/api/client";
import { deleteAccount, getProfile, setStatementName } from "$lib/server/api/me";
import { SESSION_COOKIE, logoutUrl } from "$lib/server/auth/oidc";

export const load: PageServerLoad = async () => ({ profile: await getProfile() });

export const actions: Actions = {
    statementName: async ({ request }) => {
        const name = String((await request.formData()).get("statementName") ?? "").trim();
        if (name.length > 255) return fail(400, { statementError: "At most 255 characters.", statementName: name });
        try {
            await setStatementName(name);
        } catch (e) {
            if (isRedirect(e)) throw e;
            return fail(e instanceof ApiError && e.status < 500 ? e.status : 500, { statementError: "Could not save.", statementName: name });
        }
        return { statementSaved: true };
    },

    delete: async ({ request, url, cookies }) => {
        if ((await request.formData()).get("confirm") !== "DELETE") return fail(400, { deleteError: 'Type DELETE to confirm.' });
        try {
            await deleteAccount();
        } catch (e) {
            if (isRedirect(e)) throw e;
            return fail(500, { deleteError: "Could not delete the account." });
        }
        cookies.delete(SESSION_COOKIE, { path: "/" });
        redirect(303, logoutUrl(url));
    }
};
