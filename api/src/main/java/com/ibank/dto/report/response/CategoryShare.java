package com.ibank.dto.report.response;

import com.ibank.domain.enums.TransactionCategory;
import java.math.BigDecimal;

public record CategoryShare(
        TransactionCategory category,
        BigDecimal amount,
        BigDecimal percentage
) {
}