package com.example.corebanking.repository;

import com.example.corebanking.domain.Account;
import com.example.corebanking.domain.AccountStatus;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AccountRepository extends JpaRepository<Account, Long> {

    boolean existsByNumber(String number);

    Optional<Account> findByNumber(String number);

    List<Account> findByCustomerIdOrderByCreatedAtAsc(Long customerId);

    /** Bloqueio pessimista para operações que alteram saldo. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select a from Account a where a.id = :id")
    Optional<Account> findByIdForUpdate(@Param("id") Long id);

    @Query("select coalesce(sum(a.balance), 0) from Account a " +
           "where a.customer.id = :customerId and a.status = :status")
    BigDecimal sumBalanceByCustomerAndStatus(@Param("customerId") Long customerId,
                                             @Param("status") AccountStatus status);

    long countByCustomerIdAndStatus(Long customerId, AccountStatus status);
}
