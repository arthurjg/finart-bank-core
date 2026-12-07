package com.example.corebanking.dto;

import java.math.BigDecimal;

public record BalanceResponse(String accountNumber, BigDecimal balance) {}
