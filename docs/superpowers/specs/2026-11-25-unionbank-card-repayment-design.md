# Link a UnionBank card payment, and its installments, on import

**Size:** small change. **Status:** approved.

## Intent

The card is always paid from UnionBank Payroll, and the statement total already includes the month's
installments. Importing either statement should link the payment and mark those installments paid.

**Non-goals:** partial payments marking installments; hand-entered payments; payroll rows that say only
"BILLS PAYMENT" with no biller.
**Anti-goals:** counting a payment twice; marking an installment paid while its bill is still owed.

## Approaches

| | Trade-off |
|---|---|
| **Store the link on import (picked)** | Installments show the transaction that paid them; needs undo |
| Work out "paid" on each read | No undo to write, but no transaction link |

## Design

- **Routing (Spring):** a UnionBank debit "BILLS PAYMENT To biller: UNIONBANK MASTERCARD" gets the category of
  the user's only credit card with "UnionBank" in its name (none or several: unchanged).
- **No double count (engine):** a row categorised as one of the user's cards first looks for its other end on
  that card (imported earlier, still on Incoming Transfers) and joins it. The reverse order is already
  skipped as a duplicate.
- **Installments (engine):** after an import that touches a card, each bill fully covered by payments marks the
  card's pending installments dated within its cycle `COMPLETED`, linked to the payment that covered it.
- **Undo:** already there (replace, delete and clear set linked installments back to `PENDING`).

## Data (this database)

- Move the 24 Nov ₱39,196.97 row to the card; mark EasyBill #6 and EasyConvert #7 paid against it.
- Delete the extra 5 Apr ₱6,613.84 "Payment via UB Online UB2453082" entry; clear the Redis cache.
