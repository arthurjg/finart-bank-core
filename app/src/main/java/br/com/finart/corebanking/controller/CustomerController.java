package br.com.finart.corebanking.controller;

import java.net.URI;
import java.util.List;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import br.com.finart.corebanking.controller.dto.AccountResponse;
import br.com.finart.corebanking.controller.dto.CreateCustomerRequest;
import br.com.finart.corebanking.controller.dto.CustomerResponse;
import br.com.finart.corebanking.controller.dto.CustomerSummaryResponse;
import br.com.finart.corebanking.controller.dto.PageResponse;
import br.com.finart.corebanking.controller.dto.UpdateCustomerRequest;
import br.com.finart.corebanking.controller.mapper.CustomerMapper;
import br.com.finart.corebanking.service.AccountService;
import br.com.finart.corebanking.service.CustomerService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final AccountService accountsService;
    private final CustomerMapper customerMapper;    

    public CustomerController(CustomerService customerService, AccountService accountsService,
			CustomerMapper customerMapper) {
		super();
		this.customerService = customerService;
		this.accountsService = accountsService;
		this.customerMapper = customerMapper;
	}

	@PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest req) {
		var customer = customerMapper.map(req);
        CustomerResponse created = customerService.create(customer);
        return ResponseEntity.created(URI.create("/api/customers/" + created.id())).body(created);
    }

    @GetMapping("/{id}")
    public CustomerResponse get(@PathVariable Long id) { return customerService.get(id); }

    @GetMapping
    public PageResponse<CustomerResponse> search(@RequestParam(required = false) String name,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, Math.min(size, 100), Sort.by("name"));
        return PageResponse.from(customerService.search(name, pageable));
    }

    @PutMapping("/{id}")
    public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCustomerRequest req) {
        return customerService.update(id, req);
    }

    @GetMapping("/{id}/accounts")
    public List<AccountResponse> accounts(@PathVariable Long id) { return accountsService.listByCustomer(id); }

    @GetMapping("/{id}/summary")
    public CustomerSummaryResponse summary(@PathVariable Long id) { return customerService.summary(id); }
}
