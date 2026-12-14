package com.ibank.dto.report.response;

import java.math.BigDecimal;

public record MonthlyPoint(
        String month,
        BigDecimal income,
        BigDecimal expense
) {
}