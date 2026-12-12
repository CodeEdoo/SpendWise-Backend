package com.spendwise.spendwise.controller;

import com.spendwise.spendwise.entity.Transaction;
import com.spendwise.spendwise.security.CustomUserDetails;
import com.spendwise.spendwise.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    private Long getCurrentUserId(Authentication authentication) {
        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return userDetails.getId();
    }

    @GetMapping
    public List<Transaction> getAll(Authentication authentication) {
        return transactionService.getAll(getCurrentUserId(authentication));
    }

    @GetMapping("/{id}")
    public Transaction getById(
            @PathVariable Long id,
            Authentication authentication) {

        return transactionService.getById(id, getCurrentUserId(authentication));
    }

    @PostMapping
    public ResponseEntity<Transaction> create(
            @Valid @RequestBody Transaction transaction,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(transactionService.create(transaction, getCurrentUserId(authentication)));
    }

    @PutMapping("/{id}")
    public Transaction update(
            @PathVariable Long id,
            @Valid @RequestBody Transaction transaction,
            Authentication authentication) {

        return transactionService.update(id, transaction, getCurrentUserId(authentication));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id,
            Authentication authentication) {

        transactionService.delete(id, getCurrentUserId(authentication));
        return ResponseEntity.noContent().build();
    }
}