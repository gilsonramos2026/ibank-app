package com.ibank.mapper;

import com.ibank.domain.enums.TransactionCategory;
import com.ibank.dto.account.response.AccountResponse;
import com.ibank.dto.card.response.CardResponse;
import com.ibank.dto.report.response.CategoryShare;
import com.ibank.dto.report.response.DashboardResponse;
import com.ibank.dto.report.response.MonthlyPoint;
import com.ibank.dto.report.response.ReportResponse;
import com.ibank.dto.transaction.response.TransactionResponse;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ReportMapper {

    public MonthlyPoint toMonthlyPoint(String month, BigDecimal income, BigDecimal expense) {
        return new MonthlyPoint(month, income, expense);
    }

    public CategoryShare toCategoryShare(
            TransactionCategory category,
            BigDecimal amount,
            BigDecimal percentage) {
        return new CategoryShare(category, amount, percentage);
    }

    public ReportResponse toReportResponse(
            String baseCurrency,
            BigDecimal totalIncome,
            BigDecimal totalExpense,
            List<MonthlyPoint> months,
            List<CategoryShare> categories) {
        return new ReportResponse(
                baseCurrency,
                totalIncome,
                totalExpense,
                months,
                categories
        );
    }

    public DashboardResponse toDashboardResponse(
            String userName,
            String baseCurrency,
            BigDecimal totalBalance,
            List<AccountResponse> accounts,
            List<CardResponse> cards,
            List<TransactionResponse> recentTransactions,
            long unreadMessages,
            BigDecimal monthIncome,
            BigDecimal monthExpense) {
        return new DashboardResponse(
                userName,
                baseCurrency,
                totalBalance,
                accounts,
                cards,
                recentTransactions,
                unreadMessages,
                monthIncome,
                monthExpense
        );
    }
}
