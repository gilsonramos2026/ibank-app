package com.ibank.dto.savings.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record OpenSavingsRequest(
        @NotNull(message = "A conta de origem é obrigatória")
        Long accountId,

        @NotBlank(message = "O nome do investimento é obrigatório")
        @Size(max = 80, message = "O nome deve ter no máximo 80 caracteres")
        String name,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "1.00", message = "O valor mínimo é 1.00")
        BigDecimal amount,

        @NotNull(message = "O prazo em meses é obrigatório")
        Integer termMonths
) {
}