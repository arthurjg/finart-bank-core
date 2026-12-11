package br.com.finart.corebanking.test.databuilders;

import br.com.finart.corebanking.domain.Customer;

public class CustomerDataBuilder {
	
	private Customer customer;
	
	public CustomerDataBuilder buildCustomer(String name, String cpf, String email) {
		this.customer = new Customer(name, cpf, email);
		return this;
	}
	
	public CustomerDataBuilder withId(long id, String name, String cpf, String email) {
		this.customer = new Customer(id, name, cpf, email);
		return this;
	}
	
	public Customer build() {
		return this.customer;
	}
	
	
	
	

}
