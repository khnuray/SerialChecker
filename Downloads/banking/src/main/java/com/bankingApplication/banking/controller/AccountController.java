package com.bankingApplication.banking.controller;


import com.bankingApplication.banking.model.dto.AccountDTO;
import com.bankingApplication.banking.model.dto.CreateAccountRequest;
import com.bankingApplication.banking.service.AccountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


import java.math.BigDecimal;
import java.util.List;


@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    @PostMapping("/customer/{customerId}")
    public ResponseEntity<AccountDTO> createAccount(
            @PathVariable Long customerId,
            @Valid @RequestBody CreateAccountRequest createAccountRequest) {
        return new ResponseEntity<>(accountService.createAccount(customerId, createAccountRequest), HttpStatus.CREATED);
    }

    @GetMapping("/customer/{customerId}/active")
    public ResponseEntity<List<AccountDTO>> getActiveAccountsByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(accountService.getActiveAccountsByCustomerId(customerId));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AccountDTO>> getAccountsByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(accountService.getAccountsByCustomerId(customerId));
    }

    @PutMapping("/{accountNumber}/increase-balance")
    public ResponseEntity<AccountDTO> increaseAccountBalance(
            @PathVariable String accountNumber,
            @RequestParam @DecimalMin(value = "0.01", message = "Amount must be greater than 0") BigDecimal amount) {
        return ResponseEntity.ok(accountService.increaseAccountBalance(accountNumber, amount));
    }

    @PutMapping("/{accountNumber}/decrease-balance")
    public ResponseEntity<AccountDTO> decreaseAccountBalance(
            @PathVariable String accountNumber,
            @RequestParam @DecimalMin(value = "0.01", message = "Amount must be greater than 0") BigDecimal amount) {
        return ResponseEntity.ok(accountService.decreaseAccountBalance(accountNumber, amount));
    }

    @DeleteMapping("/{accountNumber}")
    public ResponseEntity<Void> deleteAccount(@PathVariable String accountNumber) {
        accountService.deleteAccount(accountNumber);
        return ResponseEntity.noContent().build();
    }
}
