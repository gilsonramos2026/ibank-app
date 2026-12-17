package com.ibank.dto.topUp.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

public record TopupRequest(
        @NotNull(message = "O ID da conta é obrigatório")
        Long accountId,

        @NotBlank(message = "O número de telefone é obrigatório")
        @Pattern(regexp = "^\\+?[0-9]{8,15}$", message = "Número de telefone inválido")
        String phoneNumber,

        @NotBlank(message = "A operadora é obrigatória")
        String carrier,

        @NotNull(message = "O valor da recarga é obrigatório")
        @DecimalMin(value = "1.00", message = "O valor mínimo da recarga é 1.00")
        @DecimalMax(value = "500.00", message = "O valor máximo da recarga é 500.00")
        BigDecimal amount
) {}
