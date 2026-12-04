<script lang="ts">
    import { enhance } from "$app/forms";
    let { data, form } = $props();
</script>

<h1 class="text-xl font-semibold">Settings</h1>

<section class="mt-6">
    <p class="text-sm">{data.profile.name}</p>
    <p class="text-sm text-slate-400">{data.profile.email}</p>
</section>

<section class="mt-8">
    <h2 class="font-medium">Statement name</h2>
    <form method="POST" action="?/statementName" use:enhance class="mt-2 flex gap-2">
        <input name="statementName" maxlength="255" value={form?.statementName ?? data.profile.statementName}
               class="w-full max-w-sm rounded border border-slate-600 bg-transparent px-2 py-1" />
        <button class="rounded border border-slate-500 px-3 py-1">Save</button>
    </form>
    {#if form?.statementError}<p class="mt-1 text-sm text-red-400">{form.statementError}</p>{/if}
    {#if form?.statementSaved}<p class="mt-1 text-sm text-emerald-400">Saved.</p>{/if}
</section>

<section class="mt-8">
    <h2 class="font-medium">Your data</h2>
    <a href="/settings/export" data-sveltekit-reload class="mt-2 inline-block underline">Download my data</a>
</section>

<section class="mt-8">
    <h2 class="font-medium text-red-400">Delete account</h2>
    <p class="mt-1 text-sm">This permanently deletes your account and all your data.</p>
    <form method="POST" action="?/delete" class="mt-2 flex gap-2">
        <input name="confirm" autocomplete="off" placeholder="Type DELETE"
               class="rounded border border-slate-600 bg-transparent px-2 py-1" />
        <button class="rounded border border-red-500 px-3 py-1 text-red-400">Delete account</button>
    </form>
    {#if form?.deleteError}<p class="mt-1 text-sm text-red-400">{form.deleteError}</p>{/if}
</section>
