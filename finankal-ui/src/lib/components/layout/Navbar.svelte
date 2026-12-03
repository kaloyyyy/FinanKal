<script lang="ts">
    import { page } from "$app/state";
    import { LayoutDashboard, Wallet, ArrowLeftRight, Waypoints, FileUp, Plus } from "lucide-svelte";

    // One set of names on every screen: the desktop rail and the phone tab bar say the same thing.
    const navItems = [
        { label: "Home", title: "Dashboard", href: "/", icon: LayoutDashboard },
        { label: "Accounts", title: "Accounts", href: "/accounts", icon: Wallet },
        { label: "Activity", title: "Transactions", href: "/transactions", icon: ArrowLeftRight },
        { label: "Flow", title: "Money flow", href: "/flows", icon: Waypoints },
        { label: "Import", title: "Import statements", href: "/transactions/import", icon: FileUp }
    ];

    // The longest match wins, so Import doesn't also light up Activity.
    const active = $derived.by(() => {
        const path = page.url.pathname;
        const hits = navItems.filter((i) => (i.href === "/" ? path === "/" : path === i.href || path.startsWith(`${i.href}/`)));
        return hits.sort((a, b) => b.href.length - a.href.length)[0]?.href;
    });
    const isNew = $derived(page.url.pathname === "/transactions/new");
</script>

<!-- Desktop: a slim rail, so wide pages keep their columns -->
<nav aria-label="Primary"
     class="fixed inset-y-0 left-0 z-40 hidden w-(--rail-w) flex-col items-center border-r border-slate-800 bg-slate-950 pt-5 pb-6 lg:flex">
    <a href="/" aria-label="FinanKal, dashboard"
       class="flex h-10 w-10 items-center justify-center rounded-xl bg-accent-600 text-lg font-black text-slate-950 font-stretch-expanded">
        F
    </a>

    <a href="/transactions/new" aria-current={isNew ? "page" : undefined}
       class={`mt-6 flex w-16 flex-col items-center gap-1 rounded-xl py-2.5 text-xs font-semibold transition-colors ${isNew ? "bg-accent-500 text-slate-950" : "bg-accent-600 text-slate-950 hover:bg-accent-500"}`}>
        <Plus class="h-5 w-5" strokeWidth={2.5} />
        New
    </a>

    <ul class="mt-6 flex flex-col gap-1">
        {#each navItems as item (item.href)}
            {@const on = active === item.href}
            <li>
                <a href={item.href} title={item.title} aria-current={on ? "page" : undefined}
                   class={`relative flex w-16 flex-col items-center gap-1 rounded-xl py-2.5 text-xs font-medium transition-colors ${on ? "bg-slate-900 text-white" : "text-slate-400 hover:bg-slate-900 hover:text-white"}`}>
                    {#if on}
                        <span class="absolute top-2.5 bottom-2.5 -left-3 w-0.5 rounded-r-full bg-accent-400" aria-hidden="true"></span>
                    {/if}
                    <item.icon class={`h-5 w-5 ${on ? "text-accent-400" : ""}`} />
                    {item.label}
                </a>
            </li>
        {/each}
    </ul>
</nav>

<!-- Phones and tablets: the name and New up top, the sections at the bottom within thumb reach -->
<header class="flex h-14 items-center justify-between border-b border-slate-800 bg-slate-950 px-4 sm:px-6 lg:hidden">
    <a href="/" class="flex items-center gap-2.5">
        <span class="flex h-8 w-8 items-center justify-center rounded-lg bg-accent-600 font-black text-slate-950 font-stretch-expanded" aria-hidden="true">F</span>
        <span class="text-lg font-bold tracking-tight text-white font-stretch-semi-expanded">FinanKal</span>
    </a>

    {#if !isNew}
        <a href="/transactions/new" aria-label="New transaction"
           class="inline-flex h-10 items-center gap-1.5 rounded-xl bg-accent-600 px-4 text-sm font-semibold text-slate-950 transition active:bg-accent-500">
            <Plus class="h-4 w-4" strokeWidth={2.5} />
            New
        </a>
    {/if}
</header>

<nav aria-label="Primary"
     class="fixed inset-x-0 bottom-0 z-40 border-t border-slate-800 bg-slate-950/95 pr-[env(safe-area-inset-right)] pb-[env(safe-area-inset-bottom)] pl-[env(safe-area-inset-left)] backdrop-blur lg:hidden">
    <ul class="mx-auto grid h-16 max-w-xl grid-cols-5">
        {#each navItems as item (item.href)}
            {@const on = active === item.href}
            <li>
                <a href={item.href} aria-current={on ? "page" : undefined}
                   class={`relative flex h-full flex-col items-center justify-center gap-1 text-[11px] font-medium transition focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-accent-500 ${on ? "text-white" : "text-slate-400 active:text-white"}`}>
                    {#if on}
                        <span class="absolute -top-px h-0.5 w-8 rounded-b-full bg-accent-400" aria-hidden="true"></span>
                    {/if}
                    <item.icon class={`h-5 w-5 ${on ? "text-accent-400" : ""}`} />
                    {item.label}
                </a>
            </li>
        {/each}
    </ul>
</nav>
