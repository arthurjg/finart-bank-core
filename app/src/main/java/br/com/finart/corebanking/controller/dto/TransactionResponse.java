package br.com.finart.corebanking.controller.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.com.finart.corebanking.domain.Transaction;
import br.com.finart.corebanking.domain.TransactionType;

public record TransactionResponse(Long id, TransactionType type, BigDecimal amount, BigDecimal balanceAfter,
                                  String description, String counterpartAccount, LocalDateTime createdAt) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId(), t.getType(), t.getAmount(), t.getBalanceAfter(),
                t.getDescription(), t.getCounterpartAccount(), t.getCreatedAt());
    }
}
