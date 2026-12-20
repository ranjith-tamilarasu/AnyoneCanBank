package com.anyonecanbank.controller;

import com.anyonecanbank.dto.ApiDtos.LedgerAccountResponse;
import com.anyonecanbank.dto.ApiDtos.LedgerEntryResponse;
import com.anyonecanbank.model.*;
import com.anyonecanbank.repo.LedgerRepository;
import com.anyonecanbank.security.CurrentUser;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {
    private final LedgerRepository ledger;
    private final CurrentUser current;

    public TransactionController(LedgerRepository ledger, CurrentUser current) {
        this.ledger = ledger;
        this.current = current;
    }

    private LedgerEntryResponse toResponse(LedgerEntry entry) {
        BankAccount account = entry.getAccount();
        LedgerAccountResponse accountResponse = account == null ? null :
            new LedgerAccountResponse(account.getId(), account.getAccountNumber());

        return new LedgerEntryResponse(
            entry.getId(),
            accountResponse,
            entry.getEntryType(),
            entry.getAmount(),
            entry.getCreatedAt()
        );
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> all(Authentication authentication) {
        AppUser user = current.get(authentication);
        if (!current.isAdmin(user)) {
            return List.of();
        }
        return ledger.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/mine")
    @Transactional(readOnly = true)
    public List<LedgerEntryResponse> mine(Authentication authentication) {
        AppUser user = current.get(authentication);
        if (user.getCustomer() == null) return List.of();

        return ledger.findByAccountCustomerIdOrderByCreatedAtDesc(user.getCustomer().getId())
            .stream().map(this::toResponse).toList();
    }
}
