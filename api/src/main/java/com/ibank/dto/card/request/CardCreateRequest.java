package com.ibank.dto.card.request;

import com.ibank.domain.enums.CardBrand;
import com.ibank.domain.enums.CardType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CardCreateRequest(

        @NotNull(message = "O ID da conta é obrigatório")
        Long accountId,

        @NotBlank(message = "O nome do titular é obrigatório")
        @Size(max = 100, message = "O nome do titular deve ter, no máximo, 100 caracteres.")
        String holderName,

        @NotBlank(message = "A data de validade é obrigatória")
        @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{2}$", message = "A data de validade deve seguir o formato MM/aa")
        String expiry,

        @NotNull(message = "A marca do cartão é obrigatória")
        CardBrand brand,

        @NotNull(message = "O tipo de cartão é obrigatório")
        CardType type,

        @NotNull(message = "É necessário um limite de crédito")
        @DecimalMin(value = "0.00", inclusive = true, message = "O limite de crédito não pode ser negativo.")
        @Digits(integer = 17, fraction = 2, message = "Formato de limite de crédito inválido")
        BigDecimal creditLimit
) {
}
