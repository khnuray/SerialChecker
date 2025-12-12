package com.bankingApplication.banking.service.impl;

import com.bankingApplication.banking.exception.ResourceNotFoundException;
import com.bankingApplication.banking.model.dto.TransactionDTO;
import com.bankingApplication.banking.model.entity.Account;
import com.bankingApplication.banking.model.entity.Transaction;
import com.bankingApplication.banking.model.enums.TransactionStatus;
import com.bankingApplication.banking.model.enums.TransactionType;
import com.bankingApplication.banking.repository.AccountRepository;
import com.bankingApplication.banking.repository.TransactionRepository;
import com.bankingApplication.banking.service.AccountService;
import com.bankingApplication.banking.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final AccountService accountService;

    @Override
    @Transactional
    public TransactionDTO createTopUpTransaction(String accountNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with number: " + accountNumber));

        Transaction transaction = Transaction.builder()
                .type(TransactionType.TOP_UP)
                .amount(amount)
                .status(TransactionStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .account(account)
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        return mapToDTO(savedTransaction);
    }

    @Override
    @Transactional
    public TransactionDTO createPurchaseTransaction(String accountNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with number: " + accountNumber));

        Transaction transaction = Transaction.builder()
                .type(TransactionType.PURCHASE)
                .amount(amount)
                .status(TransactionStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .account(account)
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        return mapToDTO(savedTransaction);
    }

    @Override
    @Transactional
    public TransactionDTO createRefundTransaction(String accountNumber, BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }

        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with number: " + accountNumber));

        Transaction transaction = Transaction.builder()
                .type(TransactionType.REFUND)
                .amount(amount)
                .status(TransactionStatus.PENDING)
                .timestamp(LocalDateTime.now())
                .account(account)
                .build();

        Transaction savedTransaction = transactionRepository.save(transaction);
        return mapToDTO(savedTransaction);
    }

    @Override
    @Transactional
    public TransactionDTO changeTransactionStatus(Long transactionId, TransactionStatus status) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + transactionId));

        if (transaction.getStatus() == status) {
            return mapToDTO(transaction);
        }

        // Process balance changes based on the new status
        if (status == TransactionStatus.SUCCESS && transaction.getStatus() == TransactionStatus.PENDING) {
            processSuccessfulTransaction(transaction);
        } else if (status == TransactionStatus.FAILED && transaction.getStatus() == TransactionStatus.SUCCESS) {
            // Revert a successful transaction that is now marked as failed
            revertTransaction(transaction);
        }

        transaction.setStatus(status);
        Transaction updatedTransaction = transactionRepository.save(transaction);
        return mapToDTO(updatedTransaction);
    }

    private void processSuccessfulTransaction(Transaction transaction) {
        Account account = transaction.getAccount();

        if (transaction.getType() == TransactionType.TOP_UP) {
            accountService.increaseAccountBalance(account.getAccountNumber(), transaction.getAmount());
        } else if (transaction.getType() == TransactionType.PURCHASE) {
            accountService.decreaseAccountBalance(account.getAccountNumber(), transaction.getAmount());
        } else if (transaction.getType() == TransactionType.REFUND) {
            accountService.increaseAccountBalance(account.getAccountNumber(), transaction.getAmount());
        }
    }

    private void revertTransaction(Transaction transaction) {
        Account account = transaction.getAccount();

        if (transaction.getType() == TransactionType.TOP_UP) {
            accountService.decreaseAccountBalance(account.getAccountNumber(), transaction.getAmount());
        } else if (transaction.getType() == TransactionType.PURCHASE) {
            accountService.increaseAccountBalance(account.getAccountNumber(), transaction.getAmount());
        } else if (transaction.getType() == TransactionType.REFUND) {
            accountService.decreaseAccountBalance(account.getAccountNumber(), transaction.getAmount());
        }
    }

    private TransactionDTO mapToDTO(Transaction transaction) {
        return TransactionDTO.builder()
                .id(transaction.getId())
                .type(transaction.getType().name())
                .amount(transaction.getAmount())
                .status(transaction.getStatus().name())
                .timestamp(transaction.getTimestamp())
                .accountNumber(transaction.getAccount().getAccountNumber())
                .build();
    }
}