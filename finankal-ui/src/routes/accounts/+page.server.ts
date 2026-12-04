import { error } from '@sveltejs/kit';
import type { PageServerLoad } from './$types';
import { loadNetPositions } from '$lib/server/netPosition';

// TODO: Replace with authenticated user id

export const load: PageServerLoad = async ({ parent }) => {
    const { accounts } = await parent();
    if (!accounts) error(500, "Couldn't load your accounts");
    return {
        netPosition: await loadNetPositions(accounts)
    };
};
