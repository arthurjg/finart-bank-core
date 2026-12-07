package com.example.corebanking.dto;

import jakarta.validation.constraints.*;

public record UpdateCustomerRequest(@NotBlank String name, @NotBlank @Email String email) {}
