package com.finankal.api.service;

import com.finankal.api.dto.AccountDto;
import com.finankal.api.dto.BankStatementDto;
import com.finankal.api.dto.StatementImportResultDto;
import com.finankal.api.dto.StatementImportResultDto.Status;
import com.finankal.api.finance.FinanceEngineGrpc;
import com.finankal.api.finance.FinanceProtos;
import com.finankal.api.service.BankStatementParser.Bank;
import com.finankal.api.service.BankStatementParser.Line;
import io.grpc.StatusRuntimeException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Parses PDF (or .xlsx) statements and hands each to the engine, which imports it in one transaction
 * (see docs/adr/0001-bank-statement-import.md). The bank and account are detected from the
 * statement unless the caller chooses them.
 */
@Service
public class StatementImportService {

    private static final Logger logger = LoggerFactory.getLogger(StatementImportService.class);

    @Autowired
    private FinanceEngineGrpc.FinanceEngineBlockingStub financeEngineStub;

    @Autowired
    private UserService userService;

    public record Upload(String fileName, byte[] pdf) {}

    /**
     * label names the kind of account the rows belong to ("Maya Wallet").
     * bill is a credit card statement's summary (null for bank statements and card histories).
     */
    private record Parsed(String fileName, Bank bank, BankStatementParser.Result result, String accountNumber, String label,
                          LocalDate start, LocalDate end, String sha256, BankStatementParser.CardSummary bill) {}

    /**
     * bank and accountId are optional: null means detect from each statement. One file failing,
     * or already being imported, doesn't stop the others.
     */
    public List<StatementImportResultDto> importStatements(
            List<Upload> uploads,
            String password,
            Bank bank,
            String userId,
            String accountId,
            boolean replace
    ) {
        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException("userId is required");
        }
        // The account id comes from the browser; check ownership before the engine uses it.
        if (accountId != null && userService.getUserAccounts(UUID.fromString(userId)).stream().noneMatch(a -> a.getId().equals(accountId))) {
            throw new IllegalArgumentException("The selected account doesn't belong to this user");
        }

        List<StatementImportResultDto> results = new ArrayList<>();
        List<Parsed> ready = new ArrayList<>();
        List<Upload> screenshots = new ArrayList<>(); // all of one upload's images make one statement
        for (Upload upload : uploads) {
            if (upload.fileName() != null && upload.fileName().toLowerCase(Locale.ROOT).matches(".*\\.(png|jpe?g)")) {
                screenshots.add(upload);
                continue;
            }
            try {
                if (upload.pdf().length == 0) {
                    throw new IllegalArgumentException("The file is empty.");
                }
                String name = upload.fileName() == null ? "" : upload.fileName().toLowerCase(Locale.ROOT);
                String text = name.endsWith(".csv") ? StatementCsvText.extract(upload.pdf())
                        : name.endsWith(".xlsx") ? StatementXlsxText.extract(upload.pdf(), password)
                        : StatementPdfText.extract(upload.pdf(), password);
                if (LoanDisclosureParser.isDisclosure(text)) {
                    // Loans first, so statements in the same upload can pay into them.
                    results.add(sendLoan(upload, LoanDisclosureParser.parse(text), userId));
                } else {
                    ready.add(parse(upload, text, bank));
                }
            } catch (IllegalArgumentException e) {
                results.add(StatementImportResultDto.notImported(upload.fileName(), Status.FAILED, null, e.getMessage()));
            }
        }
        readScreenshots(screenshots, bank, ready, results);
        // Oldest first, so each statement's balance check already includes the months before it.
        ready.sort(Comparator.comparing(Parsed::start));
        for (Parsed parsed : ready) {
            results.add(send(parsed, userId, accountId, replace));
        }
        return results;
    }

    /** A loan disclosure statement: the engine creates the loan, books what was lent and deducted, and its deadlines. */
    private StatementImportResultDto sendLoan(Upload upload, LoanDisclosureParser.Loan loan, String userId) {
        // Payments come from the lender's own wallet / bank account, when it's tracked.
        String source = userService.getUserAccounts(UUID.fromString(userId)).stream()
                .filter(a -> "ASSET".equals(a.getType()) && a.getName().startsWith(loan.lender()))
                .map(AccountDto::getId)
                .findFirst().orElse("");
        FinanceProtos.ImportLoanRequest.Builder request = FinanceProtos.ImportLoanRequest.newBuilder()
                .setUserId(userId)
                .setAccountNumber(loan.accountNumber())
                .setAccountName(loan.accountName())
                .setBookedOn(loan.bookedOn().toString())
                .setAmount(loan.amount().toPlainString())
                .setDeducted(loan.deducted().toPlainString())
                .setDailyRate(loan.dailyRate().toPlainString())
                .setSourceAccountId(source)
                .setScheduleName(String.format("%s ₱%,.0f (%d months, from %s)", loan.accountName(), loan.amount(),
                        loan.installments().size(), loan.bookedOn().format(DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))))
                .setFileSha256(sha256(upload.pdf()));
        for (LoanDisclosureParser.Installment in : loan.installments()) {
            request.addInstallments(FinanceProtos.Installment.newBuilder()
                    .setDueDate(in.dueDate().toString())
                    .setAmount(in.payment().toPlainString()));
        }

        FinanceProtos.ImportLoanResponse response;
        try {
            response = financeEngineStub.importLoan(request.build());
        } catch (StatusRuntimeException e) {
            String reason = e.getStatus().getDescription();
            switch (e.getStatus().getCode()) {
                case ALREADY_EXISTS:
                    return StatementImportResultDto.notImported(upload.fileName(), Status.ALREADY_IMPORTED, loan.accountName(), reason);
                case INVALID_ARGUMENT, NOT_FOUND:
                    return StatementImportResultDto.notImported(upload.fileName(), Status.FAILED, loan.accountName(), reason);
                default:
                    throw e;
            }
        }
        logger.info("Imported {} loan {} with {} installments", loan.lender(), response.getAccountId(), loan.installments().size());
        // Two transactions: the money lent (less deductions) and the deductions themselves.
        return new StatementImportResultDto(upload.fileName(), Status.IMPORTED, loan.accountName(), response.getAccountName(),
                loan.deducted().signum() > 0 ? 2 : 1, List.of(), List.of(), List.of(), List.of(), null);
    }

    public List<BankStatementDto> listStatements(UUID userId) {
        FinanceProtos.ListBankStatementsResponse response = financeEngineStub.listBankStatements(
                FinanceProtos.ListBankStatementsRequest.newBuilder().setUserId(userId.toString()).build());
        return response.getStatementsList().stream()
                .map(s -> new BankStatementDto(s.getId(), s.getAccountId(), s.getBank(), s.getPeriodStart(), s.getPeriodEnd(),
                        Instant.ofEpochSecond(s.getImportedAt().getSeconds(), s.getImportedAt().getNanos()).toString()))
                .toList();
    }

    private static Parsed parse(Upload upload, String text, Bank chosen) {
        Bank bank = chosen != null ? chosen : BankStatementParser.detectBank(text);
        if (bank == null) {
            throw new IllegalArgumentException("Couldn't tell which bank this statement is from. Choose the bank and import it again.");
        }

        String unsupported = BankStatementParser.unsupported(text, bank);
        if (unsupported != null) {
            throw new IllegalArgumentException(unsupported);
        }

        BankStatementParser.Result parsed = BankStatementParser.parse(text, bank);
        LocalDate start = parsed.periodStart() != null ? parsed.periodStart()
                : parsed.lines().stream().map(Line::date).min(LocalDate::compareTo).orElse(null);
        LocalDate end = parsed.periodEnd() != null ? parsed.periodEnd()
                : parsed.lines().stream().map(Line::date).max(LocalDate::compareTo).orElse(null);
        if (start == null || end == null) {
            throw new IllegalArgumentException("No transactions or statement period were found in this file. Check that it's a "
                    + bank.label + " statement.");
        }
        BankStatementParser.CardSummary bill = bank.card ? BankStatementParser.cardSummary(text) : null;
        String number = BankStatementParser.accountNumber(text, bank);
        return new Parsed(upload.fileName(), bank, parsed, number, BankStatementParser.accountLabel(bank, number),
                start, end, sha256(upload.pdf()), bill);
    }

    private record Screenshot(Upload upload, String text) {}

    /** Sorts screenshots by the app they show; each app's screenshots become one statement. */
    private static void readScreenshots(List<Upload> uploads, Bank chosen, List<Parsed> ready,
                                        List<StatementImportResultDto> results) {
        List<Screenshot> mari = new ArrayList<>();
        List<Screenshot> maya = new ArrayList<>();
        for (Upload upload : uploads) {
            try {
                String text = StatementImageText.extract(upload.pdf());
                if (MariScreenshotParser.isHistory(text)) {
                    mari.add(new Screenshot(upload, text));
                } else if (text.contains("Transactions")) {
                    // Maya's gray labels and date pills only read from a high-contrast copy.
                    maya.add(new Screenshot(upload, StatementImageText.extract(StatementImageText.highContrast(upload.pdf()))));
                } else {
                    throw new IllegalArgumentException(
                            "Only screenshots of MariBank's Transaction History or Maya Wallet's Transactions can be imported.");
                }
            } catch (IllegalArgumentException e) {
                results.add(StatementImportResultDto.notImported(upload.fileName(), Status.FAILED, null, e.getMessage()));
            }
        }
        addScreenshots(mari, Bank.MARIBANK, "MariBank", chosen, ready, results);
        addScreenshots(maya, Bank.MAYA, "Maya Wallet", chosen, ready, results);
    }

    /** Screenshots print no account number or balances. */
    private static void addScreenshots(List<Screenshot> screenshots, Bank bank, String account, Bank chosen,
                                       List<Parsed> ready, List<StatementImportResultDto> results) {
        if (screenshots.isEmpty()) {
            return;
        }
        String name = screenshots.size() == 1 ? screenshots.get(0).upload().fileName()
                : screenshots.size() + " " + account + " screenshots";
        if (chosen != null && chosen != bank) {
            results.add(StatementImportResultDto.notImported(name, Status.FAILED, bank.label,
                    "These are " + account + " screenshots, but " + chosen.label + " was chosen."));
            return;
        }
        List<String> texts = screenshots.stream().map(Screenshot::text).toList();
        LocalDate today = LocalDate.now(ZoneId.of("Asia/Manila"));
        // The same images in any order are the same statement.
        String hashes = sha256(String.join("", screenshots.stream().map(s -> sha256(s.upload().pdf())).sorted().toList())
                .getBytes(StandardCharsets.UTF_8));
        BankStatementParser.Result result;
        if (bank == Bank.MAYA) {
            result = MayaScreenshotParser.parse(texts, screenshots.stream()
                    .map(s -> MayaScreenshotParser.takenOn(s.upload().fileName(), today)).toList());
        } else {
            MariScreenshotParser.Accounts mari = MariScreenshotParser.parse(texts);
            result = mari.savings();
            BankStatementParser.Result card = mari.card();
            if (!card.lines().isEmpty()) {
                ready.add(new Parsed(name, Bank.MARIBANK_CARD, card, null, Bank.MARIBANK_CARD.label,
                        card.periodStart(), card.periodEnd(), hashes, null));
            }
        }
        if (result.lines().isEmpty()) {
            results.add(StatementImportResultDto.notImported(name, Status.FAILED, bank.label,
                    "No transactions were read. " + String.join(" ", result.skipped())));
            return;
        }
        ready.add(new Parsed(name, bank, result, null, account, result.periodStart(), result.periodEnd(), hashes, null));
    }

    private StatementImportResultDto send(Parsed p, String userId, String accountId, boolean replace) {
        String number = p.accountNumber() == null ? "" : p.accountNumber();
        List<AccountDto> accounts = userService.getUserAccounts(UUID.fromString(userId));
        if (accountId == null && number.isEmpty() && !p.bank().card) {
            // No number printed (GCash's transaction history, some Maya Savings statements): use the user's only
            // account of that kind, e.g. their one "GCash…" or "Maya Savings…" account.
            List<String> same = accounts.stream()
                    .filter(a -> "ASSET".equals(a.getType()) && a.getName().startsWith(p.label()))
                    .map(AccountDto::getId).toList();
            if (same.size() == 1) {
                accountId = same.get(0);
            }
        }
        List<AccountDto> mariBankCards = accounts.stream()
                .filter(a -> "CREDIT_CARD".equals(a.getType()) && a.getName().toLowerCase(Locale.ROOT).matches(".*mari(bank|card).*"))
                .toList();
        if (p.bank() == Bank.MARIBANK_CARD && number.isEmpty()) {
            // Card rows from screenshots: no number, and the chosen account is the savings one those screenshots are for.
            String chosen = accountId;
            if (mariBankCards.stream().noneMatch(a -> a.getId().equals(chosen))) {
                if (mariBankCards.size() != 1) {
                    return StatementImportResultDto.notImported(p.fileName(), Status.FAILED, p.bank().label,
                            mariBankCards.isEmpty()
                                    ? "These screenshots show card purchases, but you have no MariBank credit card account. Import the card's e-statement first."
                                    : "These screenshots show card purchases, but you have more than one MariBank credit card. Choose the card and import again.");
                }
                accountId = mariBankCards.get(0).getId();
            }
        }
        FinanceProtos.ImportBankStatementRequest.Builder request = FinanceProtos.ImportBankStatementRequest.newBuilder()
                .setUserId(userId)
                .setAccountId(accountId == null ? "" : accountId)
                .setAccountNumber(number)
                .setAccountName(p.label()
                        + (number.isEmpty() ? "" : " ••" + number.substring(Math.max(0, number.length() - 4))))
                .setAccountType(p.bank().card ? "CREDIT_CARD" : "ASSET")
                // The card bill's deadline, as printed; the engine tracks it until payments cover it.
                .setStatementDate(p.bill() == null ? "" : p.bill().statementDate().toString())
                .setDueDate(p.bill() == null || p.bill().dueDate() == null ? "" : p.bill().dueDate().toString())
                .setTotalDue(p.bill() == null ? "" : p.bill().totalDue().toPlainString())
                .setCreditLimit(p.bill() == null ? "" : amount(p.bill().creditLimit()))
                .setBank(p.bank().name())
                .setPeriodStart(p.start().toString())
                .setPeriodEnd(p.end().toString())
                .setOpeningBalance(amount(p.result().openingBalance()))
                .setClosingBalance(amount(p.result().closingBalance()))
                .setFileSha256(p.sha256())
                .setReplace(replace);
        // A payment naming one of the user's loans goes into it (the engine moves money to an own account named
        // by the category), so its interest and deadlines follow. Without that loan it stays an Outgoing Transfer.
        List<String> loans = accounts.stream()
                .filter(a -> "LIABILITY".equals(a.getType())).map(AccountDto::getName).toList();
        // Likewise a UnionBank or MariBank card payment goes into the card, when there's exactly one it can mean.
        List<String> unionBankCards = accounts.stream()
                .filter(a -> "CREDIT_CARD".equals(a.getType()) && a.getName().toLowerCase(Locale.ROOT).contains("unionbank"))
                .map(AccountDto::getName).toList();
        // And money moved to or from Maya Savings goes into that account, when there's exactly one.
        List<String> mayaSavings = accounts.stream()
                .filter(a -> "ASSET".equals(a.getType())
                        && (a.getName().startsWith("Maya Savings") || a.getName().startsWith("Maya Bank")))
                .map(AccountDto::getName).toList();
        for (Line line : p.result().lines()) {
            String loan = BankStatementParser.loanPaidBy(p.bank(), line);
            String debt = loan != null && loans.contains(loan) ? loan : null;
            if (unionBankCards.size() == 1 && BankStatementParser.paysUnionBankCard(p.bank(), line)) {
                debt = unionBankCards.get(0);
            }
            if (mariBankCards.size() == 1 && BankStatementParser.paysMariBankCard(p.bank(), line)) {
                debt = mariBankCards.get(0).getName();
            }
            if (mayaSavings.size() == 1 && BankStatementParser.movesSavings(p.bank(), line)) {
                debt = mayaSavings.get(0);
            }
            request.addRows(FinanceProtos.StatementRow.newBuilder()
                    .setDate(line.date().toString())
                    .setDescription(line.description())
                    .setAmount(line.amount().toPlainString())
                    .setMoneyOut(line.debit())
                    .setCategory(debt != null ? debt : BankStatementParser.category(p.bank(), line)));
        }

        FinanceProtos.ImportBankStatementResponse response;
        try {
            response = financeEngineStub.importBankStatement(request.build());
        } catch (StatusRuntimeException e) {
            String reason = e.getStatus().getDescription();
            switch (e.getStatus().getCode()) {
                case ALREADY_EXISTS:
                    return StatementImportResultDto.notImported(p.fileName(), Status.ALREADY_IMPORTED, p.bank().label, reason);
                case INVALID_ARGUMENT, NOT_FOUND:
                    return StatementImportResultDto.notImported(p.fileName(), Status.FAILED, p.bank().label, reason);
                default:
                    throw e;
            }
        }

        logger.info("Imported {} rows from {} statement {} ({} skipped, {} duplicates, {} warnings)",
                response.getImported(), p.bank(), response.getStatementId(), p.result().skipped().size(),
                response.getDuplicatesCount(), response.getWarningsCount());

        return new StatementImportResultDto(p.fileName(), Status.IMPORTED, p.bank().label, response.getAccountName(),
                response.getImported(), p.result().skipped(), response.getDuplicatesList(), response.getTransfersList(),
                response.getWarningsList(), null);
    }

    /** "" tells the engine the statement doesn't print this balance. */
    private static String amount(BigDecimal value) {
        return value == null ? "" : value.toPlainString();
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available on the JVM", e);
        }
    }
}
