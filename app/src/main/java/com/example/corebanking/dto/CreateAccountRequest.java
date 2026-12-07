package com.example.corebanking.dto;

import com.example.corebanking.domain.AccountType;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(@NotNull Long customerId, @NotNull AccountType type) {}
