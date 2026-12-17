package com.ibank.repository;

import com.ibank.domain.entity.InterestRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface InterestRateRepository extends JpaRepository<InterestRate, Long> {

    List<InterestRate> findAllByOrderByTermMonthsAsc();

    Optional<InterestRate> findByTermMonths(int termMonths);
}
