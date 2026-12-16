package com.ibank.dto.deposit.request;

import com.ibank.domain.enums.DepositMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** O teto por deposito vem de app.banking.deposit-limit (validado no service). */
public record DepositRequest(
        @NotNull(message = "Selecione uma conta para o depósito.")
        Long accountId,

        @NotNull(message = "Informe o valor do depósito.")
        @DecimalMin(value = "1.00", message = "O valor mínimo para depósito é R$ 1,00.")
        BigDecimal amount,

        @NotNull(message = "Selecione a forma de depósito.")
        DepositMethod method,

        @Size(max = 100, message = "A observação deve ter no máximo 100 caracteres.")
        String note
) {}
