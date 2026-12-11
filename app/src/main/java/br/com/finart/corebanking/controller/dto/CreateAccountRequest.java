package br.com.finart.corebanking.controller.dto;

import br.com.finart.corebanking.domain.AccountType;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(@NotNull Long customerId, @NotNull AccountType type) {}
