package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.entity.ExchangeRate;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.exchange.request.ExchangeRequest;
import com.ibank.dto.exchange.request.QuoteRequest;
import com.ibank.dto.exchange.response.ExchangeResponse;
import com.ibank.dto.exchange.response.QuoteResponse;
import com.ibank.dto.exchange.response.RateResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.ExchangeMapper;
import com.ibank.repository.ExchangeRateRepository;
import com.ibank.service.AccountService;
import com.ibank.service.ExchangeService;
import com.ibank.service.LedgerService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ExchangeServiceImpl implements ExchangeService {

    private final ExchangeRateRepository rateRepository;
    private final AccountService accountService;
    private final LedgerService ledger;
    private final AppProperties props;
    private final ExchangeMapper exchangeMapper;

    @Override
    @Transactional(readOnly = true)
    public List<RateResponse> rates() {
        BigDecimal halfSpread = props.banking().exchangeSpread()
                .divide(BigDecimal.valueOf(2), 6, RoundingMode.HALF_UP);

        return rateRepository.findAllByOrderByCurrencyCodeAsc().stream()
                .map(r -> exchangeMapper.toRateResponse(r, halfSpread))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public QuoteResponse quote(QuoteRequest req) {
        String from = req.from().toUpperCase();
        String to = req.to().toUpperCase();
        BigDecimal mid = convert(req.amount(), from, to, false);
        BigDecimal converted = convert(req.amount(), from, to, true);
        BigDecimal rate = converted.divide(req.amount(), 6, RoundingMode.HALF_UP);

        return exchangeMapper.toQuoteResponse(
                from,
                to,
                req.amount(),
                rate,
                mid.subtract(converted),
                converted
        );
    }

    @Override
    @Transactional
    public ExchangeResponse exchange(Long userId, ExchangeRequest req) {
        if (req.fromAccountId().equals(req.toAccountId())) {
            throw ApiException.badRequest("Choose two different accounts");
        }

        // trava em ordem de id (evita deadlock entre dois cambios simultaneos)
        Account from;
        Account to;
        if (req.fromAccountId() < req.toAccountId()) {
            from = accountService.getOwnedForUpdate(userId, req.fromAccountId());
            to = accountService.getOwnedForUpdate(userId, req.toAccountId());
        } else {
            to = accountService.getOwnedForUpdate(userId, req.toAccountId());
            from = accountService.getOwnedForUpdate(userId, req.fromAccountId());
        }

        if (from.getCurrency().equals(to.getCurrency())) {
            throw ApiException.unprocessable("Both accounts use the same currency");
        }

        QuoteResponse quote = quote(new QuoteRequest(from.getCurrency(), to.getCurrency(), req.amount()));
        String pair = from.getCurrency() + " -> " + to.getCurrency();

        BankTransaction out = ledger.debit(
                from,
                req.amount(),
                BigDecimal.ZERO,
                TransactionType.EXCHANGE_OUT,
                TransactionCategory.EXCHANGE,
                "Exchange " + pair,
                "iBank Exchange",
                to.getAccountNumber()
        );

        ledger.credit(
                to,
                quote.converted(),
                TransactionType.EXCHANGE_IN,
                TransactionCategory.EXCHANGE,
                "Exchange " + pair,
                "iBank Exchange",
                from.getAccountNumber()
        );

        return exchangeMapper.toExchangeResponse(
                out.getReference(),
                from.getId(),
                to.getId(),
                from.getCurrency(),
                to.getCurrency(),
                req.amount(),
                quote.converted(),
                quote.rate(),
                quote.fee(),
                Instant.now()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal convert(BigDecimal amount, String from, String to, boolean applySpread) {
        String f = from.toUpperCase();
        String t = to.toUpperCase();
        if (f.equals(t)) {
            return amount.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal result = amount.divide(usdRate(f), 12, RoundingMode.HALF_UP).multiply(usdRate(t));
        if (applySpread) {
            result = result.multiply(BigDecimal.ONE.subtract(props.banking().exchangeSpread()));
        }
        return result.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal usdRate(String code) {
        return rateRepository.findByCurrencyCode(code)
                .map(ExchangeRate::getUsdRate)
                .orElseThrow(() -> ApiException.badRequest("Unsupported currency: " + code));
    }
}
