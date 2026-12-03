<script lang="ts">
    interface Props {
        value: "DEBIT" | "CREDIT";
        onchange: (value: "DEBIT" | "CREDIT") => void;
    }

    let { value, onchange }: Props = $props();
</script>

<div role="group" aria-label="Type" class="grid grid-cols-2 gap-1 rounded-lg border border-slate-700 bg-slate-950 p-1">
    {#each ["DEBIT", "CREDIT"] as const as type}
        <button
                type="button"
                aria-pressed={value === type}
                onclick={() => onchange(type)}
                class={`rounded-md px-1 py-1.5 text-xs font-medium transition ${value !== type ? "text-slate-400 hover:text-white" : type === "DEBIT" ? "bg-emerald-500/20 text-emerald-400" : "bg-red-500/20 text-red-400"}`}
        >
            {type === "DEBIT" ? "Debit" : "Credit"}
        </button>
    {/each}
</div>
