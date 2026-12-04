package com.finankal.api.controller;

import com.finankal.api.dto.AccountDto;
import com.finankal.api.dto.CreateInstallmentsRequestDto;
import com.finankal.api.dto.CreditCardTermsDto;
import com.finankal.api.dto.LoanDetailsDto;
import com.finankal.api.dto.MoneyFlowDto;
import com.finankal.api.dto.PayableDto;
import com.finankal.api.dto.RecentTransactionDto;
import com.finankal.api.dto.TransactionDto;
import com.finankal.api.dto.TransactionPageDto;
import com.finankal.api.dto.ProfileDto;
import com.finankal.api.security.Auth0Admin;
import com.finankal.api.security.UserDirectory;
import com.finankal.api.security.UserFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import com.finankal.api.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/me")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private UserDirectory directory;
    @Autowired
    private Auth0Admin auth0Admin;

    /** GET /api/me: the signed-in user's id and profile. */
    @GetMapping
    public ProfileDto me(@RequestAttribute(UserFilter.USER_ID) UUID userId) {
        return userService.getProfile(userId);
    }

    public record StatementNameRequest(String statementName) {}

    @PutMapping("/statement-name")
    public ResponseEntity<Void> setStatementName(@RequestAttribute(UserFilter.USER_ID) UUID userId,
                                                 @RequestBody StatementNameRequest body) {
        userService.setStatementName(userId, body.statementName());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(@RequestAttribute(UserFilter.USER_ID) UUID userId) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"finankal-export.json\"")
                .body(userService.exportData(userId));
    }

    /** Engine first, then Auth0; an Auth0 failure is logged but the data is already gone, so the answer is still 204. */
    @DeleteMapping
    public ResponseEntity<Void> deleteAccount(@RequestAttribute(UserFilter.USER_ID) UUID userId,
                                              @AuthenticationPrincipal Jwt jwt) {
        userService.deleteUser(userId);
        try {
            auth0Admin.deleteUser(jwt.getSubject());
        } catch (RuntimeException e) {
            logger.error("Deleted user {} but could not remove them from Auth0: {}", userId, e.getMessage());
        }
        directory.evict(jwt.getSubject());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<AccountDto>> getUserAccounts(
            @RequestAttribute(UserFilter.USER_ID) UUID userId
    ) {
        return ResponseEntity.ok(
                userService.getUserAccounts(userId)
        );
    }

    @GetMapping("/total-credit")
    public ResponseEntity<BigDecimal> getUserTotalCredit(@RequestAttribute(UserFilter.USER_ID) UUID userId) {
        logger.info("Fetching total credit for user: {}", userId);
        BigDecimal total = userService.getUserTotalCredit(userId.toString());
        logger.info("Successfully fetched total credit for user: {} - Total: {}", userId, total);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/total-debit")
    public ResponseEntity<BigDecimal> getUserTotalDebit(@RequestAttribute(UserFilter.USER_ID) UUID userId) {
        logger.info("Fetching total debit for user: {}", userId);
        BigDecimal total = userService.getUserTotalDebit(userId.toString());
        logger.info("Successfully fetched total debit for user: {} - Total: {}", userId, total);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/net-worth")
    public ResponseEntity<BigDecimal> getUserNetWorth(@RequestAttribute(UserFilter.USER_ID) UUID userId) {
        logger.info("Fetching net worth for user: {}", userId);
        BigDecimal total = userService.getUserNetWorth(userId.toString());
        logger.info("Successfully fetched net worth for user: {} - Total: {}", userId, total);
        return ResponseEntity.ok(total);
    }

    @GetMapping("/transactions/recent")
    public List<RecentTransactionDto> getRecentTransactions(
            @RequestAttribute(UserFilter.USER_ID) UUID userId,
            @RequestParam(defaultValue = "5") int limit
    ) {

        int safeLimit = Math.clamp(limit, 1, 20);

        return userService.getRecentTransactions(
                userId,
                safeLimit
        );
    }

    @GetMapping("/transactions")
    public ResponseEntity<TransactionPageDto> getUserTransactions(
            @RequestAttribute(UserFilter.USER_ID) UUID userId,
            @RequestParam(defaultValue = "20") int limit,
            @RequestParam(defaultValue = "0") int offset
    ) {

        limit = Math.clamp(limit, 1, 100);
        offset = Math.max(offset, 0);

        logger.info(
                "Getting transactions for user: {} limit={} offset={}",
                userId,
                limit,
                offset
        );

        return ResponseEntity.ok(
                userService.getUserTransactions(
                        userId,
                        limit,
                        offset
                )
        );
    }

    /**
     * Delete all of the user's transactions. Accounts are kept and their balances return to zero.
     *
     * DELETE /api/me/transactions
     */
    @DeleteMapping("/transactions")
    public ResponseEntity<Map<String, Long>> clearUserTransactions(@RequestAttribute(UserFilter.USER_ID) UUID userId) {
        long deleted = userService.clearUserTransactions(userId);

        logger.warn("Cleared {} transactions for user: {}", deleted, userId);

        return ResponseEntity.ok(Map.of("deletedTransactions", deleted));
    }

    /** GET /api/me/payables: unpaid loan and card installments, soonest first. */
    @GetMapping("/payables")
    public ResponseEntity<List<PayableDto>> getPayables(@RequestAttribute(UserFilter.USER_ID) UUID userId) {
        return ResponseEntity.ok(userService.getPayables(userId));
    }

    /** POST /api/me/payables: adds a loan's installments; they then show up in GET payables. */
    @PostMapping("/payables")
    public ResponseEntity<Map<String, String>> createInstallments(
            @RequestAttribute(UserFilter.USER_ID) UUID userId,
            @RequestBody CreateInstallmentsRequestDto request
    ) {
        String scheduleId = userService.createInstallments(userId, request);
        logger.info("Added {} installments for user {} (schedule {})",
                request.installments() == null ? 0 : request.installments().size(), userId, scheduleId);
        return ResponseEntity.status(201).body(Map.of("scheduleId", scheduleId));
    }

    /** PUT /api/me/paikot/{accountId}: the card that can pay this account's dues (forecast only). */
    @PutMapping("/paikot/{accountId}")
    public ResponseEntity<Void> setPaikotLink(@RequestAttribute(UserFilter.USER_ID) UUID userId, @PathVariable UUID accountId, @RequestBody PayableDto.Link link) {
        userService.setPaikotLink(userId, accountId, link);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/payables/{scheduleId}")
    public ResponseEntity<Void> updateInstallments(@RequestAttribute(UserFilter.USER_ID) UUID userId, @PathVariable UUID scheduleId, @RequestBody CreateInstallmentsRequestDto request) {
        userService.updateInstallments(userId,scheduleId,request); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/payables/{scheduleId}")
    public ResponseEntity<Void> deleteInstallments(@RequestAttribute(UserFilter.USER_ID) UUID userId,@PathVariable UUID scheduleId) {
        userService.deleteInstallments(userId,scheduleId); return ResponseEntity.noContent().build();
    }

    @PostMapping("/payables/occurrences/{occurrenceId}/pay")
    public ResponseEntity<Void> payInstallment(@RequestAttribute(UserFilter.USER_ID) UUID userId,@PathVariable UUID occurrenceId,@RequestParam(required=false) UUID transactionId) {
        userService.payInstallment(userId,occurrenceId,transactionId); return ResponseEntity.noContent().build();
    }

    @GetMapping("/loans/{accountId}")
    public ResponseEntity<LoanDetailsDto> getLoan(@RequestAttribute(UserFilter.USER_ID) UUID userId,@PathVariable UUID accountId) {
        return ResponseEntity.ok(userService.getLoan(userId,accountId));
    }

    @PutMapping("/loans/{accountId}")
    public ResponseEntity<Void> updateLoan(@RequestAttribute(UserFilter.USER_ID) UUID userId,@PathVariable UUID accountId,@RequestBody LoanDetailsDto request) {
        if (!accountId.toString().equals(request.accountId())) throw new IllegalArgumentException("Loan account does not match URL");
        userService.updateLoan(userId,request); return ResponseEntity.noContent().build();
    }

    @PutMapping("/credit-cards/{accountId}")
    public ResponseEntity<Void> updateCreditCard(@RequestAttribute(UserFilter.USER_ID) UUID userId,@PathVariable UUID accountId,@RequestBody CreditCardTermsDto request) {
        userService.updateCreditCard(userId,accountId,request); return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/loans/{accountId}")
    public ResponseEntity<Void> deleteLoan(@RequestAttribute(UserFilter.USER_ID) UUID userId,@PathVariable UUID accountId) {
        userService.deleteLoan(userId,accountId); return ResponseEntity.noContent().build();
    }

    /** GET /api/me/money-flows?from=yyyy-MM-dd&to=yyyy-MM-dd (both optional, inclusive). */
    @GetMapping("/money-flows")
    public ResponseEntity<List<MoneyFlowDto>> getMoneyFlows(
            @RequestAttribute(UserFilter.USER_ID) UUID userId,
            @RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to
    ) {
        return ResponseEntity.ok(userService.getMoneyFlows(userId, from, to));
    }
}
