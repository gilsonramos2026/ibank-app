package com.ibank.repository;

import com.ibank.domain.entity.Deposit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepositRepository extends JpaRepository<Deposit, Long> {

    List<Deposit> findTop20ByOwnerIdOrderByCreatedAtDescIdDesc(Long ownerId);
}

