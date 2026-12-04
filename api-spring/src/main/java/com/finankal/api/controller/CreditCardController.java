package com.finankal.api.controller;

import com.finankal.api.security.UserFilter;
import com.finankal.api.dto.*;
import com.finankal.api.service.CreditCardService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/credit-cards")
public class CreditCardController {

    private static final Logger logger = LoggerFactory.getLogger(CreditCardController.class);

    @Autowired
    private CreditCardService creditCardService;

    @PostMapping
    public ResponseEntity<CreateCreditCardResponseDto> createCreditCard(@RequestAttribute(UserFilter.USER_ID) UUID userId, @RequestBody CreateCreditCardRequestDto request) {

        if (!request.isValid()) {
            logger.warn("POST /api/credit-cards - Either accountId or accountName must be provided.");
            return ResponseEntity.badRequest().build();
        }

        logger.info("POST /api/credit-cards - Creating credit card. accountId={}, accountName={}, creditLimit={}", request.getAccountId(), request.getAccountName(), request.getCreditLimit());

        CreateCreditCardResponseDto response = creditCardService.createCreditCard(userId.toString(), request);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/transactions")
    public ResponseEntity<RecordCreditCardTransactionResponseDto> recordTransaction(@RequestAttribute(UserFilter.USER_ID) UUID userId, @RequestBody RecordCreditCardTransactionRequestDto request) {
        logger.info("POST /api/credit-cards/transactions - Recording purchase on card: {}", request.getCardId());
        RecordCreditCardTransactionResponseDto response = creditCardService.recordTransaction(userId.toString(), request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/payment")
    public ResponseEntity<PayCreditCardStatementResponseDto> payStatement(@RequestAttribute(UserFilter.USER_ID) UUID userId, @RequestBody PayCreditCardStatementRequestDto request) {
        logger.info("POST /api/credit-cards/payment - Processing payment for statement: {}", request.getStatementId());
        PayCreditCardStatementResponseDto response = creditCardService.payStatement(userId.toString(), request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/statements/{statementId}")
    public ResponseEntity<CreditCardStatementDto> getStatement(@PathVariable String statementId, @RequestAttribute(UserFilter.USER_ID) UUID userId) {
        logger.info("GET /api/credit-cards/statements/{} - Retrieving statement", statementId);
        CreditCardStatementDto response = creditCardService.getStatement(userId.toString(), statementId);
        return ResponseEntity.ok(response);
    }
}

