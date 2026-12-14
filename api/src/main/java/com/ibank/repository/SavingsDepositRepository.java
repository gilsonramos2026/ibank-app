package com.ibank.repository;

import com.ibank.domain.entity.SavingsDeposit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SavingsDepositRepository extends JpaRepository<SavingsDeposit, Long> {

    List<SavingsDeposit> findByOwnerIdOrderByStatusAscMaturityDateAsc(Long ownerId);

    Optional<SavingsDeposit> findByIdAndOwnerId(Long id, Long ownerId);
}
