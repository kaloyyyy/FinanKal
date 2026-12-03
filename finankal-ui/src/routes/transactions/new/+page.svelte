<script lang="ts">
    import TransactionForm from "$lib/components/transactions/TransactionForm.svelte";
    import TransactionEntriesTable from "$lib/components/transactions/TransactionEntriesTable.svelte";
    import TransactionSummary from "$lib/components/transactions/TransactionSummary.svelte";
    import TransactionActions from "$lib/components/transactions/TransactionActions.svelte";
    import PageHeader from "$lib/components/layout/PageHeader.svelte";

    let {data, form} = $props();
    let description = $state("");
    let transactionDate = $state(
        new Date().toISOString().split("T")[0]
    );

    let loading = $state(false);

    let entries = $state<{ accountId: string; amount: number; type: "DEBIT" | "CREDIT" }[]>([
        {
            accountId: "",
            amount: 0,
            type: "DEBIT"
        },
        {
            accountId: "",
            amount: 0,
            type: "CREDIT"
        }
    ]);

    const totalDebit = $derived(
        entries
            .filter((e) => e.type === "DEBIT")
            .reduce((s, e) => s + Number(e.amount || 0), 0)
    );

    const totalCredit = $derived(
        entries
            .filter((e) => e.type === "CREDIT")
            .reduce((s, e) => s + Number(e.amount || 0), 0)
    );

    const canSubmit = $derived(
        description.trim().length > 0 &&
        entries.length >= 2 &&
        totalDebit === totalCredit &&
        totalDebit > 0 &&
        entries.every(
            (e) =>
                e.accountId !== "" &&
                e.amount > 0
        )
    );

    async function save() {
        loading = true;

        try {
            // await createTransaction(...)
        } finally {
            loading = false;
        }
    }
</script>

<svelte:head>
    <title>New transaction | FinanKal</title>
</svelte:head>

<div class="space-y-6 sm:space-y-8">

    <PageHeader title="New transaction" description="Record money moving between accounts. Debits and credits have to add up to the same amount." />

    <!-- Desktop: the entries on the left, the running totals and Create beside them. -->
    <form method="POST" action="?/create" class="grid items-start gap-6 lg:grid-cols-[minmax(0,1fr)_20rem]">

        <div class="min-w-0 space-y-6">
            <TransactionForm bind:description bind:transactionDate />
            <TransactionEntriesTable bind:entries accounts={data.accounts} />
        </div>

        <div class="space-y-4 lg:sticky lg:top-10">
            <TransactionSummary {entries} />

            <input type="hidden" name="transaction" value={JSON.stringify({ description, date: transactionDate, entries })} />

            <TransactionActions {canSubmit} loading={false} onCancel={() => history.back()} />
        </div>

    </form>
    {#if form?.success}
        <div class="fixed inset-0 z-50 flex items-center justify-center bg-black/70 px-4">
            <div class="w-full max-w-md rounded-2xl border border-slate-700 bg-slate-900 p-6 shadow-2xl">
                <div class="flex items-center gap-4">
                    <div class="flex h-12 w-12 shrink-0 items-center justify-center rounded-full bg-emerald-500/10 text-2xl">
                        ✓
                    </div>

                    <div>
                        <h2 class="text-xl font-semibold text-white">
                            Transaction recorded
                        </h2>

                        <p class="mt-1 text-sm text-slate-400">
                            Your balances include it now.
                        </p>
                    </div>

                </div>

                <div class="mt-6 flex items-center justify-between gap-3">

                    {#if form?.success}
                        <p class="min-w-0 text-xs break-all text-slate-500">
                            Transaction ID:
                            <span class="font-mono text-slate-400">
                                {form.transaction?.id}
                            </span>
                        </p>
                    {/if}

                    <a href="/transactions/new" class="rounded-xl bg-accent-600 px-5 py-2.5 font-semibold text-slate-950 transition hover:bg-accent-500">
                        Record another
                    </a>

                </div>
            </div>
        </div>
    {/if}
</div>