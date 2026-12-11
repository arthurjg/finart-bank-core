package br.com.finart.corebanking.controller.dto;

import jakarta.validation.constraints.*;

public record CreateCustomerRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "CPF deve ter 11 dígitos numéricos") String cpf,
        @NotBlank @Email String email) {}
