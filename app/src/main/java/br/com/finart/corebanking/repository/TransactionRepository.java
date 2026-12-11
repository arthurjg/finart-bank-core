package br.com.finart.corebanking.repository;

import br.com.finart.corebanking.domain.Transaction;
import br.com.finart.corebanking.domain.TransactionType;

import java.time.LocalDateTime;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    @Query("""
           select t from Transaction t
           where t.account.id = :accountId
             and t.createdAt >= :from and t.createdAt < :to
             and (:type is null or t.type = :type)
           order by t.createdAt desc, t.id desc
           """)
    Page<Transaction> findStatement(@Param("accountId") Long accountId,
                                    @Param("from") LocalDateTime from,
                                    @Param("to") LocalDateTime to,
                                    @Param("type") TransactionType type,
                                    Pageable pageable);
}
