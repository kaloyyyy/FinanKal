import { error } from '@sveltejs/kit';
import type { PageServerLoad } from './$types';
import { loadNetPositions } from '$lib/server/netPosition';

// TODO: Replace with authenticated user id
const USER_ID = 'bcc539f6-fc94-4a2e-9ce6-3c03c0560204';

export const load: PageServerLoad = async ({ parent }) => {
    const { accounts } = await parent();
    if (!accounts) error(500, "Couldn't load your accounts");
    return {
        netPosition: await loadNetPositions(USER_ID, accounts)
    };
};
