<script lang="ts">
    interface Props {
        canSubmit: boolean;
        loading?: boolean;
        onCancel?: () => void;
    }

    let {
        canSubmit,
        loading = false,
        onCancel
    }: Props = $props();
</script>

<div class="flex flex-col-reverse gap-3 sm:flex-row sm:justify-end lg:flex-col-reverse">

    <button
            type="button"
            onclick={() => onCancel?.()}
            class="rounded-xl border border-slate-700 bg-slate-900 px-6 py-3 font-medium text-slate-300 transition hover:border-slate-600 hover:bg-slate-800 hover:text-white"
    >
        Cancel
    </button>

    <button
            type="submit"
            disabled={!canSubmit || loading}
            class="rounded-xl bg-accent-600 px-6 py-3 font-semibold text-slate-950 transition hover:bg-accent-500 disabled:cursor-not-allowed disabled:bg-slate-700 disabled:text-slate-400"
    >
        {#if loading}
            Creating…
        {:else}
            Create transaction
        {/if}
    </button>

</div>

