package com.ibank.repository;

import com.ibank.domain.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findByCurrencyCode(String currencyCode);

    boolean existsByCurrencyCode(String currencyCode);

    List<ExchangeRate> findAllByOrderByCurrencyCodeAsc();
}
