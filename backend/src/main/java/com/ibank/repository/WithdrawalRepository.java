package com.ibank.repository;

import com.ibank.domain.entity.Withdrawal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WithdrawalRepository extends JpaRepository<Withdrawal, Long> {

    List<Withdrawal> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    Optional<Withdrawal> findByIdAndOwnerId(Long id, Long ownerId);
}

