package com.anyonecanbank.controller;

import com.anyonecanbank.dto.ApiDtos.AccountCustomerResponse;
import com.anyonecanbank.dto.ApiDtos.AccountResponse;
import com.anyonecanbank.model.*;
import com.anyonecanbank.repo.*;
import com.anyonecanbank.security.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    private final CustomerRepository customers;
    private final AccountRepository accounts;
    private final PaymentRepository payments;
    private final CurrentUser current;

    public DashboardController(CustomerRepository customers, AccountRepository accounts,
                               PaymentRepository payments, CurrentUser current) {
        this.customers = customers;
        this.accounts = accounts;
        this.payments = payments;
        this.current = current;
    }

    @GetMapping
    @Transactional(readOnly = true)
    public Map<String, Object> summary(Authentication authentication) {
        AppUser user = current.get(authentication);
        boolean admin = current.isAdmin(user);

        List<BankAccount> accountEntities;
        if (admin) {
            accountEntities = accounts.findAll();
        } else if (user.getCustomer() == null) {
            accountEntities = List.of();
        } else {
            accountEntities = accounts.findByCustomerId(user.getCustomer().getId());
        }

        List<AccountResponse> accountResponses = accountEntities.stream().map(account -> {
            Customer customer = account.getCustomer();
            AccountCustomerResponse customerResponse = customer == null ? null :
                new AccountCustomerResponse(customer.getId(), customer.getFirstName(), customer.getLastName());

            return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getAccountType(),
                account.getBalance(),
                customerResponse,
                account.isActive(),
                account.getCreatedAt()
            );
        }).toList();

        BigDecimal totalBalance = accountEntities.stream()
            .map(BankAccount::getBalance)
            .filter(balance -> balance != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        long paymentCount;
        if (admin) {
            paymentCount = payments.count();
        } else if (user.getCustomer() == null) {
            paymentCount = 0;
        } else {
            Long customerId = user.getCustomer().getId();
            paymentCount = payments
                .findBySourceAccountCustomerIdOrDestinationAccountCustomerIdOrderByCreatedAtDesc(customerId, customerId)
                .size();
        }

        return Map.of(
            "customerCount", admin ? customers.count() : (user.getCustomer() == null ? 0 : 1),
            "accountCount", accountResponses.size(),
            "totalBalance", totalBalance,
            "paymentCount", paymentCount,
            "accounts", accountResponses
        );
    }
}
