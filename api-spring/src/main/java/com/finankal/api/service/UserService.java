package com.finankal.api.service;

import com.finankal.api.dto.AccountDto;
import com.finankal.api.dto.CreateInstallmentsRequestDto;
import com.finankal.api.dto.CreditCardTermsDto;
import com.finankal.api.dto.LoanDetailsDto;
import com.finankal.api.dto.MoneyFlowDto;
import com.finankal.api.dto.PayableDto;
import com.finankal.api.dto.ProfileDto;
import com.finankal.api.dto.RecentTransactionDto;
import com.finankal.api.dto.TransactionDto;
import com.finankal.api.dto.TransactionPageDto;
import com.finankal.api.finance.FinanceEngineGrpc;
import com.finankal.api.finance.FinanceProtos;
import com.finankal.api.mapper.AccountMapper;
import com.finankal.api.mapper.TransactionMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    @Autowired
    private FinanceEngineGrpc.FinanceEngineBlockingStub financeEngineStub;

    @Autowired
    private AccountMapper accountMapper;
    @Autowired
    private TransactionMapper transactionMapper;

    public ProfileDto getProfile(UUID userId) {
        var p = financeEngineStub.getProfile(FinanceProtos.GetProfileRequest.newBuilder().setUserId(userId.toString()).build());
        return new ProfileDto(userId, p.getName(), p.getEmail(), p.getStatementName());
    }

    public void setStatementName(UUID userId, String name) {
        financeEngineStub.setStatementName(FinanceProtos.SetStatementNameRequest.newBuilder()
                .setUserId(userId.toString()).setStatementName(name == null ? "" : name).build());
    }

    public byte[] exportData(UUID userId) {
        return financeEngineStub.exportUserData(FinanceProtos.ExportUserDataRequest.newBuilder()
                .setUserId(userId.toString()).build()).getJson().toByteArray();
    }

    public void deleteUser(UUID userId) {
        financeEngineStub.deleteUser(FinanceProtos.DeleteUserRequest.newBuilder().setUserId(userId.toString()).build());
    }

    /** Deletes all of the user's transactions, keeping accounts. Returns how many were deleted. */
    public long clearUserTransactions(UUID userId) {
        FinanceProtos.ClearUserTransactionsRequest request =
                FinanceProtos.ClearUserTransactionsRequest.newBuilder()
                        .setUserId(userId.toString())
                        .build();

        return financeEngineStub.clearUserTransactions(request).getDeletedTransactions();
    }

    /** Money moved between the user's accounts, largest first. from / to are inclusive days, null = no limit. */
    public List<MoneyFlowDto> getMoneyFlows(UUID userId, LocalDate from, LocalDate to) {
        FinanceProtos.GetMoneyFlowsRequest request = FinanceProtos.GetMoneyFlowsRequest.newBuilder()
                .setUserId(userId.toString())
                .setFrom(from == null ? "" : from.toString())
                .setTo(to == null ? "" : to.toString())
                .build();
        return financeEngineStub.getMoneyFlows(request).getFlowsList().stream()
                .map(f -> new MoneyFlowDto(f.getFromAccountId(), f.getToAccountId(), new BigDecimal(f.getAmount()), f.getTransactions()))
                .toList();
    }

    /** Unpaid loan and card installments, soonest first. */
    public List<PayableDto> getPayables(UUID userId) {
        FinanceProtos.GetPayablesRequest request = FinanceProtos.GetPayablesRequest.newBuilder()
                .setUserId(userId.toString())
                .build();
        return financeEngineStub.getPayables(request).getPayablesList().stream()
                .map(p -> new PayableDto(p.getName(), p.getAccountId(), p.getAccountName(), p.getDueDate(), p.getScheduledDate(),
                        new BigDecimal(p.getAmount()),
                        p.getInstallmentNumber() == 0 ? null : p.getInstallmentNumber(),
                        p.getInstallments() == 0 ? null : p.getInstallments(),
                        p.getSourceAccountId().isBlank() ? null : p.getSourceAccountId(),
                        p.getScheduleId().isBlank() ? null : p.getScheduleId(),
                        p.getOccurrenceId().isBlank() ? null : p.getOccurrenceId(),
                        p.getPaikotCardId().isBlank() ? null : new PayableDto.Paikot(p.getPaikotCardId(), p.getPaikotCardName(),
                                p.getPaikotPayFrom(), p.getPaikotPayBy(), p.getPaikotDueDate(), new BigDecimal(p.getPaikotFee())),
                        p.getPrincipal().isBlank() ? null : new BigDecimal(p.getPrincipal()),
                        p.getMonthlyRatePercent().isBlank() ? null : new BigDecimal(p.getMonthlyRatePercent()),
                        p.getOnBill()))
                .toList();
    }

    public void setPaikotLink(UUID userId, UUID accountId, PayableDto.Link link) {
        var request = FinanceProtos.SetPaikotLinkRequest.newBuilder()
                .setUserId(userId.toString()).setAccountId(accountId.toString())
                .setCardId(link.cardId() == null ? "" : link.cardId())
                .setFeePercent(link.feePercent() == null ? "" : link.feePercent().toPlainString())
                .build();
        financeEngineStub.setPaikotLink(request);
    }

    /** Records a loan's repayment schedule and returns its id. */
    public String createInstallments(UUID userId, CreateInstallmentsRequestDto dto) {
        FinanceProtos.CreateInstallmentsRequest.Builder request = FinanceProtos.CreateInstallmentsRequest.newBuilder()
                .setUserId(userId.toString())
                .setName(dto.name() == null ? "" : dto.name())
                .setSourceAccountId(dto.sourceAccountId() == null ? "" : dto.sourceAccountId())
                .setAccountId(dto.accountId() == null ? "" : dto.accountId());
        if (dto.installments() != null) {
            for (CreateInstallmentsRequestDto.Installment i : dto.installments()) {
                request.addInstallments(FinanceProtos.Installment.newBuilder()
                        .setDueDate(i.dueDate() == null ? "" : i.dueDate())
                        .setAmount(i.amount() == null ? "" : i.amount().toPlainString()));
            }
        }
        return financeEngineStub.createInstallments(request.build()).getScheduleId();
    }

    public void updateInstallments(UUID userId, UUID scheduleId, CreateInstallmentsRequestDto dto) {
        FinanceProtos.UpdateInstallmentsRequest.Builder b = FinanceProtos.UpdateInstallmentsRequest.newBuilder()
                .setUserId(userId.toString()).setScheduleId(scheduleId.toString())
                .setName(dto.name() == null ? "" : dto.name())
                .setSourceAccountId(dto.sourceAccountId() == null ? "" : dto.sourceAccountId())
                .setFirstInstallmentNumber(dto.firstInstallmentNumber())
                .setMonthlyRatePercent(dto.monthlyRatePercent() == null ? "" : dto.monthlyRatePercent().toPlainString());
        if (dto.installments() != null) for (var i : dto.installments()) b.addInstallments(FinanceProtos.Installment.newBuilder()
                .setDueDate(i.dueDate() == null ? "" : i.dueDate()).setAmount(i.amount() == null ? "" : i.amount().toPlainString()));
        financeEngineStub.updateInstallments(b.build());
    }

    public void deleteInstallments(UUID userId, UUID scheduleId) {
        financeEngineStub.deleteInstallments(FinanceProtos.DeleteInstallmentsRequest.newBuilder().setUserId(userId.toString()).setScheduleId(scheduleId.toString()).build());
    }

    public void payInstallment(UUID userId, UUID occurrenceId, UUID transactionId) {
        var request = FinanceProtos.PayInstallmentRequest.newBuilder().setUserId(userId.toString()).setOccurrenceId(occurrenceId.toString());
        if (transactionId != null) request.setTransactionId(transactionId.toString());
        financeEngineStub.payInstallment(request.build());
    }

    public LoanDetailsDto getLoan(UUID userId, UUID accountId) {
        FinanceProtos.LoanDetails d = financeEngineStub.getLoan(FinanceProtos.GetLoanRequest.newBuilder().setUserId(userId.toString()).setAccountId(accountId.toString()).build());
        return new LoanDetailsDto(d.getAccountId(),d.getName(),d.getBookedOn(),new BigDecimal(d.getDailyRate()),d.getPrincipalOn(),new BigDecimal(d.getPrincipal()),new BigDecimal(d.getPrincipalLeft()),new BigDecimal(d.getScheduledLeft()));
    }

    public void updateLoan(UUID userId, LoanDetailsDto dto) {
        var d=FinanceProtos.LoanDetails.newBuilder().setAccountId(dto.accountId()).setName(dto.name())
                .setBookedOn(dto.bookedOn()).setDailyRate(dto.dailyRate().toPlainString())
                .setPrincipalOn(dto.principalOn()).setPrincipal(dto.principal().toPlainString()).build();
        financeEngineStub.updateLoan(FinanceProtos.UpdateLoanRequest.newBuilder().setUserId(userId.toString()).setLoan(d).build());
    }

    public void deleteLoan(UUID userId, UUID accountId) {
        financeEngineStub.deleteLoan(FinanceProtos.DeleteLoanRequest.newBuilder().setUserId(userId.toString()).setAccountId(accountId.toString()).build());
    }

    public void updateCreditCard(UUID userId, UUID accountId, CreditCardTermsDto dto) {
        if (dto.creditLimit() == null || dto.dueRule() == null || dto.statementShift() == null) throw new IllegalArgumentException("Card details are incomplete");
        financeEngineStub.updateCreditCard(FinanceProtos.UpdateCreditCardRequest.newBuilder()
                .setUserId(userId.toString()).setAccountId(accountId.toString())
                .setCreditLimit(dto.creditLimit().toPlainString()).setBillingDay(dto.billingDay())
                .setPaymentDueDays(dto.paymentDueDays()).setDueRule(dto.dueRule()).setStatementShift(dto.statementShift()).build());
    }

    public BigDecimal getUserTotalCredit(String userId) {
        FinanceProtos.GetUserTotalRequest request = FinanceProtos.GetUserTotalRequest.newBuilder()
                .setUserId(userId)
                .build();
        FinanceProtos.GetUserTotalResponse response = financeEngineStub.getUserTotalCredit(request);
        return new BigDecimal(response.getTotalCredit());
    }

    public BigDecimal getUserTotalDebit(String userId) {
        FinanceProtos.GetUserTotalRequest request = FinanceProtos.GetUserTotalRequest.newBuilder()
                .setUserId(userId)
                .build();
        FinanceProtos.GetUserTotalResponse response = financeEngineStub.getUserTotalDebit(request);
        return new BigDecimal(response.getTotalDebit());
    }

    public BigDecimal getUserNetWorth(String userId) {
        FinanceProtos.GetUserTotalRequest request = FinanceProtos.GetUserTotalRequest.newBuilder()
                .setUserId(userId)
                .build();
        FinanceProtos.GetUserTotalResponse response = financeEngineStub.getUserNetWorth(request);
        return new BigDecimal(response.getTotalBalance());
    }

    public List<AccountDto> getUserAccounts(UUID userId) {

        var request = FinanceProtos.GetUserAccountsRequest.newBuilder()
                .setUserId(userId.toString())
                .build();

        var response = financeEngineStub.getUserAccounts(request);

        return response.getAccountsList()
                .stream()
                .map(accountMapper::toDto)
                .toList();
    }

    public List<RecentTransactionDto> getRecentTransactions(
            UUID userId,
            int limit
    ) {

        var request =
                FinanceProtos.GetRecentTransactionsRequest.newBuilder()
                        .setUserId(userId.toString())
                        .setLimit(limit)
                        .build();

        var response =
                financeEngineStub.getRecentTransactions(request);

        return response.getTransactionsList()
                .stream()
                .map(transaction ->
                        new RecentTransactionDto(
                                UUID.fromString(transaction.getId()),
                                transaction.getDescription(),
                                new BigDecimal(transaction.getAmount()),
                                transaction.getDirection(),
                                transaction.getAccountName(),
                                OffsetDateTime.parse(transaction.getCreatedAt())
                        )
                )
                .toList();
    }

    /**
     * Get all transactions for a user.
     */
    public TransactionPageDto getUserTransactions(
            UUID userId,
            int limit,
            int offset
    ) {

        FinanceProtos.GetUserTransactionsRequest request =
                FinanceProtos.GetUserTransactionsRequest.newBuilder()
                        .setUserId(userId.toString())
                        .setLimit(limit)
                        .setOffset(offset)
                        .build();

        FinanceProtos.GetUserTransactionsResponse response =
                financeEngineStub.getUserTransactions(request);

        TransactionPageDto dto = new TransactionPageDto();

        dto.setTransactions(
                response.getTransactionsList()
                        .stream()
                        .map(transactionMapper::toDto)
                        .toList()
        );

        dto.setTotal(response.getTotal());
        dto.setLimit(limit);
        dto.setOffset(offset);

        return dto;
    }
}
