package com.ibank.dto.card.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record RepayRequest(
        @NotNull(message = "O ID da conta é obrigatório")
        Long accountId,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be at least 0.01")
        BigDecimal amount
) {
}
