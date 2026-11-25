# Match a MariLoan repayment to its installments on import

**Size:** small change. **Status:** approved.

## Intent

MariBank takes one debit ("Mari Loan (Loan Repayment)") that pays the next installment of several loans.
Importing it should reduce MariBank Loan and mark those installments paid, with no extra step.

**Goals:** one bank row stays one ledger transaction; every installment it covers shows paid.
**Non-goals:** ticking installments by hand, partial payments, registered loans (Maya settles from the ledger),
the card "Link payment" button (broken separately: it ignores the chosen payment).
**Anti-goals:** marking an installment paid on a guess; counting the money twice.

## Approaches

| | Trade-off |
|---|---|
| **Match on import (picked)** | Nothing to do after importing; only matches amounts that add up exactly |
| Tick and link on the loan page | Handles unusual payments; manual every month |

## Design

- **Routing (Spring):** `loanPaidBy` also returns `MariBank Loan` for a MariBank debit starting
  "Mari Loan … Repayment". "Credit Card Bill Repayment (Loan Repayment)" doesn't match.
- **Matching (engine):** when an imported money-out row goes into a loan that isn't in `loans`, look at its
  active plans' pending installments due no later than 45 days after the row's date *(builder's call)*:
  1. the earliest due dates, taken whole, whose total equals the row; else
  2. the one plan whose next installment equals the row, if only one does.
- Each match is set `COMPLETED` with that `transaction_id`; several installments share one transaction.
- No match: the row still reduces the loan, nothing is marked, and the import warns.
- Rows skipped as already recorded mark nothing.
- **Undo:** replacing a statement, and clearing all transactions, set linked installments back to `PENDING`
  (deleting one transaction already does).

## Data (this database)

- Apply the existing `db/migrations/006_scheduled_occurrence_status.sql`; it was never applied, so
  `COMPLETED` is rejected today.
- Move the 25 Nov ₱4,666.87 row from Outgoing Transfers to MariBank Loan, mark both 4 Dec installments paid
  against it, and clear the engine's Redis cache.

## Check

Unit test for the matching (two loans on one date, one loan alone, no match, outside the window) and for the
description pattern (card repayment excluded).
