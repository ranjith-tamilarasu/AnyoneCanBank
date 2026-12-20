package com.anyonecanbank.controller;

import com.anyonecanbank.dto.ApiDtos.*;
import com.anyonecanbank.model.*;
import com.anyonecanbank.repo.PaymentRepository;
import com.anyonecanbank.security.CurrentUser;
import com.anyonecanbank.service.BankingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final BankingService service;
    private final PaymentRepository repo;
    private final CurrentUser current;

    public PaymentController(BankingService service, PaymentRepository repo, CurrentUser current) {
        this.service = service;
        this.repo = repo;
        this.current = current;
    }

    private PaymentResponse toResponse(Payment payment) {
        BankAccount source = payment.getSourceAccount();
        BankAccount destination = payment.getDestinationAccount();

        PaymentAccountResponse sourceResponse = source == null ? null :
            new PaymentAccountResponse(source.getId(), source.getAccountNumber(),
                source.getAccountType(), source.getBalance(), source.isActive());

        PaymentAccountResponse destinationResponse = destination == null ? null :
            new PaymentAccountResponse(destination.getId(), destination.getAccountNumber(),
                destination.getAccountType(), destination.getBalance(), destination.isActive());

        return new PaymentResponse(
            payment.getId(),
            payment.getReference(),
            sourceResponse,
            destinationResponse,
            payment.getAmount(),
            payment.getDescription(),
            payment.getStatus(),
            payment.getCreatedAt()
        );
    }

    @GetMapping
    @Transactional(readOnly = true)
    public List<PaymentResponse> all(Authentication authentication) {
        AppUser user = current.get(authentication);

        List<Payment> result;
        if (current.isAdmin(user)) {
            result = repo.findAllByOrderByCreatedAtDesc();
        } else if (user.getCustomer() == null) {
            result = List.of();
        } else {
            Long customerId = user.getCustomer().getId();
            result = repo.findBySourceAccountCustomerIdOrDestinationAccountCustomerIdOrderByCreatedAtDesc(
                customerId, customerId
            );
        }

        return result.stream().map(this::toResponse).toList();
    }

    @PostMapping
    @Transactional
    public PaymentResponse transfer(@Valid @RequestBody PaymentRequest request, Authentication authentication) {
        Payment payment = service.transfer(request, current.get(authentication));
        return toResponse(payment);
    }
}
