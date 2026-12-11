package br.com.finart.corebanking.controller.dto;

import java.math.BigDecimal;

public record CustomerSummaryResponse(Long customerId, String name, long activeAccounts, BigDecimal totalBalance) {}
