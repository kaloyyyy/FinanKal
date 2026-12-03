<script lang="ts">
    import { page } from "$app/state";
    import { LayoutDashboard, Wallet, ArrowLeftRight, CreditCard, Plus, FileUp, Waypoints } from "lucide-svelte";

    const navItems = [
        {
            label: "Dashboard",
            short: "Home",
            href: "/",
            icon: LayoutDashboard
        },
        {
            label: "Accounts",
            short: "Accounts",
            href: "/accounts",
            icon: Wallet
        },
        {
            label: "Transactions",
            short: "Activity",
            href: "/transactions",
            icon: ArrowLeftRight
        },
        {
            label: "Money flow",
            short: "Flow",
            href: "/flows",
            icon: Waypoints
        },
        {
            label: "Credit Cards",
            short: "Cards",
            href: "/credit-cards",
            icon: CreditCard
        }
    ];


    function isActive(href: string) {
        const pathname = page.url.pathname;

        if (href === "/") {
            return pathname === "/";
        }

        return pathname === href || pathname.startsWith(`${href}/`);
    }
</script>

<nav class="border-b border-slate-800 bg-slate-950">
    <div class="mx-auto flex h-14 max-w-7xl md:h-16 items-center justify-between px-4 sm:px-6 lg:px-8">

        <!-- Brand -->
        <a
                href="/"
                class="flex items-center gap-3"
        >
            <div
                    class="flex h-9 w-9 items-center justify-center rounded-xl bg-blue-600 font-bold text-white shadow-lg shadow-blue-600/20"
            >
                F
            </div>

            <div>
                <span class="text-lg font-bold tracking-tight text-white">
                    FinanKal
                </span>
            </div>
        </a>

        <!-- Desktop Navigation -->
        <div class="hidden items-center gap-1 md:flex">
            {#each navItems as item}
                <a
                        href={item.href}
                        class={`flex items-center gap-2 rounded-lg px-4 py-2 text-sm font-medium transition ${
                        isActive(item.href)
                            ? "bg-slate-800 text-white"
                            : "text-slate-400 hover:bg-slate-900 hover:text-white"
                    }`}
                >
                    <item.icon class="h-4 w-4" />

                    {item.label}
                </a>
            {/each}
        </div>

        <!-- Right Side -->
        <div class="hidden items-center gap-3 md:flex">

            <!-- Label collapses to the icon at md so the nav row still fits -->
            <a
                    href="/transactions/import"
                    aria-label="Import statement"
                    class={`inline-flex items-center gap-2 rounded-xl border px-3 py-2 text-sm font-semibold transition lg:px-4 ${
                    isActive("/transactions/import")
                        ? "border-slate-600 bg-slate-800 text-white"
                        : "border-slate-700 bg-slate-900 text-slate-300 hover:border-slate-600 hover:bg-slate-800 hover:text-white"
                }`}
            >
                <FileUp class="h-4 w-4" />
                <span class="hidden lg:inline">Import statement</span>
            </a>

            <a
                    href="/transactions/new"
                    class="inline-flex items-center gap-2 rounded-xl bg-blue-600 px-4 py-2 text-sm font-semibold text-white transition hover:bg-blue-500"
            >
                <Plus class="h-4 w-4" />
                New Transaction
            </a>

            <button
                    type="button"
                    class="flex h-9 w-9 items-center justify-center rounded-full border border-slate-700 bg-slate-900 text-sm font-semibold text-slate-300 transition hover:border-slate-600 hover:bg-slate-800 hover:text-white"
                    aria-label="User menu"
            >
                U
            </button>

        </div>

        <!-- Mobile actions -->
        <div class="flex items-center gap-2 md:hidden">
            <a
                    href="/transactions/import"
                    aria-label="Import statement"
                    class={`flex h-11 w-11 items-center justify-center rounded-xl border transition ${
                    isActive("/transactions/import")
                        ? "border-slate-600 bg-slate-800 text-white"
                        : "border-slate-700 bg-slate-900 text-slate-300"
                }`}
            >
                <FileUp class="h-5 w-5" />
            </a>

            <a
                    href="/transactions/new"
                    aria-label="New transaction"
                    class="inline-flex h-11 items-center gap-2 rounded-xl bg-blue-600 px-4 text-sm font-semibold text-white transition active:bg-blue-500"
            >
                <Plus class="h-4 w-4" />
                New
            </a>
        </div>

    </div>
</nav>

<!-- Mobile tab bar -->
<nav
        aria-label="Primary"
        class="fixed inset-x-0 bottom-0 z-40 border-t border-slate-800 bg-slate-950/95 pr-[env(safe-area-inset-right)] pb-[env(safe-area-inset-bottom)] pl-[env(safe-area-inset-left)] backdrop-blur md:hidden"
>
    <ul class="grid h-16 grid-cols-5">
        {#each navItems as item}
            <li>
                <a
                        href={item.href}
                        aria-current={isActive(item.href) ? "page" : undefined}
                        class={`relative flex h-full flex-col items-center justify-center gap-1 text-[11px] font-medium transition focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-blue-500 ${
                        isActive(item.href) ? "text-white" : "text-slate-400 active:text-white"
                    }`}
                >
                    {#if isActive(item.href)}
                        <span class="absolute -top-px h-0.5 w-8 rounded-b-full bg-blue-500"></span>
                    {/if}
                    <item.icon class={`h-5 w-5 ${isActive(item.href) ? "text-blue-400" : ""}`} />
                    {item.short}
                </a>
            </li>
        {/each}
    </ul>
</nav>
