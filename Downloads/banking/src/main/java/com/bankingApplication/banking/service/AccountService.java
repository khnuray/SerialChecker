package com.bankingApplication.banking.service;

import com.bankingApplication.banking.model.dto.AccountDTO;
import com.bankingApplication.banking.model.dto.CreateAccountRequest;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {
    AccountDTO createAccount(Long customerId, CreateAccountRequest request);
    List<AccountDTO> getActiveAccountsByCustomerId(Long customerId);
    List<AccountDTO> getAccountsByCustomerId(Long customerId);
    AccountDTO increaseAccountBalance(String accountNumber, BigDecimal amount);
    AccountDTO decreaseAccountBalance(String accountNumber, BigDecimal amount);
    void deleteAccount(String accountNumber);
}