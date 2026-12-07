package com.example.corebanking.dto;

import com.example.corebanking.domain.Customer;
import java.time.LocalDateTime;

public record CustomerResponse(Long id, String name, String cpf, String email, LocalDateTime createdAt) {
    public static CustomerResponse from(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getCpf(), c.getEmail(), c.getCreatedAt());
    }
}
