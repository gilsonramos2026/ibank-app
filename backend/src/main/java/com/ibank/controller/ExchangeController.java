package com.ibank.controller;

import com.ibank.dto.exchange.request.ExchangeRequest;
import com.ibank.dto.exchange.request.QuoteRequest;
import com.ibank.dto.exchange.response.ExchangeResponse;
import com.ibank.dto.exchange.response.QuoteResponse;
import com.ibank.dto.exchange.response.RateResponse;
import com.ibank.security.AuthenticatedUser;
import com.ibank.service.ExchangeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/exchange")
@RequiredArgsConstructor
@Tag(name = "Exchange", description = "Taxas e cambio entre contas do usuario")
public class ExchangeController {

    private final ExchangeService exchangeService;

    @GetMapping("/rates")
    @Operation(summary = "Tabela de taxas de cambio (publico)")
    public List<RateResponse> rates() {
        return exchangeService.rates();
    }

    @PostMapping("/quote")
    @Operation(summary = "Simula uma conversao sem executar")
    public QuoteResponse quote(@Valid @RequestBody QuoteRequest request) {
        return exchangeService.quote(request);
    }

    @PostMapping
    @Operation(summary = "Converte valor de uma conta para outra de moeda diferente")
    public ExchangeResponse exchange(
            @AuthenticationPrincipal AuthenticatedUser user,
            @Valid @RequestBody ExchangeRequest request
    ) {
        return exchangeService.exchange(user.id(), request);
    }
}