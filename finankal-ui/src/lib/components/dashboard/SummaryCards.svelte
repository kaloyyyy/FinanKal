<script lang="ts">
    import { currency } from "$lib/utils/currency";

    type Props = {
        totalCredit?: number | string;
        totalDebit?: number | string;
        netWorth?: number | string;
    };

    let { totalCredit = 0, totalDebit = 0, netWorth = 0 }: Props = $props();

    const amount = (value: number | string | null | undefined) => {
        const n = Number(value ?? 0);
        return Number.isNaN(n) ? 0 : n;
    };
    const net = $derived(amount(netWorth));
    const today = new Date().toLocaleDateString("en-PH", { weekday: "long", month: "long", day: "numeric", timeZone: "Asia/Manila" });
</script>

<!-- Net worth worked out like a sum on a columnar pad: the lines, a rule, the total, a double rule under it. -->
<!-- A container, so the total sizes to its column rather than the window. -->
<section aria-labelledby="net-worth" class="@container flex h-full flex-col justify-end py-1">
    <div class="flex flex-wrap items-baseline justify-between gap-x-4 gap-y-1">
        <h1 id="net-worth" class="text-xl font-semibold tracking-tight text-white font-stretch-semi-expanded sm:text-2xl">Net worth</h1>
        <p class="text-sm text-slate-400">{today}</p>
    </div>

    <dl class="mt-6 grid grid-cols-[1fr_auto_auto] items-baseline gap-x-3 gap-y-2 text-base tabular-nums sm:text-lg">
        <dt class="text-slate-300">What you have</dt>
        <dd class="w-4 text-center text-slate-500" aria-hidden="true"></dd>
        <dd class="text-right font-semibold text-emerald-400">{currency.format(amount(totalDebit))}</dd>

        <dt class="text-slate-300">What you owe</dt>
        <dd class="w-4 text-center text-slate-400"><span aria-hidden="true">−</span><span class="sr-only">minus</span></dd>
        <dd class="text-right font-semibold text-red-400">{currency.format(amount(totalCredit))}</dd>
    </dl>

    <div class="mt-3 border-t border-slate-600 pt-3 text-right">
        <p class={`inline-block border-b-[3px] border-double border-accent-500 pb-1 text-[length:clamp(2.25rem,15cqi,4.5rem)] leading-none font-extrabold tracking-tight tabular-nums font-stretch-condensed ${net < 0 ? "text-red-300" : "text-white"}`}>
            <span class="sr-only">Equals </span>{currency.format(net)}
        </p>
    </div>
</section>
