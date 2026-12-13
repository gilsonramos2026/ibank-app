package com.ibank.dto.exchange.response;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** buy/sell: unidades da moeda por 1 USD (banco compra / banco vende USD). */
public record RateResponse(
        @NotBlank
        @Size(min = 3, max = 3)
        @Pattern(regexp = "^[A-Z]{3}$")
        String currencyCode,

        @NotBlank
        @Size(max = 60)
        String currencyName,

        @Size(max = 8)
        String flag,

        @NotNull
        @DecimalMin(value = "0.000001")
        BigDecimal usdRate,

        @NotNull
        @DecimalMin(value = "0.000001")
        BigDecimal buy,

        @NotNull
        @DecimalMin(value = "0.000001")
        BigDecimal sell
) {}