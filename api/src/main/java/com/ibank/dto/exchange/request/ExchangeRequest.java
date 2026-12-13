package com.ibank.dto.exchange.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record ExchangeRequest(
        @NotNull(message = "Conta de origem é obrigatória")
        @Positive(message = "ID da conta de origem deve ser positivo")
        Long fromAccountId,

        @NotNull(message = "Conta de destino é obrigatória")
        @Positive(message = "ID da conta de destino deve ser positivo")
        Long toAccountId,

        @NotNull(message = "Valor é obrigatório")
        @DecimalMin(value = "0.01", inclusive = true, message = "Valor deve ser maior que zero")
        BigDecimal amount
) {}
