package com.ibank.dto.exchange.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record QuoteRequest(
        @NotBlank(message = "Moeda de origem é obrigatória")
        @Size(min = 3, max = 3, message = "Moeda de origem deve ter 3 caracteres")
        @Pattern(regexp = "^[A-Z]{3}$", message = "Moeda de origem deve conter apenas 3 letras maiúsculas")
        String from,

        @NotBlank(message = "Moeda de destino é obrigatória")
        @Size(min = 3, max = 3, message = "Moeda de destino deve ter 3 caracteres")
        @Pattern(regexp = "^[A-Z]{3}$", message = "Moeda de destino deve conter apenas 3 letras maiúsculas")
        String to,

        @NotNull(message = "Valor é obrigatório")
        @DecimalMin(value = "0.01", inclusive = true, message = "Valor deve ser maior que zero")
        BigDecimal amount
) {}