package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.entity.ExchangeRate;
import com.ibank.domain.enums.Direction;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.dto.report.response.CategoryShare;
import com.ibank.dto.report.response.DashboardResponse;
import com.ibank.dto.report.response.MonthlyPoint;
import com.ibank.dto.report.response.ReportResponse;
import com.ibank.mapper.AccountMapper;
import com.ibank.mapper.CardMapper;
import com.ibank.mapper.ReportMapper;
import com.ibank.mapper.TransactionMapper;
import com.ibank.repository.AccountRepository;
import com.ibank.repository.BankTransactionRepository;
import com.ibank.repository.CardRepository;
import com.ibank.repository.ExchangeRateRepository;
import com.ibank.repository.UserRepository;
import com.ibank.service.MessageService;
import com.ibank.service.ReportService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    /** Movimentações internas não contam como receita/despesa. */
    private static final Set<TransactionCategory> EXCLUDED =
            EnumSet.of(TransactionCategory.SAVINGS, TransactionCategory.EXCHANGE);

    private final AccountRepository accounts;
    private final CardRepository cards;
    private final BankTransactionRepository transactions;
    private final ExchangeRateRepository rateRepository;
    private final UserRepository users;
    private final MessageService messages;
    private final AppProperties props;
    private final AccountMapper accountMapper;
    private final CardMapper cardMapper;
    private final TransactionMapper transactionMapper;
    private final ReportMapper reportMapper;

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse dashboard(Long userId) {
        String base = props.banking().defaultCurrency();
        Map<String, BigDecimal> usd = usdRates();
        List<Account> accountList = accounts.findByOwnerIdOrderByIdAsc(userId);
        BigDecimal total = accountList.stream()
                .filter(Account::isActive)
                .map(a -> convert(a.getBalance(), a.getCurrency(), base, usd))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        ReportResponse month = report(userId, 1);

        return reportMapper.toDashboardResponse(
                users.findById(userId).map(u -> u.getFullName()).orElse(""),
                base,
                total.setScale(2, RoundingMode.HALF_UP),
                accountList.stream()
                        .filter(Account::isActive)
                        .map(a -> accountMapper.toResponse(a))
                        .toList(),
                cards.findByOwnerIdOrderByIdAsc(userId).stream()
                        .map(c -> cardMapper.toResponse(c))
                        .toList(),
                transactions.findRecent(userId, PageRequest.of(0, 5)).stream()
                        .map(t -> transactionMapper.toResponse(t))
                        .toList(),
                messages.unreadCount(userId),
                month.totalIncome(),
                month.totalExpense()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResponse report(Long userId, int months) {
        int window = Math.min(Math.max(months, 1), 12);
        String base = props.banking().defaultCurrency();
        Map<String, BigDecimal> usd = usdRates();
        YearMonth first = YearMonth.now(ZoneOffset.UTC).minusMonths(window - 1L);
        LocalDate from = first.atDay(1);
        List<BankTransaction> list = transactions.findCompletedSince(
                userId, from.atStartOfDay(ZoneOffset.UTC).toInstant());

        Map<YearMonth, BigDecimal[]> byMonth = new TreeMap<>();
        for (int i = 0; i < window; i++) {
            byMonth.put(first.plusMonths(i), new BigDecimal[]{BigDecimal.ZERO, BigDecimal.ZERO});
        }

        Map<TransactionCategory, BigDecimal> byCategory = new EnumMap<>(TransactionCategory.class);
        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;

        for (BankTransaction t : list) {
            if (EXCLUDED.contains(t.getCategory())) continue;
            BigDecimal value = convert(
                    t.getAmount().add(t.getFee()), t.getAccount().getCurrency(), base, usd);
            BigDecimal[] bucket = byMonth.get(YearMonth.from(t.getCreatedAt().atZone(ZoneOffset.UTC)));
            if (bucket == null) continue;
            if (t.getDirection() == Direction.CREDIT) {
                bucket[0] = bucket[0].add(value);
                totalIncome = totalIncome.add(value);
            } else {
                bucket[1] = bucket[1].add(value);
                totalExpense = totalExpense.add(value);
                byCategory.merge(t.getCategory(), value, BigDecimal::add);
            }
        }

        List<MonthlyPoint> points = byMonth.entrySet().stream()
                .map(e -> reportMapper.toMonthlyPoint(
                        e.getKey().toString(), money(e.getValue()[0]), money(e.getValue()[1])))
                .toList();

        BigDecimal expenseTotal = totalExpense;
        List<CategoryShare> shares = byCategory.entrySet().stream()
                .sorted(Map.Entry.<TransactionCategory, BigDecimal>comparingByValue().reversed())
                .map(e -> reportMapper.toCategoryShare(
                        e.getKey(),
                        money(e.getValue()),
                        expenseTotal.signum() == 0
                                ? BigDecimal.ZERO
                                : e.getValue()
                                .multiply(BigDecimal.valueOf(100))
                                .divide(expenseTotal, 1, RoundingMode.HALF_UP)))
                .collect(Collectors.toList());

        return reportMapper.toReportResponse(
                base, money(totalIncome), money(totalExpense), points, shares);
    }

    private Map<String, BigDecimal> usdRates() {
        return rateRepository.findAll().stream()
                .collect(Collectors.toMap(ExchangeRate::getCurrencyCode, ExchangeRate::getUsdRate));
    }

    private BigDecimal convert(BigDecimal amount, String from, String to, Map<String, BigDecimal> usd) {
        if (from.equals(to)) return amount;
        BigDecimal rf = usd.get(from);
        BigDecimal rt = usd.get(to);
        if (rf == null || rt == null) return amount;
        return amount.divide(rf, 12, RoundingMode.HALF_UP).multiply(rt);
    }

    private BigDecimal money(BigDecimal v) {
        return v.setScale(2, RoundingMode.HALF_UP);
    }
}