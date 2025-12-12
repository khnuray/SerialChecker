package com.bankingApplication.banking.controller;

import com.bankingApplication.banking.model.dto.TransactionDTO;
import com.bankingApplication.banking.model.enums.TransactionStatus;
import com.bankingApplication.banking.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/top-up/{accountNumber}")
    public ResponseEntity<TransactionDTO> createTopUpTransaction(
            @PathVariable String accountNumber,
            @RequestParam java.math.BigDecimal amount) {
        return new ResponseEntity<>(
                transactionService.createTopUpTransaction(accountNumber, amount),
                HttpStatus.CREATED);
    }

    @PostMapping("/purchase/{accountNumber}")
    public ResponseEntity<TransactionDTO> createPurchaseTransaction(
            @PathVariable String accountNumber,
            @RequestParam java.math.BigDecimal amount) {
        return new ResponseEntity<>(
                transactionService.createPurchaseTransaction(accountNumber, amount),
                HttpStatus.CREATED);
    }

    @PostMapping("/refund/{accountNumber}")
    public ResponseEntity<TransactionDTO> createRefundTransaction(
            @PathVariable String accountNumber,
            @RequestParam java.math.BigDecimal amount) {
        return new ResponseEntity<>(
                transactionService.createRefundTransaction(accountNumber, amount),
                HttpStatus.CREATED);
    }

    @PutMapping("/{transactionId}/status")
    public ResponseEntity<TransactionDTO> changePaymentStatus(
            @PathVariable Long transactionId,
            @RequestParam TransactionStatus status) {
        return ResponseEntity.ok(transactionService.changeTransactionStatus(transactionId, status));
    }
}