package com.bankingApplication.banking.model.dto;

import com.bankingApplication.banking.model.enums.AccountStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountDTO {
    private Long id;
    private String accountNumber;
    private BigDecimal balance;
    private AccountStatus status;
    private Long customerId;
}