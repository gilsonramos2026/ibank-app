package com.ibank.dto.card.request;

import com.ibank.domain.enums.CardBrand;
import com.ibank.domain.enums.CardType;
import jakarta.validation.constraints.NotNull;

public record IssueCardRequest(
        @NotNull(message = "O ID da conta é obrigatório")
        Long accountId,

        @NotNull(message = "O tipo de cartão é obrigatório")
        CardType type,

        @NotNull(message = "A marca do cartão é obrigatória")
        CardBrand brand
) {
}