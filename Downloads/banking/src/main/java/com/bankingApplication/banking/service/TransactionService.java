package com.bankingApplication.banking.service;

import com.bankingApplication.banking.model.dto.TransactionDTO;
import com.bankingApplication.banking.model.enums.TransactionStatus;

import java.math.BigDecimal;

public interface TransactionService {
    TransactionDTO createTopUpTransaction(String accountNumber, BigDecimal amount);
    TransactionDTO createPurchaseTransaction(String accountNumber, BigDecimal amount);
    TransactionDTO createRefundTransaction(String accountNumber, BigDecimal amount);
    TransactionDTO changeTransactionStatus(Long transactionId, TransactionStatus status);
}