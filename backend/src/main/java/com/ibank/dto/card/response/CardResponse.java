package com.ibank.dto.card.response;

import com.ibank.domain.enums.CardBrand;
import com.ibank.domain.enums.CardType;
import java.math.BigDecimal;

public record CardResponse(
        Long id,
        Long accountId,
        String maskedNumber,
        String holderName,
        String expiry,
        CardBrand brand,
        CardType type,
        boolean locked,
        String currency,
        BigDecimal creditLimit,
        BigDecimal outstandingBalance,
        BigDecimal availableCredit
) {
}