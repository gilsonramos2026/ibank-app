package com.ibank.repository;

import com.ibank.domain.entity.Transfer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TransferRepository extends JpaRepository<Transfer, Long> {

    Optional<Transfer> findByIdAndFromAccountOwnerId(Long id, Long ownerId);
}
