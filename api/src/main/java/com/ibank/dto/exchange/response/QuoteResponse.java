package com.ibank.dto.exchange.response;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record QuoteResponse(
        @NotBlank
        @Size(min = 3, max = 3)
        @Pattern(regexp = "^[A-Z]{3}$")
        String from,

        @NotBlank
        @Size(min = 3, max = 3)
        @Pattern(regexp = "^[A-Z]{3}$")
        String to,

        @NotNull
        @DecimalMin(value = "0.01")
        BigDecimal amount,

        @NotNull
        @DecimalMin(value = "0.000001")
        BigDecimal rate,

        @NotNull
        @DecimalMin(value = "0.00")
        BigDecimal fee,

        @NotNull
        @DecimalMin(value = "0.00")
        BigDecimal converted
) {}