package com.ibank.dto.withdrawal.request;

import com.ibank.domain.enums.WithdrawalMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record WithdrawalRequest(
        @NotNull(message = "A conta é obrigatória")
        Long accountId,

        Long branchId,

        @NotNull(message = "O valor é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor deve ser maior que zero")
        BigDecimal amount,

        @NotBlank(message = "A moeda é obrigatória")
        @Size(min = 3, max = 3, message = "A moeda deve ter 3 caracteres")
        String currency,

        @NotNull(message = "O método de saque é obrigatório")
        WithdrawalMethod method
) {
}
