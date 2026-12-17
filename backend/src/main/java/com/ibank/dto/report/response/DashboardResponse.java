package com.ibank.dto.report.response;

import com.ibank.dto.account.response.AccountResponse;
import com.ibank.dto.card.response.CardResponse;
import com.ibank.dto.transaction.response.TransactionResponse;
import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        String userName,
        String baseCurrency,
        BigDecimal totalBalance,
        List<AccountResponse> accounts,
        List<CardResponse> cards,
        List<TransactionResponse> recentTransactions,
        long unreadMessages,
        BigDecimal monthIncome,
        BigDecimal monthExpense
) {
}
