package br.com.finart.corebanking.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import br.com.finart.corebanking.controller.dto.AccountResponse;
import br.com.finart.corebanking.controller.dto.AmountRequest;
import br.com.finart.corebanking.controller.dto.CreateAccountRequest;
import br.com.finart.corebanking.controller.dto.TransferRequest;
import br.com.finart.corebanking.domain.AccountType;
import br.com.finart.corebanking.exception.BusinessException;
import br.com.finart.corebanking.test.databuilders.CustomerDataBuilder;

@Disabled
@SpringBootTest
@Transactional
class AccountServiceITTest {

    @Autowired 
    CustomerService customers;
    
    @Autowired 
    AccountService accounts;

    private AccountResponse newAccount(String cpf, String email) {
    	
    	var builder = new CustomerDataBuilder();
    	var customer = builder.buildCustomer("Cliente " + cpf, cpf, email)
    			.build();
    	
        var c = customers.create(customer);
        return accounts.open(new CreateAccountRequest(c.id(), AccountType.CHECKING));
    }

    @Test
    void depositoESaqueAtualizamSaldo() {
        var acc = newAccount("11111111111", "a@test.com");
        accounts.deposit(acc.id(), new AmountRequest(new BigDecimal("100.00"), "depósito"));
        accounts.withdraw(acc.id(), new AmountRequest(new BigDecimal("30.50"), null));
        assertThat(accounts.balance(acc.id()).balance()).isEqualByComparingTo("69.50");
    }

    @Test
    void saqueSemSaldoFalha() {
        var acc = newAccount("22222222222", "b@test.com");
        assertThatThrownBy(() -> accounts.withdraw(acc.id(), new AmountRequest(new BigDecimal("1.00"), null)))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void transferenciaMovimentaAsDuasContas() {
        var a = newAccount("33333333333", "c@test.com");
        var b = newAccount("44444444444", "d@test.com");
        accounts.deposit(a.id(), new AmountRequest(new BigDecimal("200.00"), null));
        accounts.transfer(a.id(), new TransferRequest(b.number(), new BigDecimal("75.00"), "pix"));
        assertThat(accounts.balance(a.id()).balance()).isEqualByComparingTo("125.00");
        assertThat(accounts.balance(b.id()).balance()).isEqualByComparingTo("75.00");
    }
}
