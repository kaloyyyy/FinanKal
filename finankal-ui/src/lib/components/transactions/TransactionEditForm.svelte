<script lang="ts">
    import { enhance } from "$app/forms";
    import type { ActionResult } from "@sveltejs/kit";
    import TypeToggle from "./TypeToggle.svelte";

    // Editing: description, day, each entry's type, account and amount, and adding a fee (entries can't be removed).
    interface Props {
        transaction: any;
        accounts: { id: string; name: string; type: string }[];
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
    function setType(entry: Draft["entries"][number], type: "DEBIT" | "CREDIT") {
        entry.type = type;
        // With two entries the other must take the opposite side, so one click swaps the direction.
        if (twoSided) for (const e of draft.entries) if (e !== entry) e.type = type === "DEBIT" ? "CREDIT" : "DEBIT";
        // The fee's target entries may have changed sides.
        payerId = credits[0]?.id ?? "";
        receiverId = debits[0]?.id ?? "";
    }
    const balanced = $derived(
        Math.abs(draft.entries.reduce((sum, e) => sum + (e.type === "DEBIT" ? 1 : -1) * (Number(e.amount) || 0), 0)) < 0.005
    );

    // A transfer fee is a new debit on an expense account. Whether the recorded amount already includes it
    // can't be told from the entries, so it's chosen each time: "out" shrinks what arrived, "top" grows what was paid.
    const FEE_ACCOUNT = "Transfer Fees"; // sent as "": the engine finds or creates it
    const credits = $derived(draft.entries.filter((e) => e.type === "CREDIT"));
    const debits = $derived(draft.entries.filter((e) => e.type === "DEBIT"));
    let adding = $state(false);
    let fee = $state<number | null>(15);
    let mode = $state<"" | "out" | "top">("");
    let feeAccountId = $state("");
    // svelte-ignore state_referenced_locally
    let payerId = $state(draft.entries.find((e) => e.type === "CREDIT")?.id ?? "");
    // svelte-ignore state_referenced_locally
    let receiverId = $state(draft.entries.find((e) => e.type === "DEBIT")?.id ?? "");
    const targetId = $derived(mode === "out" ? receiverId : payerId);
    const adjusted = $derived(
        Math.round((Number(draft.entries.find((e) => e.id === targetId)?.amount ?? 0) + (mode === "out" ? -1 : 1) * Number(fee ?? 0)) * 10000) / 10000
    );
    const feeReady = $derived(!!mode && Number(fee) > 0 && adjusted > 0);
    const payload = $derived(
        adding && feeReady
            ? {
                  ...draft,
                  entries: [
                      ...draft.entries.map((e) => (e.id === targetId ? { ...e, amount: adjusted } : e)),
                      { id: "", accountId: feeAccountId, amount: fee, type: "DEBIT" }
                  ]
              }
            : draft
    );
    const accountName = (id: string) => accounts.find((a) => a.id === id)?.name ?? "";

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

    <input type="hidden" name="transaction" value={JSON.stringify(payload)} />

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
            <div class="grid items-end gap-3 @xl:grid-cols-[9rem_1fr_10rem]">
                <TypeToggle value={entry.type} onchange={(type) => setType(entry, type)} />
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

    {#if !adding}
        <button type="button" onclick={() => (adding = true)}
                class="rounded-xl border border-slate-700 px-4 py-2 text-sm font-medium text-slate-300 transition hover:bg-slate-800">
            Add transfer fee
        </button>
    {:else}
        <fieldset class="space-y-3 rounded-xl border border-slate-800 p-3">
            <legend class="px-1 text-sm font-semibold text-white">Transfer fee</legend>
            <div class="grid gap-3 @xl:grid-cols-[1fr_10rem]">
                <label class="space-y-1.5">
                    <span class="text-sm text-slate-400">Debit account</span>
                    <select bind:value={feeAccountId} class={field}>
                        <option value="">{FEE_ACCOUNT}</option>
                        {#each sorted.filter((a) => a.type === "EXPENSE" && a.name !== FEE_ACCOUNT) as account (account.id)}
                            <option value={account.id}>{account.name}</option>
                        {/each}
                    </select>
                </label>
                <label class="space-y-1.5">
                    <span class="text-sm text-slate-400">Fee</span>
                    <input type="number" min="0.01" step="0.01" required bind:value={fee} class={`${field} text-right tabular-nums`} />
                </label>
            </div>
            {#each [["out", "Take it out of the amount", "What was paid stays; less arrives."], ["top", "Add it on top", "What arrived stays; more was paid."]] as [value, label, hint] (value)}
                <label class="flex items-start gap-2 text-sm text-slate-200">
                    <input type="radio" name="feeMode" {value} bind:group={mode} required class="mt-1" />
                    <span>{label}<span class="block text-xs text-slate-400">{hint}</span></span>
                </label>
            {/each}
            {#if mode === "out" && debits.length > 1}
                <label class="block space-y-1.5">
                    <span class="text-sm text-slate-400">Taken out of</span>
                    <select bind:value={receiverId} class={field}>
                        {#each debits as entry (entry.id)}
                            <option value={entry.id}>{accountName(entry.accountId)}</option>
                        {/each}
                    </select>
                </label>
            {:else if mode === "top" && credits.length > 1}
                <label class="block space-y-1.5">
                    <span class="text-sm text-slate-400">Paid from</span>
                    <select bind:value={payerId} class={field}>
                        {#each credits as entry (entry.id)}
                            <option value={entry.id}>{accountName(entry.accountId)}</option>
                        {/each}
                    </select>
                </label>
            {/if}
            {#if feeReady}
                <p class="text-xs text-slate-300" aria-live="polite">
                    {accountName(draft.entries.find((e) => e.id === targetId)?.accountId ?? "")} will be {mode === "out" ? "debited" : "credited"} {adjusted.toFixed(2)}.
                </p>
            {:else if mode && Number(fee) > 0}
                <p class="text-sm text-red-300">The fee must be smaller than the amount.</p>
            {/if}
            <button type="button" onclick={() => { adding = false; mode = ""; }} class="text-sm text-red-300 hover:underline">
                Remove fee
            </button>
        </fieldset>
    {/if}

    {#if !balanced}
        <p class="text-sm text-red-300">Debits and credits must add up to the same amount.</p>
    {/if}

    <div class="flex justify-end gap-3">
        <button type="button" onclick={oncancel}
                class="rounded-xl border border-slate-700 px-4 py-2 text-sm font-medium text-slate-300 transition hover:bg-slate-800">
            Cancel
        </button>
        <button type="submit" disabled={saving || !balanced || (adding && !feeReady)}
                class="rounded-xl bg-blue-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-blue-500 disabled:opacity-50">
            {saving ? "Saving…" : "Save"}
        </button>
    </div>
</form>
