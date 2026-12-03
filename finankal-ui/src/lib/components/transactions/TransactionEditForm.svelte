<script lang="ts">
    import { enhance } from "$app/forms";
    import type { ActionResult } from "@sveltejs/kit";

    // Editing: description, day, and each entry's account and amount (entries can't be added or removed).
    interface Props {
        transaction: any;
        accounts: { id: string; name: string }[];
        action: string;
        oncancel: () => void;
        onresult: (result: ActionResult, update: () => Promise<void>) => Promise<void>;
    }

    let { transaction, accounts, action, oncancel, onresult }: Props = $props();

    type Draft = { description: string; date: string; entries: { id: string; accountId: string; amount: number; type: "DEBIT" | "CREDIT" }[] };
    // A snapshot of the transaction as it was when editing started.
    // svelte-ignore state_referenced_locally
    let draft = $state<Draft>({
        description: transaction.description ?? "",
        // The day as it reads in the Philippines (en-CA formats as yyyy-MM-dd).
        date: new Date(transaction.createdAt).toLocaleDateString("en-CA", { timeZone: "Asia/Manila" }),
        entries: (transaction.entries ?? []).map((e: any) => ({
            id: e.id, accountId: e.accountId, amount: Number(e.amount), type: e.type
        }))
    });
    let saving = $state(false);

    // A two-entry transaction (most of them) has one amount: changing it changes both sides.
    const twoSided = $derived(draft.entries.length === 2);
    function setAmount(value: number) {
        for (const e of draft.entries) e.amount = value;
    }
    const balanced = $derived(
        Math.abs(draft.entries.reduce((sum, e) => sum + (e.type === "DEBIT" ? 1 : -1) * (Number(e.amount) || 0), 0)) < 0.005
    );

    const sorted = $derived([...accounts].sort((a, b) => a.name.localeCompare(b.name)));
    const field = "w-full rounded-xl border border-slate-700 bg-slate-950 px-3 py-2 text-white focus:border-blue-500 focus:outline-none";
</script>

<form method="POST" {action} class="@container space-y-5"
      use:enhance={() => {
          saving = true;
          return async ({ result, update }) => {
              saving = false;
              await onresult(result, update);
          };
      }}>

    <input type="hidden" name="transaction" value={JSON.stringify(draft)} />

    <div class="grid gap-4 @xl:grid-cols-[1fr_12rem]">
        <label class="space-y-1.5">
            <span class="text-sm text-slate-400">Description</span>
            <input bind:value={draft.description} required class={field} />
        </label>
        <label class="space-y-1.5">
            <span class="text-sm text-slate-400">Date</span>
            <input type="date" bind:value={draft.date} required class={field} />
        </label>
    </div>

    {#if twoSided}
        <label class="block max-w-xs space-y-1.5">
            <span class="text-sm text-slate-400">Amount</span>
            <input type="number" min="0.01" step="0.01" required
                   value={draft.entries[0].amount}
                   oninput={(e) => setAmount(Number(e.currentTarget.value))}
                   class={`${field} text-right tabular-nums`} />
        </label>
    {/if}

    <div class="space-y-3">
        {#each draft.entries as entry, i (entry.id)}
            <div class="grid items-end gap-3 @xl:grid-cols-[1fr_10rem]">
                <label class="space-y-1.5">
                    <span class="text-sm text-slate-400">{entry.type === "DEBIT" ? "Debit account" : "Credit account"}</span>
                    <select bind:value={entry.accountId} class={field}>
                        {#each sorted as account (account.id)}
                            <option value={account.id}>{account.name}</option>
                        {/each}
                    </select>
                </label>
                {#if !twoSided}
                    <label class="space-y-1.5">
                        <span class="sr-only">Amount for entry {i + 1}</span>
                        <input type="number" min="0.01" step="0.01" required bind:value={entry.amount}
                               class={`${field} text-right tabular-nums`} />
                    </label>
                {/if}
            </div>
        {/each}
    </div>

    {#if !balanced}
        <p class="text-sm text-red-300">Debits and credits must add up to the same amount.</p>
    {/if}

    <div class="flex justify-end gap-3">
        <button type="button" onclick={oncancel}
                class="rounded-xl border border-slate-700 px-4 py-2 text-sm font-medium text-slate-300 transition hover:bg-slate-800">
            Cancel
        </button>
        <button type="submit" disabled={saving || !balanced}
                class="rounded-xl bg-blue-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-blue-500 disabled:opacity-50">
            {saving ? "Saving…" : "Save"}
        </button>
    </div>
</form>
