# Import statements from MariBank screenshots

**Size:** small change. **Status:** awaiting approval.

## Intent

Import MariBank's in-app **Transaction History** from phone screenshots, through the existing statement import
page and engine.

**Goals:** pick several screenshots, get one imported statement; never guess a row.
**Non-goals:** other apps' layouts, the ShopeePay tab, the MariCard app screen, editing rows before import.
**Anti-goals:** double-counting overlapping rows; silently dropping a row; sending images off the machine.

## Approaches

| | Trade-off |
|---|---|
| **Tesseract on the server (picked)** | Free and private, fits the text → parser pipeline; needs a system install and per-layout rules |
| Claude vision API | Copes with new layouts; per-image cost, API key, financial data leaves the machine |
| `tesseract.js` in the browser | No system install; new dependency, parsing split between UI and Java |

## Design

- **Upload:** the import page also accepts `.png`, `.jpg`, `.jpeg`.
- **OCR:** `StatementImageText` runs the `tesseract` command (`--psm 6`, English) per image, via `ProcessBuilder`
  with a timeout. No Java dependency. A missing binary fails with an install hint.
- **Parser:** `MariScreenshotParser` takes one text per image and returns the existing
  `BankStatementParser.Result`. A row is a name, a type, a `dd MMM yyyy, HH:mm` line and a signed `PHP` amount.
  The description is `name (type)`, as for MariBank PDFs, so categories and learned labels still apply.
  Phone chrome, tabs, filters and monthly total headers are ignored.
- **Merge:** all images of one upload make one statement. Rows are matched across images by date, time and
  signed amount; each occurs as many times as in the image showing it most (two real ₱1.00 transfers at
  05:55 both stay).
- **Statement:** bank `MARIBANK`, no account number (the user's only `MariBank…` account is used, else the
  chosen one), period = first to last row date, no opening or closing balance, hash = SHA-256 of the sorted
  image hashes.

## Reported, not imported

Shown in the result's skipped list:

- rows marked **Refunded**
- rows with a missing sign, amount or name (cut off at a screen edge), unless another image has them whole
- an image with no rows or that isn't MariBank Transaction History
- *(builder's call)* days inside the period with no Savings Interest row: "screenshots may be missing 21 Nov".
  Interest posts daily, and with no balances this is the only gap check.

## Existing behaviour relied on

- The engine skips a row already on the account (same date, amount, direction), so a later PDF for the same
  month, or a re-capture to fill a gap, doesn't double-count.
- A second import with the identical period is refused unless **replace** is ticked.
- The month checklist counts the period from first to last row, so gaps inside it are not shown there.

## Added the same day: Maya Wallet's Transactions screen

`MayaScreenshotParser`, with the same merge and statement rules, into the `Maya Wallet…` account. Screenshots are
sorted by app, one statement each. Maya images are read from a fixed-width, darkened grayscale copy (`highContrast`),
because Tesseract otherwise misses the gray labels and the white-on-black dates. A row needs its wording and its
sign to agree on the direction. There is no gap check: the screen has nothing that appears daily.

## December 2026: MariBank's new layout

The account's name is now an orange dropdown that Tesseract misses, so "Show interests" identifies the screen too.
A "Credit Card Repayment" tagged INTERNAL has no sign: it's money out of savings and into the card.

The list also shows the MariBank credit card's purchases. They become a second statement, on the user's MariBank
credit card account. The app dates them the day they were made and the e-statement the day they posted, so the
engine pairs the two by amount, up to 5 days apart, and moves the row to its posted date; it never counts twice.
A purchase in a foreign currency is reported: its amount sits between two lines and Tesseract garbles it.
Purchases made just before an e-statement closes but posted after it make that statement's balance check warn
until the next one is imported.

## Setup

`sudo apt install tesseract-ocr` in WSL; the same package in `api-spring/Dockerfile`.

## Check

One unit test on hand-written OCR text (invented names): overlap merge, identical rows, Refunded, cut-off row.
OCR accuracy is checked by hand against the real screenshots, which are not committed.
