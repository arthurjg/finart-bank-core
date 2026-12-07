package com.example.corebanking.dto;

import com.example.corebanking.domain.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(Long id, TransactionType type, BigDecimal amount, BigDecimal balanceAfter,
                                  String description, String counterpartAccount, LocalDateTime createdAt) {
    public static TransactionResponse from(Transaction t) {
        return new TransactionResponse(t.getId(), t.getType(), t.getAmount(), t.getBalanceAfter(),
                t.getDescription(), t.getCounterpartAccount(), t.getCreatedAt());
    }
}
