package com.ibank.mapper;

import com.ibank.domain.entity.ExchangeRate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

import com.ibank.dto.exchange.request.ExchangeRequest;
import com.ibank.dto.exchange.request.QuoteRequest;
import com.ibank.dto.exchange.response.ExchangeResponse;
import com.ibank.dto.exchange.response.QuoteResponse;
import com.ibank.dto.exchange.response.RateResponse;
import org.springframework.stereotype.Component;

@Component
public class ExchangeMapper {

    private static final BigDecimal DEFAULT_SPREAD = new BigDecimal("0.02");
    private static final int SCALE = 6;

    public RateResponse toRateResponse(ExchangeRate entity) {
        return toRateResponse(entity, DEFAULT_SPREAD);
    }

    public RateResponse toRateResponse(ExchangeRate entity, BigDecimal spread) {
        Objects.requireNonNull(entity, "ExchangeRate não pode ser nula");
        BigDecimal usdRate = Objects.requireNonNull(entity.getUsdRate(), "usdRate não pode ser nulo");
        BigDecimal safeSpread = spread != null ? spread : DEFAULT_SPREAD;

        BigDecimal buy = usdRate
                .multiply(BigDecimal.ONE.subtract(safeSpread))
                .setScale(SCALE, RoundingMode.HALF_UP);

        BigDecimal sell = usdRate
                .multiply(BigDecimal.ONE.add(safeSpread))
                .setScale(SCALE, RoundingMode.HALF_UP);

        return new RateResponse(
                entity.getCurrencyCode(),
                entity.getCurrencyName(),
                entity.getFlag(),
                usdRate,
                buy,
                sell
        );
    }

    public QuoteResponse toQuoteResponse(
            QuoteRequest request,
            BigDecimal rate,
            BigDecimal fee,
            BigDecimal converted
    ) {
        Objects.requireNonNull(request, "QuoteRequest não pode ser nula");
        return new QuoteResponse(
                request.from().toUpperCase(),
                request.to().toUpperCase(),
                request.amount(),
                rate,
                fee,
                converted
        );
    }

    public QuoteResponse toQuoteResponse(
            String from,
            String to,
            BigDecimal amount,
            BigDecimal rate,
            BigDecimal fee,
            BigDecimal converted
    ) {
        return new QuoteResponse(
                from != null ? from.toUpperCase() : null,
                to != null ? to.toUpperCase() : null,
                amount,
                rate,
                fee,
                converted
        );
    }

    public ExchangeResponse toExchangeResponse(
            String reference,
            ExchangeRequest request,
            String fromCurrency,
            String toCurrency,
            BigDecimal bought,
            BigDecimal rate,
            BigDecimal fee,
            Instant createdAt
    ) {
        Objects.requireNonNull(request, "ExchangeRequest não pode ser nula");
        return new ExchangeResponse(
                reference,
                request.fromAccountId(),
                request.toAccountId(),
                fromCurrency != null ? fromCurrency.toUpperCase() : null,
                toCurrency != null ? toCurrency.toUpperCase() : null,
                request.amount(),
                bought,
                rate,
                fee,
                createdAt
        );
    }

    public ExchangeResponse toExchangeResponse(
            String reference,
            Long fromAccountId,
            Long toAccountId,
            String fromCurrency,
            String toCurrency,
            BigDecimal sold,
            BigDecimal bought,
            BigDecimal rate,
            BigDecimal fee,
            Instant createdAt
    ) {
        return new ExchangeResponse(
                reference,
                fromAccountId,
                toAccountId,
                fromCurrency != null ? fromCurrency.toUpperCase() : null,
                toCurrency != null ? toCurrency.toUpperCase() : null,
                sold,
                bought,
                rate,
                fee,
                createdAt
        );
    }
}