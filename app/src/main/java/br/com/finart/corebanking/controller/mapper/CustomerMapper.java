package br.com.finart.corebanking.controller.mapper;

import org.springframework.stereotype.Component;

import br.com.finart.corebanking.controller.dto.CreateCustomerRequest;
import br.com.finart.corebanking.domain.Customer;

@Component
public class CustomerMapper {
	
	public Customer map(CreateCustomerRequest customerRequest) {			
		return new Customer(customerRequest.name(), customerRequest.cpf(), customerRequest.email());
	}

}
