import { isRedirect } from '@sveltejs/kit';
import type { LayoutServerLoad } from './$types';
import { getUserAccounts } from '$lib/server/api/accounts';

export const load: LayoutServerLoad = async () => ({
    // The open account still shows if the list beside it can't be loaded.
    accounts: await getUserAccounts().catch((error) => {
        if (isRedirect(error)) throw error;
        console.error('Accounts failed to load:', error);
        return null;
    })
});
