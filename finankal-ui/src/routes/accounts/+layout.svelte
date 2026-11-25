<script lang="ts">
    import { page } from "$app/state";
    import AccountList from "$lib/components/accounts/AccountList.svelte";

    let { data, children } = $props();
    const current = $derived(page.params.id);
</script>

{#if current && data.accounts}
    <!-- An account is open: the list moves to the left (hidden on narrow screens, which use the back link). -->
    <div class="grid items-start gap-8 lg:grid-cols-[15rem_minmax(0,1fr)] min-[1100px]:grid-cols-[17.5rem_minmax(0,1fr)] 2xl:grid-cols-[clamp(18rem,calc(50vw-42.5rem),24rem)_minmax(0,1fr)]">
        <aside class="sticky top-4 hidden max-h-[calc(100dvh-8rem)] overflow-y-auto pr-1 lg:block">
            <AccountList accounts={data.accounts} {current} />
        </aside>
        <div class="min-w-0">
            <!-- Each account starts fresh: no open panel or half-filled dialog carried over. -->
            {#key current}
                {@render children()}
            {/key}
        </div>
    </div>
{:else}
    {@render children()}
{/if}
