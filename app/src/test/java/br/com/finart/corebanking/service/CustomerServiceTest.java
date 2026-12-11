package br.com.finart.corebanking.service;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.finart.corebanking.domain.Customer;
import br.com.finart.corebanking.repository.AccountRepository;
import br.com.finart.corebanking.repository.CustomerRepository;
import br.com.finart.corebanking.test.databuilders.CustomerDataBuilder;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {
	
	@InjectMocks
	CustomerService service;
	
	@Mock
	CustomerRepository customerRepository;
	
	@Mock
	AccountRepository accountRepository;

	@Test
	void testCreate() {		
		
    	var customer = newCustomer(1l, "11111111111", "a@test.com");	
    	
    	when(customerRepository.save(customer)).thenReturn(customer);
		
		service.create(customer);
		
		verify(customerRepository).save(customer);
	}

	/*
	 * @Test void testGet() { long codigo = 1L;
	 * 
	 * var customer = newCustomer("11111111111", "a@test.com");
	 * 
	 * when(outputPort.findById(codigo)).thenReturn(Optional.of(cliente));
	 * 
	 * Cliente clienteResult = useCase.carregar(codigo);
	 * 
	 * assertNotNull(clienteResult); assertEquals(cliente.getNome(),
	 * clienteResult.getNome()); }
	 * 
	 * @Test void testSearch() { long codigo = 1L;
	 * 
	 * var customer = newCustomer("11111111111", "a@test.com");
	 * 
	 * when(outputPort.findById(codigo)).thenReturn(Optional.of(cliente));
	 * 
	 * Cliente clienteResult = useCase.carregar(codigo);
	 * 
	 * assertNotNull(clienteResult); assertEquals(cliente.getNome(),
	 * clienteResult.getNome()); }
	 * 
	 * @Test void testUpdate() { var customer = newCustomer("11111111111",
	 * "a@test.com");
	 * 
	 * useCase.cadastrar(cliente);
	 * 
	 * verify(inputPort).save(cliente); }
	 * 
	 * @Test void testSummary() { long codigo = 1L;
	 * 
	 * var customer = newCustomer("11111111111", "a@test.com");
	 * 
	 * when(outputPort.findById(codigo)).thenReturn(Optional.of(cliente));
	 * 
	 * Cliente clienteResult = useCase.carregar(codigo);
	 * 
	 * assertNotNull(clienteResult); assertEquals(cliente.getNome(),
	 * clienteResult.getNome()); }
	 */
	
	private Customer newCustomer(long id, String cpf, String email) {
    	
    	var builder = new CustomerDataBuilder();
    	var customer = builder.withId(id, "Cliente " + cpf, cpf, email)
    			.build();
    	
    	return customer;        
    }

}
