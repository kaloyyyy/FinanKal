<script lang="ts">
    import SummaryCards from "$lib/components/dashboard/SummaryCards.svelte";
    import RecentTransactions from "$lib/components/dashboard/RecentTransactions.svelte";
    import AccountsPanel from "$lib/components/dashboard/AccountsPanel.svelte";
    import NetWorthChart from "$lib/components/dashboard/NetWorthChart.svelte";
    import ForecastCharts from "$lib/components/dashboard/ForecastCharts.svelte";
    import PayablesCard from "$lib/components/dashboard/PayablesCard.svelte";

    let { data, form } = $props();
</script>

<svelte:head>
    <title>Dashboard | FinanKal</title>
</svelte:head>

<!-- Desktop: the sum beside its trend, then what's due, then activity. Phones put what's due right after the sum. -->
<div class="grid grid-cols-1 gap-6 lg:grid-cols-12 lg:gap-8">

    <div class="lg:col-span-5">
        <SummaryCards
                totalCredit={data.summary.totalCredit}
                totalDebit={data.summary.totalDebit}
                netWorth={data.summary.netWorth}
        />
    </div>

    <div class="max-lg:order-3 lg:col-span-7">
        <NetWorthChart daily={data.netWorthDaily} weekly={data.netWorthWeekly} monthly={data.netWorthHistory.slice(-6)} />
    </div>

    {#if data.netPosition}
        <div class="max-lg:order-2 lg:col-span-12">
            <PayablesCard {...data.netPosition} accounts={data.accounts} userId={data.userId} paikotError={form?.paikotError} />
        </div>
    {/if}

    <div class="max-lg:order-4 lg:col-span-8">
        <RecentTransactions transactions={data.recentTransactions} />
    </div>

    <div class="max-lg:order-5 lg:col-span-4">
        <AccountsPanel accounts={data.accounts} />
    </div>

    <div class="max-lg:order-6 lg:col-span-12">
        <ForecastCharts history={data.netWorthHistory} spending={data.spendingHistory} gains={data.gainsHistory} weeklyGains={data.weeklyGains} />
    </div>

</div>
