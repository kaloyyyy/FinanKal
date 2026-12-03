<script lang="ts">
    import AccountBadge from "$lib/components/accounts/AccountBadge.svelte";
    import { groupAccounts } from "$lib/utils/accounts";
    import { currency } from "$lib/utils/currency";
    import type { Account } from "$lib/server/api/accounts";

    // The accounts beside an open one: pick another without going back.
    let { accounts, current }: { accounts: Account[]; current: string } = $props();

    const groups = $derived(groupAccounts(accounts).groups);

    let nav: HTMLElement;
    // Coming from the overview, the open account may be further down the list.
    $effect(() => {
        current;
        nav.querySelector('[aria-current="page"]')?.scrollIntoView({ block: "nearest" });
    });
</script>

<nav bind:this={nav} aria-label="Accounts" class="space-y-5">
    {#each groups as group (group.title)}
        {#if group.total === null}
            <!-- Income and expense categories are many; they stay folded unless one is open. -->
            <details open={group.items.some((a) => a.id === current)}>
                <summary class="cursor-pointer rounded-lg px-2 py-1 text-sm font-semibold text-slate-300 hover:text-white focus-visible:outline-2 focus-visible:outline-accent-500">
                    {group.title} <span class="font-normal text-slate-500">{group.items.length}</span>
                </summary>
                {@render list(group.items)}
            </details>
        {:else}
            <div>
                <h2 class="flex items-baseline justify-between gap-2 px-2 py-1 text-sm font-semibold text-slate-300">
                    {group.title}
                    <span class="font-normal text-slate-500 tabular-nums">{currency.format(group.total)}</span>
                </h2>
                {@render list(group.items)}
            </div>
        {/if}
    {/each}
</nav>

{#snippet list(items: (Account & { amount: number })[])}
    <ul class="mt-1 space-y-0.5">
        {#each items as account (account.id)}
            <li>
                <a href={`/accounts/${account.id}`} aria-current={account.id === current ? "page" : undefined}
                   class={`flex items-center gap-3 rounded-xl px-2 py-2 transition-colors focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-accent-500 ${account.id === current ? "bg-slate-800" : "hover:bg-slate-900"}`}>
                    <AccountBadge name={account.name} type={account.type} />
                    <span class="min-w-0">
                        <span class="block truncate text-sm font-medium text-white">{account.name}</span>
                        <span class={`block text-sm tabular-nums ${account.amount < 0 ? "text-rose-400" : "text-slate-400"}`}>{currency.format(account.amount)}</span>
                    </span>
                </a>
            </li>
        {/each}
    </ul>
{/snippet}
