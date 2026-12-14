package com.ibank.dto.report.response;

import java.math.BigDecimal;
import java.util.List;

public record ReportResponse(
        String baseCurrency,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        List<MonthlyPoint> months,
        List<CategoryShare> categories
) {
}
