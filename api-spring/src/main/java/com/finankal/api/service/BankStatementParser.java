package com.finankal.api.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Turns the extracted text of a bank / e-wallet statement into dated entries.
 *
 * One parser covers every supported bank: a transaction row is any line that starts with a date
 * and ends with one or more amounts (amount, optionally followed by the running balance).
 * Direction comes from an explicit sign / DR / CR marker, else from whether the balance went down.
 * Rows that can't be classified are returned in {@code skipped} so nothing is silently guessed.
 *
 * Statements with separate Outgoing/Incoming (Debit/Credit) columns have no sign in the text; the
 * PDF extractor tags those amounts DR/CR from their column position before they reach this parser.
 */
public final class BankStatementParser {

    public enum Bank {
        MARIBANK("MariBank", "maribank|seabank"),
        // BDO's "Account Activities" export names the bank only in transactions; its header has "Exported date range".
        BDO("BDO", "bdo unibank|\\bbdo\\b|exported date range"),
        MAYA("Maya", "maya bank|maya savings|maya philippines|maya wallet"),
        GCASH("GCash", "gcash"),
        GOTYME("GoTyme", "gotyme"),
        BPI("BPI", "bank of the philippine islands|\\bbpi\\b"),
        // UnionBank's transaction history shows its name only in the logo image, so its table header
        // (printed above the rows, where a "BPI" transfer could otherwise come first) identifies it.
        // Its .xlsx export spells the same header "CHECK NO REFERENCE NO".
        UNIONBANK("UnionBank", "unionbank|union bank of the philippines|check no\\. ref\\. no\\.|check no reference no"),
        // UnionBank credit card statement of account: its first line, and the card's product name.
        // Card statement of account (first line, product name) or card transaction history (its table header).
        UNIONBANK_CARD("UnionBank Credit Card",
                "statement of account available points|rewards platinum mastercard|transaction date posting date transaction details"
                + "|card number \\d{16}", true), // the last: the .xlsx statement
        // MariBank credit card e-statement: its title, printed first on every page.
        MARIBANK_CARD("MariBank Credit Card", "maricard credit statement", true),
        // Maya Black credit card statement of account: the PDF's text layer has no labels, only the card's name
        // ("Maya Black CC") and its values, so the layout is read by position.
        MAYA_CARD("Maya Black Credit Card", "maya black (?:cc|credit card)", true);

        public final String label;
        /**
         * A credit card statement: balances are owed, a positive amount is a charge and a negative one a payment
         * (MariBank's card prints the signs the other way round).
         */
        public final boolean card;
        private final Pattern mark;

        Bank(String label, String mark) {
            this(label, mark, false);
        }

        Bank(String label, String mark, boolean card) {
            this.label = label;
            this.card = card;
            this.mark = Pattern.compile(mark, Pattern.CASE_INSENSITIVE);
        }
    }

    // UnionBank credit card summary: "Statement Date: October 23, 2026", "Previous Balance … PHP 14,485.15",
    // and "Due Date Minimum Amount Due Total Amount Due" over "November 09, 2026 PHP 643.11 PHP 21,247.65".
    private static final Pattern CARD_STATEMENT_DATE = Pattern.compile("(?i)statement date:\\s*([A-Za-z]+ \\d{1,2}, \\d{4})");
    private static final Pattern CARD_PREVIOUS = Pattern.compile("(?i)previous balance\\s+(?:\\S+\\s+)?PHP\\s*(-?[\\d,]+\\.\\d{2})");
    private static final Pattern CARD_DUE = Pattern.compile(
            "(?i)total amount due\\s+([A-Za-z]+ \\d{1,2}, \\d{4})\\s+PHP\\s*([\\d,]+\\.\\d{2})\\s+PHP\\s*(-?[\\d,]+\\.\\d{2})");
    /** In a card transaction history: "Virtual Card (…)" then "Card Number: 5292 47** **** 1135". */
    private static final Pattern CARD_VIRTUAL = Pattern.compile("(?i)virtual card[^\\n]*\\R\\s*card number:\\s*[\\d* ]*?(\\d{4})\\s*$", Pattern.MULTILINE);
    /** The card's last four digits, printed as "* * * *  * * * *  * * * *  1 1 3 5". */
    private static final Pattern CARD_LAST4 = Pattern.compile("\\*[\\s*]*\\*\\s+((?:\\d\\s?){4})(?!\\s?\\d)");

    /** What a credit card statement says is owed and when, or null when the text isn't a card statement. */
    public record CardSummary(LocalDate statementDate, BigDecimal previousBalance, BigDecimal totalDue,
                              BigDecimal minimumDue, LocalDate dueDate, BigDecimal creditLimit) {
        /** For statements that don't print the credit limit. */
        CardSummary(LocalDate statementDate, BigDecimal previousBalance, BigDecimal totalDue, BigDecimal minimumDue, LocalDate dueDate) {
            this(statementDate, previousBalance, totalDue, minimumDue, dueDate, null);
        }
    }

    // The .xlsx statement lists the same figures as labelled rows: "STATEMENT DATE Jan 23, 2026", "TOTAL AMOUNT DUE PHP 33228.27".
    private static final String SHEET_DATE = "([A-Za-z]{3,9} \\d{1,2}, \\d{4})";
    private static final String SHEET_AMOUNT = "(?:PHP\\s*)?(-?[\\d,]+\\.\\d{2})";
    private static final Pattern SHEET_STATEMENT_DATE = Pattern.compile("(?im)^statement date\\s+" + SHEET_DATE);
    private static final Pattern SHEET_DUE_DATE = Pattern.compile("(?im)^payment due date\\s+" + SHEET_DATE);
    private static final Pattern SHEET_TOTAL = Pattern.compile("(?im)^total amount due\\s+" + SHEET_AMOUNT);
    private static final Pattern SHEET_MINIMUM = Pattern.compile("(?im)^minimum amount due\\s+" + SHEET_AMOUNT);
    private static final Pattern SHEET_PREVIOUS = Pattern.compile("(?im)^previous balance\\s+" + SHEET_AMOUNT);
    /** "CARD NUMBER 5292471506951135": the last four digits are what the PDF statements print. */
    private static final Pattern SHEET_CARD = Pattern.compile("(?im)^card number\\s+\\d*(\\d{4})(?!\\d)");

    private static CardSummary sheetCardSummary(String text) {
        Matcher date = SHEET_STATEMENT_DATE.matcher(text);
        Matcher total = SHEET_TOTAL.matcher(text);
        if (!date.find() || !total.find()) {
            return null;
        }
        Matcher due = SHEET_DUE_DATE.matcher(text);
        Matcher minimum = SHEET_MINIMUM.matcher(text);
        Matcher previous = SHEET_PREVIOUS.matcher(text);
        DateTimeFormatter shortDate = fmt("MMM d, yyyy");
        return new CardSummary(
                LocalDate.parse(date.group(1), shortDate),
                previous.find() ? money(previous.group(1)) : null,
                money(total.group(1)),
                minimum.find() ? money(minimum.group(1)) : null,
                due.find() ? LocalDate.parse(due.group(1), shortDate) : null);
    }

    // MariBank card: "MARICARD CREDIT 15 NOV 2026 35,000.00 34,425.44 1,032.77 07 DEC 2026" is the statement date,
    // credit limit, total due, minimum due and due date; the previous balance is the first figure under "(A) (B) …".
    private static final Pattern MARI_CARD_ROW = Pattern.compile(
            "(?im)^maricard credit +(\\d{1,2} [A-Za-z]{3} \\d{4}) +([\\d,]+\\.\\d{2}) +(-?[\\d,]+\\.\\d{2}) +([\\d,]+\\.\\d{2}) +(\\d{1,2} [A-Za-z]{3} \\d{4})");
    private static final Pattern MARI_CARD_PREVIOUS = Pattern.compile("\\(A-B-C\\+D\\+E-F\\+G\\)\\s+(-?[\\d,]+\\.\\d{2})");
    /** "CARD NUMBER: 529416****0609". */
    private static final Pattern MARI_CARD_NUMBER = Pattern.compile("(?i)card number:\\s*\\d+\\*+(\\d{4})\\b");

    // Maya Black card: "Billing date: 17 December 2026" is the statement date; the previous balance is the first amount,
    // right under the card's name "Maya Black CC"; "6 Jan 2027 9,270.83 PHP" is the due date and total due, and the
    // minimum due is the amount on the next line. The card's last four digits lead the purchases line: "4269 9,270.83 PHP".
    // shortcut: positional, as the PDF prints no labels; the credit limit (among unlabelled amounts) isn't read, so the card keeps its own.
    private static final Pattern MAYA_CARD_BILLING = Pattern.compile("(?im)^billing date:\\s*(\\d{1,2} [A-Za-z]+ \\d{4})");
    private static final Pattern MAYA_CARD_DUE = Pattern.compile("(?m)^(\\d{1,2} [A-Za-z]{3} \\d{4}) +([\\d,]+\\.\\d{2}) PHP\\R([\\d,]+\\.\\d{2}) PHP");
    private static final Pattern MAYA_CARD_PREVIOUS = Pattern.compile("(?im)^maya black cc\\R(-?[\\d,]+\\.\\d{2}) PHP");
    private static final Pattern MAYA_CARD_NUMBER = Pattern.compile("(?m)^(\\d{4}) [\\d,]+\\.\\d{2} PHP$");
    /** The due-date line once "PHP" is stripped: it starts with a full date, so it would pass for a transaction. */
    private static final Pattern MAYA_CARD_DUE_LINE = Pattern.compile("^\\d{1,2} [A-Za-z]{3} \\d{4} [\\d,]+\\.\\d{2}$");

    public static CardSummary cardSummary(String text) {
        Matcher mayaDue = MAYA_CARD_DUE.matcher(text);
        Matcher mayaBilling = MAYA_CARD_BILLING.matcher(text);
        if (mayaDue.find() && mayaBilling.find()) {
            Matcher previous = MAYA_CARD_PREVIOUS.matcher(text);
            return new CardSummary(
                    LocalDate.parse(mayaBilling.group(1), fmt("d MMMM yyyy")),
                    previous.find() ? money(previous.group(1)) : null,
                    money(mayaDue.group(2)),
                    money(mayaDue.group(3)),
                    LocalDate.parse(mayaDue.group(1), fmt("d MMM yyyy")));
        }
        Matcher mari = MARI_CARD_ROW.matcher(text);
        if (mari.find()) {
            Matcher previous = MARI_CARD_PREVIOUS.matcher(text);
            DateTimeFormatter day = fmt("d MMM yyyy");
            return new CardSummary(
                    LocalDate.parse(mari.group(1), day),
                    previous.find() ? money(previous.group(1)) : null,
                    money(mari.group(3)),
                    money(mari.group(4)),
                    LocalDate.parse(mari.group(5), day),
                    money(mari.group(2)));
        }
        CardSummary sheet = sheetCardSummary(text);
        if (sheet != null) {
            return sheet;
        }
        Matcher date = CARD_STATEMENT_DATE.matcher(text);
        Matcher previous = CARD_PREVIOUS.matcher(text);
        Matcher due = CARD_DUE.matcher(text);
        if (!date.find() || !due.find()) {
            return null;
        }
        DateTimeFormatter longDate = fmt("MMMM d, yyyy");
        return new CardSummary(
                LocalDate.parse(date.group(1), longDate),
                previous.find() ? money(previous.group(1)) : null,
                money(due.group(3)),
                money(due.group(2)),
                LocalDate.parse(due.group(1), longDate));
    }

    private static BigDecimal money(String amount) {
        return new BigDecimal(amount.replace(",", ""));
    }

    /**
     * The bank named earliest in the text, or null. The header comes first, so a bank that only shows up
     * in a transaction ("Transfer to GCash") doesn't win.
     * shortcut: only MariBank's header is checked against a real statement; add the others' wording when samples turn up.
     */
    public static Bank detectBank(String text) {
        Bank found = null;
        int at = Integer.MAX_VALUE;
        for (Bank bank : Bank.values()) {
            Matcher m = bank.mark.matcher(text);
            if (m.find() && m.start() < at) {
                found = bank;
                at = m.start();
            }
        }
        return found;
    }

    /** "MARIBANK ACCOUNT: 1234…", "Account No. 1234-5678-90", "GCash Number: 0917…", "Account number: +63915…". */
    private static final Pattern ACCOUNT_NUMBER = Pattern.compile(
            "\\b(?:account|acct|gcash|mobile)\\s*(?:no\\.?|number|#)?\\s*[:.]?\\s*\\+?(\\d{2,}(?:[ -]\\d{2,})*)",
            Pattern.CASE_INSENSITIVE);

    /** Maya statements that are money owed rather than held; their layout and rules aren't known yet. */
    private static final Pattern MAYA_CREDIT = Pattern.compile("(?i)easy credit|personal loan");

    /**
     * Why this statement can't be imported, or null when it can.
     * shortcut: only the first 800 characters (the statement's title area) are checked, so a wallet
     * payment to Easy Credit further down doesn't count; revisit with real Easy Credit / loan samples.
     */
    public static String unsupported(String text, Bank bank) {
        if (bank == Bank.MAYA) {
            Matcher m = MAYA_CREDIT.matcher(text.substring(0, Math.min(800, text.length())));
            if (m.find()) {
                return "Maya " + (m.group().equalsIgnoreCase("easy credit") ? "Easy Credit" : "Personal Loan")
                        + " statements can't be imported yet: they're money owed, not money held. Maya Wallet and Maya Bank statements work.";
            }
        }
        return null;
    }

    // "OFF-US ATM WITHDRAWAL" (UnionBank), "Overseas ATM Cash Withdrawal" (MariBank), "Withdrawal from ARANETA CENTER 2" (Maya),
    // "W/D FR SAV BDO" (BDO, at the branch).
    private static final Pattern CASH_WITHDRAWAL = Pattern.compile("(?i)\\batm\\b.*withdrawal|cash withdrawal|^withdrawal from\\b|^w/d fr sav\\b");

    // Card charges that are the bank's own: interest, and its named fees. "Rent Fees" paid to a landlord isn't one.
    private static final Pattern CARD_INTEREST = Pattern.compile("(?i)\\binterest\\b|finance charge");
    private static final Pattern CARD_FEE = Pattern.compile("(?i)\\b(processing|annual|membership|late(?: payment)?|service|cash advance|quasi-cash|overlimit)\\s+fee\\b");

    /**
     * UnionBank payroll credit: an S-reference and the employee's name as "Surname, Given names" (PDF),
     * or the batch name, "AUSTRIAPAYROLLJAN312026" (.xlsx).
     */
    private static final Pattern UNIONBANK_PAYROLL = Pattern.compile(
            "^S\\d+ (?:[A-Za-z][A-Za-z .'-]*, [A-Za-z][A-Za-z .'-]*|\\S*PAYROLL\\S*)$");

    /**
     * The income / expense account a row belongs to, or "" for Incoming / Outgoing Transfers.
     * shortcut: one built-in rule (UnionBank payroll → Salary Income); move to user-editable rules when a second one is needed.
     */
    public static String category(Bank bank, Line line) {
        if (bank == Bank.UNIONBANK && !line.debit() && UNIONBANK_PAYROLL.matcher(line.description()).matches()) {
            return "Salary Income";
        }
        // Cash taken out at an ATM or counter goes into the user's Cash account, not spending.
        if (!bank.card && line.debit() && CASH_WITHDRAWAL.matcher(line.description()).find()) {
            return "Cash";
        }
        if (bank.card && line.debit()) {
            if (CARD_INTEREST.matcher(line.description()).find()) return "Loan Interest";
            if (CARD_FEE.matcher(line.description()).find()) return "Loan Fees";
        }
        return "";
    }

    // "Bills Payment for Maya Personal Loan" (Maya Wallet).
    private static final Pattern MAYA_LOAN_PAYMENT = Pattern.compile("(?i)\\bfor maya personal loan\\b");

    // "Mari Loan (Loan Repayment)" (MariBank); a card's "Bill Repayment (Loan Repayment)" doesn't start this way.
    private static final Pattern MARI_LOAN_PAYMENT = Pattern.compile("(?i)^mari ?loan\\b.*repayment");

    // "UB476349 BILLS PAYMENT To biller: UNIONBANK MASTERCARD" (UnionBank payroll).
    private static final Pattern UNIONBANK_CARD_PAYMENT =
            Pattern.compile("(?i)\\bbills payment\\b.*\\bto biller:\\s*unionbank mastercard\\b");

    /** True for a UnionBank bank row that pays the UnionBank credit card. */
    public static boolean paysUnionBankCard(Bank bank, Line line) {
        return bank == Bank.UNIONBANK && line.debit() && UNIONBANK_CARD_PAYMENT.matcher(line.description()).find();
    }

    // "Credit Card Repayment (MariCard Credit)" (MariBank's app), "Credit Card Bill Repayment (Loan Repayment)" (its statement).
    private static final Pattern MARIBANK_CARD_PAYMENT = Pattern.compile("(?i)^credit card (bill )?repayment\\b");

    /** True for a MariBank savings row that pays the MariBank credit card. */
    public static boolean paysMariBankCard(Bank bank, Line line) {
        return bank == Bank.MARIBANK && line.debit() && MARIBANK_CARD_PAYMENT.matcher(line.description()).find();
    }

    // "Sent money to Maya Savings", "Received money from Maya Bank" (Maya Wallet).
    private static final Pattern MAYA_SAVINGS_MOVE =
            Pattern.compile("(?i)^(sent money to|received money from) maya (savings|bank)\\b");

    /** True for a Maya row that moves money between the wallet and the user's own Maya Savings. */
    public static boolean movesSavings(Bank bank, Line line) {
        return bank == Bank.MAYA && MAYA_SAVINGS_MOVE.matcher(line.description()).find();
    }

    /** The loan account a payment goes into ("Maya Personal Loan"), or null when the row doesn't pay a known loan. */
    public static String loanPaidBy(Bank bank, Line line) {
        if (!line.debit()) {
            return null;
        }
        if (bank == Bank.MAYA && MAYA_LOAN_PAYMENT.matcher(line.description()).find()) {
            return "Maya Personal Loan";
        }
        return bank == Bank.MARIBANK && MARI_LOAN_PAYMENT.matcher(line.description()).find() ? "MariBank Loan" : null;
    }

    /** Name for an account created from a statement: Maya's mobile-number account is the wallet, any other its bank savings. */
    public static String accountLabel(Bank bank, String accountNumber) {
        boolean mobile = accountNumber != null && accountNumber.matches("(63|0)9\\d{9}");
        return bank == Bank.MAYA ? (mobile ? "Maya Wallet" : "Maya Savings") : bank.label;
    }

    /** Maya Savings prints its number unlabelled, as the first thing on the line under "Consumer Savings": "8083 0917 0005". */
    private static final Pattern MAYA_SAVINGS_NUMBER = Pattern.compile("(?m)^(\\d{4} \\d{4} \\d{4})(?!\\d)");

    /** The statement's account number as digits only, or null when none is printed. */
    public static String accountNumber(String text, Bank bank) {
        if (bank != null && bank.card) {
            // A transaction history lists every card on the account; the virtual card's number is the one the
            // monthly statement prints, so it's the one that keeps both in the same account.
            // shortcut: assumes the statement always prints the virtual card; revisit if a statement shows the principal card.
            Matcher virtual = CARD_VIRTUAL.matcher(text);
            if (virtual.find()) {
                return virtual.group(1);
            }
            Matcher sheet = SHEET_CARD.matcher(text);
            if (sheet.find()) {
                return sheet.group(1);
            }
            Matcher mari = MARI_CARD_NUMBER.matcher(text);
            if (mari.find()) {
                return mari.group(1);
            }
            Matcher maya = MAYA_CARD_NUMBER.matcher(text);
            if (maya.find()) {
                return maya.group(1);
            }
            Matcher m = CARD_LAST4.matcher(text);
            return m.find() ? m.group(1).replaceAll("\\D", "") : null;
        }
        String number = accountNumber(text);
        if (number == null && bank == Bank.MAYA) {
            Matcher m = MAYA_SAVINGS_NUMBER.matcher(text);
            return m.find() ? m.group(1).replace(" ", "") : null;
        }
        return number;
    }

    public static String accountNumber(String text) {
        Matcher m = ACCOUNT_NUMBER.matcher(text);
        while (m.find()) {
            String digits = m.group(1).replaceAll("\\D", "");
            if (digits.length() >= 6 && digits.length() <= 34) {
                return digits;
            }
        }
        return null;
    }

    public record Line(LocalDate date, String description, BigDecimal amount, boolean debit) {}

    /** Balances and period dates are null when the statement doesn't print them. */
    public record Result(List<Line> lines, List<String> skipped,
                         BigDecimal openingBalance, BigDecimal closingBalance,
                         LocalDate periodStart, LocalDate periodEnd) {}

    private record DateFormat(Pattern pattern, DateTimeFormatter formatter, boolean hasYear) {}

    private record Amount(BigDecimal signed, Boolean debit) {}

    private record Dated(LocalDate date, String rest) {}

    /** A row before its direction is settled; debit is null until the running balance decides it. */
    private record Row(LocalDate date, String description, BigDecimal amount, Boolean debit, BigDecimal balance, String raw) {
        Row describedAs(String text) {
            return new Row(date, text, amount, debit, balance, raw);
        }
    }

    /** Year for dates printed without one: the period's start year, or its end year for dates before the start (Dec–Jan statements). */
    private record YearRule(int year, LocalDate periodStart, LocalDate periodEnd, int endYear) {}

    private static final List<DateFormat> DATE_FORMATS = List.of(
            new DateFormat(Pattern.compile("^(\\d{4}-\\d{2}-\\d{2})"), fmt("yyyy-MM-dd"), true),
            new DateFormat(Pattern.compile("^(\\d{1,2}/\\d{1,2}/\\d{4})"), fmt("M/d/yyyy"), true),
            new DateFormat(Pattern.compile("^(\\d{1,2}/\\d{1,2}/\\d{2})(?!\\d)"), fmt("M/d/yy"), true),
            new DateFormat(Pattern.compile("^(\\d{1,2} [A-Za-z]{3} \\d{4})"), fmt("d MMM yyyy"), true),
            new DateFormat(Pattern.compile("^(\\d{1,2}-[A-Za-z]{3}-\\d{4})"), fmt("d-MMM-yyyy"), true),
            new DateFormat(Pattern.compile("^([A-Za-z]{3} \\d{1,2},? \\d{4})"), fmt("MMM d yyyy"), true),
            new DateFormat(Pattern.compile("^([A-Za-z]{3} \\d{1,2})(?![\\d,.])"), fmt("MMM d yyyy"), false),
            new DateFormat(Pattern.compile("^(\\d{1,2} [A-Za-z]{3})(?![A-Za-z])"), fmt("d MMM yyyy"), false)
    );

    private static final Pattern PERIOD = Pattern.compile(
            "(\\d{1,2}\\s+[A-Za-z]{3}\\s+20\\d{2})\\s+(?:to|-)\\s+(\\d{1,2}\\s+[A-Za-z]{3}\\s+20\\d{2})",
            Pattern.CASE_INSENSITIVE);
    /** A row the parser adds where GCash's running balance moved by more or less than the row says. */
    public static final String GCASH_CORRECTION = "GCash balance correction (unlisted reversal or charge)";
    private static final Pattern PAGE_FOOTER =Pattern.compile("(?i)page \\d+ of \\d+");
    private static final Pattern PERIOD_ISO = Pattern.compile("(20\\d{2}-[01]\\d-[0-3]\\d) to (20\\d{2}-[01]\\d-[0-3]\\d)");
    private static final Pattern LONE_AMOUNT =Pattern.compile("-?[\\d,]+\\.\\d{2}");
    private static final Pattern PERIOD_DAYS = Pattern.compile("(?m)^(\\d{1,2})-(\\d{1,2}) ([A-Za-z]{3} 20\\d{2})$");
    /** Sections after the transaction list whose dated rows are not transactions (e.g. MariBank's daily interest table). */
    private static final Pattern STOP = Pattern.compile("interest & tax details");
    /** MariBank's monthly interest row has a month but no day ("OCT 21.82"). */
    private static final Pattern MONTH_ONLY = Pattern.compile("^([A-Za-z]{3}) (?=\\(?-?[\\d,]+\\.\\d{2})");

    // UnionBank: "Received from …" is money in; "Sent to …", "BILLS PAYMENT", "OUTWARD REMITTANCE", "INSTAPAY FEE" are money out.
    private static final Pattern MONEY_IN_WORDS = Pattern.compile("(?i)\\breceived (?:from|via)\\b");
    private static final Pattern MONEY_OUT_WORDS = Pattern.compile("(?i)\\bsent to\\b|\\bbills payment\\b|\\boutward remittance\\b|\\binstapay fee\\b");

    private static final Pattern TIME =Pattern.compile("^\\d{1,2}:\\d{2}(?::\\d{2})?\\s*(?:[AaPp][Mm])?");
    // "PHP44,000.00" (BDO) has no space before the amount.
    private static final Pattern CURRENCY = Pattern.compile("(?i)\\bPHP(?![A-Za-z])|₱");
    private static final Pattern NEGATIVE_CURRENCY = Pattern.compile("(?i)-\\s*(?:PHP|₱)\\s*(?=\\d)");
    private static final Pattern AMOUNT = Pattern.compile(
            "^(\\()?(?:\\+|(-))?((?:\\d{1,3}(?:,\\d{3})+|\\d+)\\.\\d{2})\\)?(-)?(DR|CR)?$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern YEAR = Pattern.compile("\\b(20\\d{2})\\b");
    private static final Pattern OPENING = Pattern.compile(
            "beginning balance|opening balance|previous balance|starting balance|balance forward|balance brought forward");
    private static final Pattern CLOSING = Pattern.compile(
            "ending balance|closing balance|available balance|total debit|total credit|^total\\b");

    private BankStatementParser() {
    }

    public static Result parse(String text, Bank bank) {
        YearRule years = yearRule(text);
        // MariBank prints the counterparty on the line above the date/amount and the type on the line below.
        boolean nameAboveTypeBelow = bank == Bank.MARIBANK || bank == Bank.MARIBANK_CARD;
        // UnionBank and BDO wrap long descriptions onto the line below the row.
        boolean wrapsBelow = bank == Bank.UNIONBANK || bank == Bank.BDO;
        // Maya puts the time and the transaction's details on the line below ("11:08:52 PM Credit via InstaPay").
        boolean detailBelow = bank == Bank.MAYA;
        // GCash wraps a long description and prints the row's amounts on the wrapped line ("… ending in 2043 and" / "invno:… 150.00 282.56").
        boolean amountsBelow = bank == Bank.GCASH;
        String held = null;

        List<Row> rows = new ArrayList<>();
        List<String> skipped = new ArrayList<>();
        BigDecimal openingBalance = null;
        BigDecimal closingBalance = null;
        boolean summaryHeader = false;
        String lineAbove = "";
        int awaitingType = -1;

        for (String raw : text.split("\\R")) {
            // "-PHP 7,862.36" (Maya) keeps its sign: "-7,862.36".
            String line = CURRENCY.matcher(NEGATIVE_CURRENCY.matcher(raw).replaceAll("-")).replaceAll("").replaceAll("\\s+", " ").trim();
            if (detailBelow) {
                // Maya Savings: "- 4,990.28" → "-4,990.28".
                line = line.replaceAll("(^| )- (?=\\d)", "$1-");
            }
            if (line.isEmpty()) {
                continue;
            }
            boolean joined = false;
            if (held != null) {
                // Only an undated line can be the held row's wrapped part; join once, so a dated title doesn't swallow the page.
                if (leadingDate(line, years) == null) {
                    line = held + " " + line;
                    joined = true;
                }
                held = null;
            }
            String lower = line.toLowerCase(Locale.ROOT);
            if (PAGE_FOOTER.matcher(line).matches()) {
                awaitingType = -1; // not a wrapped description
                continue;
            }
            if (bank == Bank.MAYA_CARD && MAYA_CARD_DUE_LINE.matcher(line).matches()) {
                continue; // the summary's due date and total due, not a transaction
            }
            if (STOP.matcher(lower).find()) {
                break;
            }

            // Summary table ("STARTING BALANCE ... ENDING BALANCE" header, then a row of amounts):
            // the first amount is the opening balance and the last is the closing balance.
            if (summaryHeader) {
                List<Amount> amounts = trailingAmounts(new ArrayList<>(List.of(line.split(" "))));
                if (amounts.size() >= 2) {
                    summaryHeader = false;
                    if (openingBalance == null) {
                        openingBalance = amounts.get(0).signed();
                        closingBalance = amounts.get(amounts.size() - 1).signed();
                    }
                }
                continue; // e.g. the "(PHP) (PHP)" unit row under the header
            }

            if (OPENING.matcher(lower).find()) {
                List<Amount> amounts = trailingAmounts(new ArrayList<>(List.of(line.split(" "))));
                if (!amounts.isEmpty()) {
                    if (openingBalance == null) {
                        openingBalance = amounts.get(amounts.size() - 1).signed();
                    }
                } else if (lower.contains("ending balance")) {
                    summaryHeader = true;
                }
                continue;
            }
            if (CLOSING.matcher(lower).find()) {
                if (closingBalance == null && (lower.contains("ending balance") || lower.contains("closing balance"))) {
                    List<Amount> amounts = trailingAmounts(new ArrayList<>(List.of(line.split(" "))));
                    if (!amounts.isEmpty()) {
                        closingBalance = amounts.get(amounts.size() - 1).signed();
                    }
                }
                continue;
            }
            // Maya Savings' summary starts with the opening balance, unlabelled, on a line of its own.
            if (detailBelow && openingBalance == null && rows.isEmpty() && LONE_AMOUNT.matcher(line).matches()) {
                openingBalance = new BigDecimal(line.replace(",", ""));
                continue;
            }

            Dated dated = leadingDate(line, years);
            Matcher monthOnly = MONTH_ONLY.matcher(line);
            if (dated == null && nameAboveTypeBelow && monthOnly.find()) {
                dated = monthEnd(monthOnly.group(1), line.substring(monthOnly.end()), years);
            }
            if (dated == null) {
                // header, footer, or wrapped description line
                Matcher time = TIME.matcher(line);
                boolean timeDetail = detailBelow && time.find();
                if (awaitingType >= 0 && (nameAboveTypeBelow || timeDetail
                        || (wrapsBelow && line.length() <= 40))) { // a footer sentence is longer
                    Row row = rows.get(awaitingType);
                    String extra = timeDetail ? line.substring(time.end()).trim() : line;
                    rows.set(awaitingType, row.describedAs(
                            extra.isEmpty() ? row.description()
                            : nameAboveTypeBelow || timeDetail ? row.description() + " (" + extra + ")"
                            : row.description() + " " + extra));
                } else {
                    lineAbove = line;
                }
                awaitingType = -1;
                continue;
            }
            awaitingType = -1;
            String above = lineAbove;
            lineAbove = "";
            String rest = dated.rest();
            if (bank.card) {
                // Card transaction histories print the posting date after the transaction date: drop it.
                Dated posted = leadingDate(rest, years);
                if (posted != null) {
                    rest = posted.rest();
                }
            }
            List<String> tokens = new ArrayList<>(List.of(rest.split(" ")));
            List<Amount> amounts = trailingAmounts(tokens);
            if (amounts.isEmpty()) {
                if (amountsBelow && !joined) {
                    held = line;
                }
                continue;
            }

            Amount first = amounts.get(0);
            BigDecimal balance = amounts.size() >= 2 ? amounts.get(amounts.size() - 1).signed() : null;
            // On a card statement a positive amount is a charge (money out: you owe more), a negative one a payment.
            // MariBank's card prints it the other way round: "-8.00" is a purchase, "+250.00" a repayment.
            Boolean debit = bank == Bank.MARIBANK_CARD ? Boolean.valueOf(first.signed().signum() < 0)
                    : bank.card ? Boolean.valueOf(first.signed().signum() > 0) : first.debit();
            if (debit == null && balance == null && bank == Bank.BDO) {
                debit = false; // BDO prints money out as "-PHP…" and money in unsigned, with no balance column.
            }
            if (debit == null && balance == null) {
                skipped.add(raw.trim());
                continue;
            }

            String description = String.join(" ", tokens).trim();
            if (nameAboveTypeBelow) {
                description = (above + " " + description).trim();
            }
            if (nameAboveTypeBelow || wrapsBelow || detailBelow) {
                awaitingType = rows.size();
            }
            rows.add(new Row(dated.date(), description.isEmpty() ? "Statement entry" : description,
                    first.signed().abs(), debit, balance, raw.trim()));
        }

        // Directions the text doesn't print come from the running balance, read oldest first.
        boolean newestFirst = balanceSteps(rows, true) > balanceSteps(rows, false);
        List<Row> oldestFirst = new ArrayList<>(rows);
        if (newestFirst) {
            Collections.reverse(oldestFirst);
        }

        List<Line> lines = new ArrayList<>();
        BigDecimal before = openingBalance;
        boolean first = true;
        for (Row row : oldestFirst) {
            Boolean debit = row.debit();
            if (debit == null) {
                if (before != null) {
                    debit = row.balance().compareTo(before) < 0;
                } else if (row.balance().compareTo(row.amount()) < 0) {
                    // No opening balance printed (UnionBank's history): money in would mean the account
                    // started below zero, which a bank or wallet account can't, so it was money out.
                    debit = true;
                } else if (row.balance().compareTo(row.amount()) == 0) {
                    // shortcut: balance = amount is read as the account's first money in (from zero); money out
                    // from twice the amount is possible but rarer. Anything else goes to skipped.
                    debit = false;
                } else if (MONEY_IN_WORDS.matcher(row.description()).find()) {
                    // A balance well above the amount can't tell the direction of the history's first row; its wording can.
                    debit = false;
                } else if (MONEY_OUT_WORDS.matcher(row.description()).find()) {
                    debit = true;
                }
            }
            // GCash's history lists failed attempts as debits and their reversals not at all; its running
            // balance is what really moved, so the ledger follows it.
            boolean checked = bank == Bank.GCASH && debit != null && before != null && row.balance() != null;
            if (checked && row.balance().compareTo(before) == 0) {
                skipped.add(row.raw() + " (the balance didn't change: a failed transaction)");
            } else if (debit == null) {
                skipped.add(row.raw());
            } else {
                lines.add(new Line(row.date(), row.description(), row.amount(), debit));
                if (checked) {
                    BigDecimal expected = debit ? before.subtract(row.amount()) : before.add(row.amount());
                    BigDecimal gap = row.balance().subtract(expected);
                    if (gap.signum() != 0) {
                        // shortcut: the gap is booked on this row's date; which earlier row was reversed isn't printed.
                        lines.add(new Line(row.date(), GCASH_CORRECTION, gap.abs(), gap.signum() < 0));
                    }
                }
                if (first && openingBalance == null && row.balance() != null) {
                    openingBalance = debit ? row.balance().add(row.amount()) : row.balance().subtract(row.amount());
                }
            }
            first = false;
            if (row.balance() != null) {
                before = row.balance();
            }
        }
        if (closingBalance == null && !oldestFirst.isEmpty() && oldestFirst.get(oldestFirst.size() - 1).balance() != null) {
            closingBalance = oldestFirst.get(oldestFirst.size() - 1).balance();
        }
        if (newestFirst) {
            Collections.reverse(lines);
        }
        if (bank.card) {
            // A card's balance is what's owed, so the ledger holds it negative: previous balance → total due,
            // over the month that ends on the statement date.
            CardSummary card = cardSummary(text);
            if (card != null) {
                return new Result(lines, skipped,
                        card.previousBalance() == null ? null : card.previousBalance().negate(),
                        card.totalDue().negate(),
                        // MariBank and Maya print the period; a first statement is shorter than a month (MariBank 9–15 Sep).
                        (bank == Bank.MARIBANK_CARD || bank == Bank.MAYA_CARD) && years.periodStart() != null ? years.periodStart()
                                : card.statementDate().minusMonths(1).plusDays(1),
                        card.statementDate());
            }
        }
        return new Result(lines, skipped, openingBalance, closingBalance, years.periodStart(), years.periodEnd());
    }

    /**
     * How many rows' balance differs from the row before them in time by exactly their amount, reading
     * the list as newest first or as oldest first. The order with more such steps is the real one.
     */
    private static int balanceSteps(List<Row> rows, boolean newestFirst) {
        int steps = 0;
        for (int i = 0; i < rows.size(); i++) {
            int previous = newestFirst ? i + 1 : i - 1;
            if (previous < 0 || previous >= rows.size()) {
                continue;
            }
            BigDecimal now = rows.get(i).balance();
            BigDecimal then = rows.get(previous).balance();
            if (now != null && then != null && now.subtract(then).abs().compareTo(rows.get(i).amount()) == 0) {
                steps++;
            }
        }
        return steps;
    }

    /** Dates a month-only row on the month's last day; null if {@code month} isn't a month name. */
    private static Dated monthEnd(String month, String rest, YearRule years) {
        try {
            LocalDate first = LocalDate.parse("1 " + month + " " + years.year(), fmt("d MMM yyyy"));
            LocalDate date = first.withDayOfMonth(first.lengthOfMonth());
            if (years.periodStart() != null && date.isBefore(years.periodStart())) {
                date = date.withYear(years.endYear());
            }
            return new Dated(date, rest.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static YearRule yearRule(String text) {
        Matcher period = PERIOD.matcher(text);
        if (period.find()) {
            try {
                LocalDate start = LocalDate.parse(period.group(1).replaceAll("\\s+", " "), fmt("d MMM yyyy"));
                LocalDate end = LocalDate.parse(period.group(2).replaceAll("\\s+", " "), fmt("d MMM yyyy"));
                return new YearRule(start.getYear(), start, end, end.getYear());
            } catch (DateTimeParseException ignored) {
                // fall through to the first year mentioned
            }
        }
        // GCash: "2026-09-10 to 2026-11-08".
        Matcher iso = PERIOD_ISO.matcher(text);
        if (iso.find()) {
            LocalDate start = LocalDate.parse(iso.group(1));
            LocalDate end = LocalDate.parse(iso.group(2));
            return new YearRule(start.getYear(), start, end, end.getYear());
        }
        // Maya Savings: "1-30 Sep 2026" (its statement date, printed first, can be next year's).
        Matcher days = PERIOD_DAYS.matcher(text);
        if (days.find()) {
            try {
                LocalDate start = LocalDate.parse(days.group(1) + " " + days.group(3), fmt("d MMM yyyy"));
                LocalDate end = LocalDate.parse(days.group(2) + " " + days.group(3), fmt("d MMM yyyy"));
                return new YearRule(start.getYear(), start, end, end.getYear());
            } catch (DateTimeParseException ignored) {
                // fall through to the first year mentioned
            }
        }
        // shortcut: without a "d MMM yyyy to d MMM yyyy" period, year-less dates take the first 20xx year in the text; Dec–Jan statements get Dec rows wrong. Add the bank's period format to PERIOD when one turns up.
        Matcher yearMatch = YEAR.matcher(text);
        int year = yearMatch.find() ? Integer.parseInt(yearMatch.group(1)) : LocalDate.now().getYear();
        return new YearRule(year, null, null, year);
    }

    /** Returns the date and the rest of the line, or null when the line doesn't start with a date. */
    private static Dated leadingDate(String line, YearRule years) {
        for (DateFormat format : DATE_FORMATS) {
            Matcher m = format.pattern().matcher(line);
            if (!m.find()) {
                continue;
            }
            String value = m.group(1).replace(",", "");
            if (!format.hasYear()) {
                value = value + " " + years.year();
            }
            try {
                LocalDate date = LocalDate.parse(value, format.formatter());
                if (!format.hasYear() && years.periodStart() != null && date.isBefore(years.periodStart())) {
                    date = date.withYear(years.endYear());
                }
                // Maya Savings: "7 Sep, 04:35 PM Wallet Transfer …".
                String rest = TIME.matcher(line.substring(m.end()).replaceFirst("^,", "").trim()).replaceFirst("").trim();
                return new Dated(date, rest);
            } catch (DateTimeParseException ignored) {
                // e.g. "Ref 12" looks like "MMM d" but isn't a month
            }
        }
        return null;
    }

    /** Pops amount tokens (and standalone DR/CR markers) off the end of {@code tokens}, in line order. */
    private static List<Amount> trailingAmounts(List<String> tokens) {
        List<Amount> amounts = new ArrayList<>();
        Boolean pendingMarker = null;
        while (!tokens.isEmpty()) {
            String token = tokens.get(tokens.size() - 1);
            String upper = token.toUpperCase(Locale.ROOT);
            if (upper.equals("DR") || upper.equals("CR")) {
                pendingMarker = upper.equals("DR");
                tokens.remove(tokens.size() - 1);
                continue;
            }
            Matcher m = AMOUNT.matcher(token);
            if (!m.matches()) {
                break;
            }
            tokens.remove(tokens.size() - 1);
            boolean negative = m.group(1) != null || m.group(2) != null || m.group(4) != null;
            BigDecimal value = new BigDecimal(m.group(3).replace(",", ""));
            Boolean debit = negative ? Boolean.TRUE
                    : m.group(5) != null ? Boolean.valueOf(m.group(5).equalsIgnoreCase("DR"))
                    : pendingMarker;
            amounts.add(0, new Amount(negative ? value.negate() : value, debit));
            pendingMarker = null;
        }
        return amounts;
    }

    private static DateTimeFormatter fmt(String pattern) {
        return new DateTimeFormatterBuilder().parseCaseInsensitive().appendPattern(pattern)
                .toFormatter(Locale.ENGLISH);
    }
}
