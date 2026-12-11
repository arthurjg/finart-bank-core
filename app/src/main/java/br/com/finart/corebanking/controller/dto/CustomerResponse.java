package br.com.finart.corebanking.controller.dto;

import java.time.LocalDateTime;

import br.com.finart.corebanking.domain.Customer;

public record CustomerResponse(Long id, String name, String cpf, String email, LocalDateTime createdAt) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getCpf(), c.getEmail(), c.getCreatedAt());
    }
}
