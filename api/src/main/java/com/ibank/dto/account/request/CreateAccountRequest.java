package com.ibank.dto.account.request;

import com.ibank.domain.enums.AccountType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateAccountRequest(
        @NotNull(message = "O tipo da conta e obrigatorio")
        AccountType type,

        @NotBlank(message = "A moeda e obrigatoria")
        @Size(min = 3, max = 3, message = "A moeda deve ter exatamente 3 caracteres")
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "A moeda deve conter apenas 3 letras")
        String currency
) {
}
