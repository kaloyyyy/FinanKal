<script lang="ts">
    import type { Wallet } from "lucide-svelte";

    type Props = {
        title: string;
        value: string;
        description?: string;
        icon?: typeof Wallet;
        variant?: "default" | "positive" | "negative";
        // Phones: the featured card spans the row; the others sit two-up, so they shrink.
        featured?: boolean;
    };

    let {
        title,
        value,
        description,
        icon: Icon,
        variant = "default",
        featured = false
    }: Props = $props();

    const valueColor = $derived({
        default: "text-white",
        positive: "text-emerald-400",
        negative: "text-red-400"
    }[variant]);
</script>

<div
        class="h-full rounded-2xl border border-slate-800 bg-slate-900/80 p-4 shadow-xl backdrop-blur transition duration-200 hover:border-slate-700 hover:bg-slate-900 sm:p-6"
>
    <div class="flex items-start justify-between gap-4">
        <div class="min-w-0">
            <p class="text-sm font-medium text-slate-400">
                {title}
            </p>

            <h2 class={`font-bold tracking-tight tabular-nums sm:mt-3 sm:text-3xl ${featured ? "mt-2 text-4xl" : "mt-1 text-lg"} ${valueColor}`}>
                {value}
            </h2>

            {#if description}
                <p class={`mt-3 text-xs text-slate-500 ${featured ? "" : "hidden sm:block"}`}>
                    {description}
                </p>
            {/if}
        </div>

        {#if Icon}
            <div class={`h-12 w-12 shrink-0 items-center justify-center rounded-xl bg-slate-800 shadow-inner ${featured ? "flex" : "hidden sm:flex"} ${valueColor}`}>
                <Icon class="h-6 w-6" />
            </div>
        {/if}
    </div>
</div>
