package com.example.corebanking.controller;

import com.example.corebanking.domain.TransactionType;
import com.example.corebanking.dto.*;
import com.example.corebanking.service.AccountService;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.LocalDate;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService service;

    public AccountController(AccountService service) { this.service = service; }

    @PostMapping
    public ResponseEntity<AccountResponse> open(@Valid @RequestBody CreateAccountRequest req) {
        AccountResponse created = service.open(req);
        return ResponseEntity.created(URI.create("/api/accounts/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public AccountResponse get(@PathVariable Long id) { return service.get(id); }

    @GetMapping("/{id}/balance")
    public BalanceResponse balance(@PathVariable Long id) { return service.balance(id); }

    @PostMapping("/{id}/deposits")
    public ResponseEntity<TransactionResponse> deposit(@PathVariable Long id, @Valid @RequestBody AmountRequest req) {
        return ResponseEntity.status(201).body(service.deposit(id, req));
    }

    @PostMapping("/{id}/withdrawals")
    public ResponseEntity<TransactionResponse> withdraw(@PathVariable Long id, @Valid @RequestBody AmountRequest req) {
        return ResponseEntity.status(201).body(service.withdraw(id, req));
    }

    @PostMapping("/{id}/transfers")
    public ResponseEntity<TransactionResponse> transfer(@PathVariable Long id, @Valid @RequestBody TransferRequest req) {
        return ResponseEntity.status(201).body(service.transfer(id, req));
    }

    @GetMapping("/{id}/statement")
    public PageResponse<TransactionResponse> statement(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @RequestParam(required = false) TransactionType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return PageResponse.from(service.statement(id, from, to, type, PageRequest.of(page, Math.min(size, 100))));
    }

    @PatchMapping("/{id}/block")
    public AccountResponse block(@PathVariable Long id) { return service.block(id); }

    @PatchMapping("/{id}/unblock")
    public AccountResponse unblock(@PathVariable Long id) { return service.unblock(id); }

    @PatchMapping("/{id}/close")
    public AccountResponse close(@PathVariable Long id) { return service.close(id); }
}
