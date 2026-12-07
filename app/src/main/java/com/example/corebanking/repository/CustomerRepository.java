package com.example.corebanking.repository;

import com.example.corebanking.domain.Customer;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByCpf(String cpf);
    boolean existsByEmail(String email);
    boolean existsByEmailAndIdNot(String email, Long id);
    Page<Customer> findByNameContainingIgnoreCase(String name, Pageable pageable);
}
