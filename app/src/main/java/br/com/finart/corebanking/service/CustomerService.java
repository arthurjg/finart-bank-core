package br.com.finart.corebanking.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.finart.corebanking.controller.dto.CustomerResponse;
import br.com.finart.corebanking.controller.dto.CustomerSummaryResponse;
import br.com.finart.corebanking.controller.dto.UpdateCustomerRequest;
import br.com.finart.corebanking.domain.AccountStatus;
import br.com.finart.corebanking.domain.Customer;
import br.com.finart.corebanking.exception.BusinessException;
import br.com.finart.corebanking.exception.NotFoundException;
import br.com.finart.corebanking.repository.AccountRepository;
import br.com.finart.corebanking.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    public CustomerService(CustomerRepository customerRepository, AccountRepository accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    @Transactional
    public CustomerResponse create(Customer customer) {
        if (customerRepository.existsByCpf(customer.getCpf())) throw new BusinessException("CPF já cadastrado");
        if (customerRepository.existsByEmail(customer.getEmail())) throw new BusinessException("E-mail já cadastrado");
        return CustomerResponse.from(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public CustomerResponse get(Long id) {
        return CustomerResponse.from(find(id));
    }

    @Transactional(readOnly = true)
    public Page<CustomerResponse> search(String name, Pageable pageable) {
        Page<Customer> page = (name == null || name.isBlank())
                ? customerRepository.findAll(pageable)
                : customerRepository.findByNameContainingIgnoreCase(name.trim(), pageable);
        return page.map(CustomerResponse::from);
    }

    @Transactional
    public CustomerResponse update(Long id, UpdateCustomerRequest req) {
        Customer c = find(id);
        if (customerRepository.existsByEmailAndIdNot(req.email(), id)) throw new BusinessException("E-mail já cadastrado");
        c.setName(req.name());
        c.setEmail(req.email());
        return CustomerResponse.from(c);
    }

    @Transactional(readOnly = true)
    public CustomerSummaryResponse summary(Long id) {
        Customer c = find(id);
        return new CustomerSummaryResponse(c.getId(), c.getName(),
                accountRepository.countByCustomerIdAndStatus(id, AccountStatus.ACTIVE),
                accountRepository.sumBalanceByCustomerAndStatus(id, AccountStatus.ACTIVE));
    }

    private Customer find(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new NotFoundException("Cliente " + id + " não encontrado"));
    }
}
