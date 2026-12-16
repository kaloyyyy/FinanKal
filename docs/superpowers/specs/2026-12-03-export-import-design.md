# Export and import

Date: 2026-12-03, revised 2026-12-04 after review. Status: awaiting approval.

## Intent

Write all of a user's data to one JSON file that can be imported again, including into an app that already has
data, some of it the same records under different IDs. Import merges: it matches what is already there and adds
what is missing. The owner asked for both directions to be 100% accurate.

What can be promised:

- **Export and restore are exact.** Export then import into an empty database gives rows identical to the source,
  column for column (estimated card bills excepted: they are recalculated).
- **Merge saves nothing without review.** Import decides on its own only on a key. Every content match is the
  user's call, and account balances are shown before anything is saved. No rule can recognise every duplicate in
  separately entered data.
- Import never leaves half an import behind, and never changes a record the user entered or a bank printed.
  Only the calculated fields listed under "Calculated data" may change, each one shown in the preview.

## Stages

1. **Export and restore.** Export, and import by primary key only. Any unique-key clash under another ID refuses the
   whole import. This is a usable backup on its own.
2. **Merge with review.** Content matching, review, calculated data and the balance check.

Each stage gets its own implementation plan and is tested before the next starts.

## Non-goals

- Replacing or overwriting entered data.
- Cleaning up duplicates that are already in the database.
- CSV or other formats, scheduled backups, encrypting the file. The file holds financial data in plain text.

## Approaches

| | Matching | Trade-off |
|---|---|---|
| A. ID only, refuse clashes | Same primary key means same record | Never infers, but cannot import over separately entered data. Used for stage 1 only |
| B. Fully automatic by content | ID, unique keys, then date, amounts and accounts | No questions, but can silently drop real repeat purchases or add duplicates |
| **C. Automatic by key, review by content (chosen for merge)** | As B, but every content match is the user's call | A review step, long when much of the data was entered separately |

## Design

```
UI /data page ──> Spring export | import/preview | import ──> engine ExportData, ImportData(dry_run) ──> Postgres ──> clear Redis
```

### File

`{"format": "finankal-export", "version": 1, "exported_at": "...", "user_id": "...", "tables": {"<table>": [rows]}}`

Tables, in insert order: users, accounts, bank_statements, transactions, entries, credit_cards,
credit_card_statements, credit_card_entries, loans, loan_charges, paikot_links, category_rules,
scheduled_transactions, scheduled_transaction_occurrences. Only the user's own rows. Card bills with status
`ESTIMATED` and their entry links are left out.

### Export

One read-only REPEATABLE READ transaction, so the file is a single moment. Postgres builds each row with
`to_jsonb`. Go, Spring and the UI pass the JSON through as bytes and never parse amounts into floating point.

### Import, both stages

- Validation: reject a wrong format or version, an unknown table or column, a missing column, any row that points
  outside the file and the importing user's data, or any ID that belongs to another user (without showing that
  record).
- The file's user is mapped to the importing user.
- A record whose primary key is already there keeps the app's version; a difference is reported.
- One database transaction. Rows are inserted with `jsonb_populate_record`, read back and compared with the file
  (after ID rewriting). Any difference or error rolls back everything. Other writes by the user are blocked while it
  runs. After commit the user's cache entries are cleared.
- A real card bill in the file replaces an estimate in the app for the same card and cycle (the same 10-day window
  the statement import uses). An estimate is never a match.
- Loan interest rows are recalculated by the engine under new IDs. For a loan that already exists, the file's
  `loan_charges` rows and their transactions and entries are skipped. For a missing loan they are added.

### Matching (stage 2)

Tables are matched in insert order. When a file row matches an existing row, later references to the file's ID are
rewritten to the existing ID. One existing row can be matched by only one file row. Only a primary key or a key the
database keeps unique is certain.

| Records | Certain match (automatic) | Possible duplicate (user decides) |
|---|---|---|
| Any | Same primary key | |
| Accounts | Same account number | Same name and type |
| Bank statements | Same account and file hash | Same account and period, different file |
| Transactions | | See below |
| Cards, loans, paikot links | Same account | |
| Card bills (not estimates) | Same card and statement date | |
| Category rules | Same account and pattern | |
| Schedules | | Same name and type |
| Schedule occurrences, card bill entries | Same parents (and date) | |

**Transactions** are matched by movement: for each entry on a bank, wallet, card or loan account, the same account,
Manila calendar date, amount and direction. Description and category don't have to match; differences are shown
beside each other. A transaction with no such entry matches on date and its full set of entries. Identical repeats
are paired one to one.

**Transfers** can be one joined transaction on one side and two rows on the other, so each account's movement is
matched separately:

- Both movements are already there, in either shape: "same record" or "add as new".
- Only one movement is there: "add the missing side only" (booked against Incoming or Outgoing Transfers, as the
  statement import does), "add the whole file record", or "skip". The preview shows each choice's effect on balances.

### Calculated data (stage 2)

These follow from other rows, so merging may update them. Each change is listed in the preview.

| Data | Rule |
|---|---|
| Opening balances | Never add a second one to an account. Recalculate after the merge by the statement import's own rule; if an account has no statements to calculate from, show both figures and the user picks |
| Installment status | A pending installment that the file shows paid, by a transaction now in the app, takes the file's status and link |
| Card bill totals | When a matched bill's totals differ, show both and the user picks. No choice is preselected |
| Estimates, loan interest | Left to the engine, which already recalculates them |

Loan settings the user entered (rate, principal, paid-through date) keep the app's values; differences are reported.

### Review (stage 2)

1. **Preview** (writes nothing): counts per table of new, already there, and different; the possible duplicates; the
   calculated changes; and each account's balance **now, after import, and in the file**.
2. **Review:** each possible duplicate shows the file's record beside the app's. Exact look-alikes are listed apart
   from those that differ, each group with a "same for all" control. Nothing is preselected, and Apply stays off
   until every case has a choice. Where adding as new is impossible (a unique key forbids it), the choices are "same
   record" or cancel. Accounts and bank statements are reviewed first and the preview reruns. The balances update
   with the choices.
3. **Apply:** the file and the choices are sent again. Each choice names both the file record and the app record.
   The engine rematches and stops, changing nothing, if either record changed or a case has no choice.

### Details the build must cover

- Until login exists, anyone who can reach Spring's port could export everything: keep it local.
- Read the statement import's opening balance rule and the schedule and ledger services before planning stage 2.
- Add `paikot_links` to `db/schema.sql`; it exists only in a migration, so a fresh database lacks it.
- Raise the gRPC message limit and Spring's upload limit to 50 MB, and fail with a clear message above it.
- The login design (`2026-12-03-user-login-design.md`) plans `ExportUserData`; this export is that call.

### Tests

- Stage 1: round trip into an empty schema gives identical `tables`; importing again adds nothing; a clash, another
  user's ID or a failure during apply changes nothing.
- Stage 2: the same data under different IDs adds nothing; identical repeats are counted; a different category or
  description is shown as a possible duplicate; joined against split transfers don't double a balance; a real bill
  replaces an estimate; an account never ends with two opening balances; a record changed after the preview stops
  apply.

## Known limits

- Records deleted after the export come back on import.
- A purchase recorded separately with a different date, amount or account is treated as new. The balance
  comparison is the way to catch it.
- Importing over a large set of separately entered data means many cases to review.

## Left to the builder

Page layout, file name, message wording.
