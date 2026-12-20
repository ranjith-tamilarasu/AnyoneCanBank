package com.anyonecanbank.controller;

import com.anyonecanbank.dto.ApiDtos.*;
import com.anyonecanbank.model.*;
import com.anyonecanbank.repo.AccountRepository;
import com.anyonecanbank.security.CurrentUser;
import com.anyonecanbank.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {
    private final AccountRepository repo;
    private final BankingService service;
    private final CurrentUser current;

    public AccountController(AccountRepository repo, BankingService service, CurrentUser current) {
        this.repo = repo;
        this.service = service;
        this.current = current;
    }

    private AccountResponse toResponse(BankAccount account) {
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
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<AccountResponse> all() {
        return repo.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/mine")
    @Transactional(readOnly = true)
    public List<AccountResponse> mine(Authentication authentication) {
        AppUser user = current.get(authentication);
        if (user.getCustomer() == null) return List.of();
        return repo.findByCustomerId(user.getCustomer().getId()).stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    public AccountResponse one(@PathVariable Long id) {
        BankAccount account = repo.findById(id).orElseThrow();
        return toResponse(account);
    }

    @PostMapping
    @Transactional
    public AccountResponse create(@Valid @RequestBody AccountRequest request, Authentication authentication) {
        BankAccount account = service.createAccount(request, authentication.getName());
        return toResponse(account);
    }

    @PutMapping("/{id}")
    @Transactional
    public AccountResponse update(@PathVariable Long id, @Valid @RequestBody AccountUpdate request, Authentication authentication) {
        BankAccount account = service.updateAccount(id, request, authentication.getName());
        return toResponse(account);
    }

    @DeleteMapping("/{id}")
    public void close(@PathVariable Long id, Authentication authentication) {
        service.deleteAccount(id, authentication.getName());
    }
}
