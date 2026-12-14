package com.ibank.service;

import com.ibank.dto.exchange.request.ExchangeRequest;
import com.ibank.dto.exchange.request.QuoteRequest;
import com.ibank.dto.exchange.response.ExchangeResponse;
import com.ibank.dto.exchange.response.QuoteResponse;
import com.ibank.dto.exchange.response.RateResponse;

import java.math.BigDecimal;
import java.util.List;

public interface ExchangeService {

    List<RateResponse> rates();

    QuoteResponse quote(QuoteRequest request);

    ExchangeResponse exchange(Long userId, ExchangeRequest request);

    /** Converte valores entre moedas (usado tambem pelos relatorios). */
    BigDecimal convert(BigDecimal amount, String from, String to, boolean applySpread);
}
