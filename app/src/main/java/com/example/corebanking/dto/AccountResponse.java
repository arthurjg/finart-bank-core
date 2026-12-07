package com.example.corebanking.dto;

import com.example.corebanking.domain.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AccountResponse(Long id, String agency, String number, AccountType type, AccountStatus status,
                              BigDecimal balance, Long customerId, LocalDateTime createdAt) {
    public static AccountResponse from(Account a) {
        return new AccountResponse(a.getId(), a.getAgency(), a.getNumber(), a.getType(), a.getStatus(),
                a.getBalance(), a.getCustomer().getId(), a.getCreatedAt());
    }
}
