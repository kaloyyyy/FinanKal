import type { LayoutServerLoad } from './$types';
import { getUserAccounts } from '$lib/server/api/accounts';

// TODO: Replace with authenticated user id
const USER_ID = 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204';

export const load: LayoutServerLoad = async () => ({
    // The open account still shows if the list beside it can't be loaded.
    accounts: await getUserAccounts(USER_ID).catch((error) => {
        console.error('Accounts failed to load:', error);
        return null;
    })
});
