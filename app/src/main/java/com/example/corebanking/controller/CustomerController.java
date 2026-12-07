package com.example.corebanking.controller;

import com.example.corebanking.dto.*;
import com.example.corebanking.service.AccountService;
import com.example.corebanking.service.CustomerService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customers;
    private final AccountService accounts;

    public CustomerController(CustomerService customers, AccountService accounts) {
        this.customers = customers;
        this.accounts = accounts;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest req) {
        CustomerResponse created = customers.create(req);
        return ResponseEntity.created(URI.create("/api/customers/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) { return customers.get(id); }

    @GetMapping
    public PageResponse<CustomerResponse> search(@RequestParam(required = false) String name,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("name"));
        return PageResponse.from(customers.search(name, pageable));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCustomerRequest req) {
        return customers.update(id, req);
    }

    @GetMapping("/{id}/accounts")
    public List<AccountResponse> accounts(@PathVariable Long id) { return accounts.listByCustomer(id); }

    @GetMapping("/{id}/summary")
    public CustomerSummaryResponse summary(@PathVariable Long id) { return customers.summary(id); }
}
