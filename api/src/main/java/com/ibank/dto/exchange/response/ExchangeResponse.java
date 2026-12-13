package com.ibank.dto.exchange.response;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;

public record ExchangeResponse(
        @NotBlank
        String reference,

        @NotNull
        @Positive
        Long fromAccountId,

        @NotNull
        @Positive
        Long toAccountId,

        @NotBlank
        @Size(min = 3, max = 3)
        @Pattern(regexp = "^[A-Z]{3}$")
        String fromCurrency,

        @NotBlank
        @Size(min = 3, max = 3)
        @Pattern(regexp = "^[A-Z]{3}$")
        String toCurrency,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal sold,

        @NotNull
        @DecimalMin(value = "0.000001")
        BigDecimal bought,

        @NotNull
        @DecimalMin(value = "0.000001")
        BigDecimal rate,

        @NotNull
        @DecimalMin(value = "0.00")
        BigDecimal fee,

        @NotNull
        Instant createdAt
) {}
