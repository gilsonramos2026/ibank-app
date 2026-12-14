package com.ibank.dto.exchange.response;

import java.math.BigDecimal;

/** buy/sell: unidades da moeda por 1 USD (banco compra / banco vende USD). */
public record RateResponse(
        String currencyCode,
        String currencyName,
        String flag,
        BigDecimal usdRate,
        BigDecimal buy,
        BigDecimal sell
) {}