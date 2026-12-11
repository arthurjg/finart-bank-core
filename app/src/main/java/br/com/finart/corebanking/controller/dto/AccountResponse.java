package br.com.finart.corebanking.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.finart.corebanking.domain.Account;
import br.com.finart.corebanking.domain.AccountStatus;
import br.com.finart.corebanking.domain.AccountType;

public record AccountResponse(Long id, String agency, String number, AccountType type, AccountStatus status,
                              BigDecimal balance, Long customerId, LocalDateTime createdAt) {
    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getAgency(), a.getNumber(), a.getType(), a.getStatus(),
                a.getBalance(), a.getCustomer().getId(), a.getCreatedAt());
    }
}
