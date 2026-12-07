package com.example.corebanking.service;

import com.example.corebanking.domain.AccountStatus;
import com.example.corebanking.domain.Customer;
import com.example.corebanking.dto.*;
import com.example.corebanking.exception.BusinessException;
import com.example.corebanking.exception.NotFoundException;
import com.example.corebanking.repository.AccountRepository;
import com.example.corebanking.repository.CustomerRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

    private final CustomerRepository customers;
    private final AccountRepository accounts;

    public CustomerService(CustomerRepository customers, AccountRepository accounts) {
        this.customers = customers;
        this.accounts = accounts;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest req) {
        if (customers.existsByCpf(req.cpf())) throw new BusinessException("CPF já cadastrado");
        if (customers.existsByEmail(req.email())) throw new BusinessException("E-mail já cadastrado");
        return CustomerResponse.from(customers.save(new Customer(req.name(), req.cpf(), req.email())));
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(Long id) {
        return CustomerResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> search(String name, Pageable pageable) {
        Page<Customer> page = (name == null || name.isBlank())
                ? customers.findAll(pageable)
                : customers.findByNameContainingIgnoreCase(name.trim(), pageable);
        return page.map(CustomerResponse::from);
    }

    @Transactional
    public CustomerResponse update(Long id, UpdateCustomerRequest req) {
        Customer c = find(id);
        if (customers.existsByEmailAndIdNot(req.email(), id)) throw new BusinessException("E-mail já cadastrado");
        c.setName(req.name());
        c.setEmail(req.email());
        return CustomerResponse.from(c);
    }

    @Transactional(readOnly = true)
    public CustomerSummaryResponse summary(Long id) {
        Customer c = find(id);
        return new CustomerSummaryResponse(c.getId(), c.getName(),
                accounts.countByCustomerIdAndStatus(id, AccountStatus.ACTIVE),
                accounts.sumBalanceByCustomerAndStatus(id, AccountStatus.ACTIVE));
    }

    private Customer find(Long id) {
        return customers.findById(id).orElseThrow(() -> new NotFoundException("Cliente " + id + " não encontrado"));
    }
}
