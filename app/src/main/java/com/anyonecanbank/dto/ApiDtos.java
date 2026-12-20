package com.anyonecanbank.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;

public class ApiDtos {
    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}
    public record LoginResponse(String token, String tokenType, String username, String role, String displayName) {}

    public record CustomerRequest(
        @NotBlank @Size(max=80) String firstName,
        @NotBlank @Size(max=80) String lastName,
        @NotBlank @Email String email,
        @Size(max=30) String phone,
        boolean createLogin,
        @Size(max=60) String loginUsername,
        @Size(min=12,max=100) String temporaryPassword
    ) {}

    public record CustomerUpdate(
        @NotBlank @Size(max=80) String firstName,
        @NotBlank @Size(max=80) String lastName,
        @NotBlank @Email String email,
        @Size(max=30) String phone
    ) {}

    public record AccountRequest(
        @NotBlank @Size(max=24) String accountNumber,
        @NotNull com.anyonecanbank.model.AccountType accountType,
        @NotNull @DecimalMin("0.00") BigDecimal openingBalance,
        @NotNull Long customerId
    ) {}

    public record AccountUpdate(
        @NotNull com.anyonecanbank.model.AccountType accountType,
        boolean active
    ) {}

    public record AccountCustomerResponse(Long id, String firstName, String lastName) {}

    public record AccountResponse(
        Long id,
        String accountNumber,
        com.anyonecanbank.model.AccountType accountType,
        BigDecimal balance,
        AccountCustomerResponse customer,
        boolean active,
        Instant createdAt
    ) {}

    public record PaymentRequest(
        @NotNull Long sourceAccountId,
        @NotNull Long destinationAccountId,
        @NotNull @DecimalMin("0.01") @Digits(integer=17,fraction=2) BigDecimal amount,
        @Size(max=200) String description
    ) {}

    public record UserRequest(
        @NotBlank @Size(min=4,max=60) String username,
        @NotBlank @Size(min=12,max=100) String password,
        @NotNull Long customerId
    ) {}

    public record PasswordChange(@NotBlank String currentPassword, @NotBlank @Size(min=12,max=100) String newPassword) {}

    // API-safe nested account summary. Does not expose JPA entities or lazy proxies.
    public record PaymentAccountResponse(
        Long id,
        String accountNumber,
        com.anyonecanbank.model.AccountType accountType,
        BigDecimal balance,
        boolean active
    ) {}

    public record PaymentResponse(
        Long id,
        String reference,
        PaymentAccountResponse sourceAccount,
        PaymentAccountResponse destinationAccount,
        BigDecimal amount,
        String description,
        com.anyonecanbank.model.PaymentStatus status,
        Instant createdAt
    ) {}

    public record LedgerAccountResponse(Long id, String accountNumber) {}

    public record LedgerEntryResponse(
        Long id,
        LedgerAccountResponse account,
        String entryType,
        BigDecimal amount,
        Instant createdAt
    ) {}
}
