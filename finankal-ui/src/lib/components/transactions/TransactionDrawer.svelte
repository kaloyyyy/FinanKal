<script lang="ts">
    import { enhance } from "$app/forms";
    import { afterNavigate, invalidateAll, preloadData } from "$app/navigation";
    import { MediaQuery } from "svelte/reactivity";
    import { ReceiptText, X } from "lucide-svelte";
    import AccountBadge from "$lib/components/accounts/AccountBadge.svelte";
    import TransactionEditForm from "./TransactionEditForm.svelte";
    import { currency } from "$lib/utils/currency";
    import { formatDate } from "$lib/utils/date";
    import type { ActionResult } from "@sveltejs/kit";

    // A transaction on the right, using the /transactions/[id] page's loader and actions.
    // Wide screens keep the panel beside the ledger, waiting for a pick; narrower ones slide it over.
    let { onchange }: { onchange?: (selected: string | null) => void } = $props();

    const docked = new MediaQuery("(min-width: 1280px)");
    let dialog = $state<HTMLDialogElement>();
    let id = $state<string | null>(null);
    let detail = $state<any>(null); // the transaction page's load data
    let editing = $state(false);
    let busy = $state(false);
    let error = $state("");

    async function load(transactionId: string) {
        const result = await preloadData(`/transactions/${transactionId}`).catch(() => null);
        if (id !== transactionId) return; // another row was opened, or the panel closed, meanwhile
        if (result?.type === "loaded" && result.status === 200) detail = result.data;
        else error = "Couldn't load this transaction. Close the panel and try again.";
    }

    export function open(transactionId: string) {
        id = transactionId;
        detail = null;
        editing = false;
        error = "";
        onchange?.(id);
        load(transactionId);
    }

    $effect(() => {
        if (id && !docked.current && dialog && !dialog.open) dialog.showModal();
    });

    function close() {
        if (dialog?.open) dialog.close(); // its close event clears the selection
        else closed();
    }

    function closed() {
        id = null;
        onchange?.(null);
    }

    // Following an account link inside the panel leaves it.
    afterNavigate(() => close());

    async function saved(result: ActionResult) {
        if (result.type !== "success") {
            error = result.type === "failure" ? String(result.data?.error ?? "Couldn't save the changes.") : "Couldn't save the changes.";
            return;
        }
        error = "";
        editing = false;
        await invalidateAll(); // the balance and ledger behind the panel, and the cached preload
        if (id) await load(id);
    }

    const time = (value: string) =>
        new Date(value).toLocaleTimeString("en-PH", { hour: "numeric", minute: "2-digit", timeZone: "Asia/Manila" });
    const amount = $derived(
        (detail?.transaction.entries ?? []).filter((e: any) => e.type === "DEBIT").reduce((cents: number, e: any) => cents + Math.round(Number(e.amount) * 100), 0) / 100
    );
    const accountType = (accountId: string) => detail?.accounts.find((a: any) => a.id === accountId)?.type ?? "";
</script>

<svelte:window onkeydown={(e) => e.key === "Escape" && docked.current && id && close()} />

{#if docked.current}
    <aside aria-label="Transaction details"
           class="sticky top-4 flex max-h-[calc(100dvh-2rem)] flex-col overflow-hidden rounded-3xl border border-slate-800 bg-slate-900">
        {#if id}
            {@render panel()}
        {:else}
            <div class="flex flex-col items-center gap-3 px-6 py-10 text-center">
                <ReceiptText class="h-8 w-8 text-slate-600" aria-hidden="true" />
                <p class="text-sm text-slate-400">Pick a transaction to see it here.</p>
            </div>
        {/if}
    </aside>
{:else}
    <!-- Clicking the backdrop lands on the dialog itself, not on its content. -->
    <dialog bind:this={dialog} onclose={closed} onclick={(e) => e.target === dialog && close()}
            aria-label="Transaction details"
            class="drawer m-0 mt-auto h-[88dvh] max-h-dvh w-full max-w-none rounded-t-3xl border-t border-slate-800 bg-slate-900 p-0 pb-[env(safe-area-inset-bottom)] text-slate-100 shadow-2xl backdrop:bg-slate-950/60 sm:mt-0 sm:ml-auto sm:h-dvh sm:max-w-md sm:rounded-none sm:border-t-0 sm:border-l">
        {@render panel()}
    </dialog>
{/if}

{#snippet panel()}
    <div class={`flex min-h-0 flex-col ${docked.current ? "" : "h-full"}`}>
        <div class="flex items-center justify-between gap-3 border-b border-slate-800 px-5 py-3">
            <h2 class="font-semibold text-white">{editing ? "Edit transaction" : "Transaction"}</h2>
            <button type="button" onclick={close} aria-label="Close"
                    class="rounded-lg p-2 text-slate-400 transition hover:bg-slate-800 hover:text-white focus-visible:outline-2 focus-visible:outline-accent-500">
                <X class="h-5 w-5" />
            </button>
        </div>

        <div class="flex-auto overflow-y-auto p-5">
            {#if error}
                <p role="alert" class="mb-4 rounded-xl border border-red-500/30 bg-red-500/10 px-4 py-3 text-sm text-red-300">{error}</p>
            {/if}

            {#if !detail}
                {#if !error}<p role="status" class="text-sm text-slate-400">Loading…</p>{/if}
            {:else if editing}
                <TransactionEditForm transaction={detail.transaction} accounts={detail.accounts}
                                     action={`/transactions/${id}?/update`}
                                     oncancel={() => { editing = false; error = ""; }}
                                     onresult={saved} />
            {:else}
                <p class="text-5xl font-extrabold tracking-tight text-white tabular-nums font-stretch-condensed">{currency.format(amount)}</p>
                <p class="mt-2 text-lg break-words text-slate-200">{detail.transaction.description || "No description"}</p>
                <p class="mt-1 text-sm text-slate-400">{formatDate(detail.transaction.createdAt)}, {time(detail.transaction.createdAt)}</p>

                <h3 class="mt-8 text-sm font-semibold text-white">Accounts affected</h3>
                <ul class="mt-2 divide-y divide-slate-800 border-y border-slate-800">
                    {#each detail.transaction.entries ?? [] as entry (entry.id)}
                        <li class="flex items-center gap-3 py-3">
                            <AccountBadge name={entry.accountName ?? ""} type={accountType(entry.accountId)} />
                            <span class="min-w-0 flex-1">
                                <a href={`/accounts/${entry.accountId}`}
                                   class="block truncate font-medium text-white hover:text-accent-400 focus-visible:outline-2 focus-visible:outline-accent-500">
                                    {entry.accountName ?? entry.accountId}
                                </a>
                                <span class="text-xs text-slate-400">{entry.type === "DEBIT" ? "Debit" : "Credit"}</span>
                            </span>
                            <span class="font-semibold text-white tabular-nums">{currency.format(Number(entry.amount))}</span>
                        </li>
                    {/each}
                </ul>
                <p class="mt-6 text-xs break-all text-slate-500">ID {detail.transaction.id}</p>
            {/if}
        </div>

        {#if detail && !editing}
            <div class="flex items-center justify-between gap-3 border-t border-slate-800 px-5 py-4">
                <form method="POST" action={`/transactions/${id}?/delete`}
                      use:enhance={({ cancel }) => {
                          if (!confirm(`Delete "${detail.transaction.description}"? This can't be undone.`)) return cancel();
                          busy = true;
                          return async ({ result }) => {
                              busy = false;
                              // The action redirects when it succeeds; stay here instead.
                              if (result.type !== "redirect") {
                                  error = result.type === "failure" ? String(result.data?.error ?? "Couldn't delete it.") : "Couldn't delete it.";
                                  return;
                              }
                              close();
                              await invalidateAll();
                          };
                      }}>
                    <button type="submit" disabled={busy}
                            class="rounded-xl px-4 py-2 text-sm font-medium text-red-300 transition hover:bg-red-500/10 focus-visible:outline-2 focus-visible:outline-red-500 disabled:opacity-50">
                        {busy ? "Deleting…" : "Delete"}
                    </button>
                </form>
                <button type="button" onclick={() => { editing = true; error = ""; }}
                        class="rounded-xl bg-accent-600 px-5 py-2 text-sm font-semibold text-slate-950 transition hover:bg-accent-500 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-accent-500">
                    Edit
                </button>
            </div>
        {/if}
    </div>
{/snippet}

<style>
    /* A bottom sheet on phones, a side panel from 640px (Tailwind's sm). */
    .drawer[open] { animation: slide-up 200ms ease-out; }
    @keyframes slide-up { from { transform: translateY(100%); } }
    @media (min-width: 640px) { .drawer[open] { animation-name: slide-in; } }
    @keyframes slide-in { from { transform: translateX(100%); } }
    @media (prefers-reduced-motion: reduce) { .drawer[open] { animation: none; } }
</style>
