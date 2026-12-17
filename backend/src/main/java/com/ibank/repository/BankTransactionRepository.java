package com.ibank.repository;

import com.ibank.domain.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long>,
        JpaSpecificationExecutor<BankTransaction> {

    Optional<BankTransaction> findByIdAndAccountOwnerId(Long id, Long ownerId);

    @Query("select t from BankTransaction t join fetch t.account a "
            + "where a.owner.id = :userId and t.status = com.ibank.domain.enums.TransactionStatus.COMPLETED "
            + "and t.createdAt >= :from")
    List<BankTransaction> findCompletedSince(@Param("userId") Long userId, @Param("from") Instant from);

    @Query("select t from BankTransaction t join fetch t.account a "
            + "where a.owner.id = :userId order by t.createdAt desc, t.id desc")
    List<BankTransaction> findRecent(@Param("userId") Long userId, org.springframework.data.domain.Pageable
                                             pageable);
}
