package com.ibank.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ibank.TestProps;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.entity.ExchangeRate;
import com.ibank.domain.enums.AccountType;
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
import com.ibank.service.LedgerService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ExchangeServiceImplTest {

    @Mock ExchangeRateRepository rateRepository;

    @Mock
    AccountService accountService;

    @Mock
    LedgerService ledger;

    ExchangeMapper mapper;
    ExchangeServiceImpl service;

    private static ExchangeRate rate(String code, String usdRate) {
        return ExchangeRate.builder()
                .currencyCode(code)
                .currencyName(code)
                .flag("")
                .usdRate(new BigDecimal(usdRate))
                .build();
    }

    @BeforeEach
    void setUp() {
        mapper = new ExchangeMapper();
        service = new ExchangeServiceImpl(
                rateRepository,
                accountService,
                ledger,
                TestProps.props(),
                mapper
        );
        lenient().when(rateRepository.findByCurrencyCode("USD")).thenReturn(Optional.of(rate("USD", "1")));
        lenient().when(rateRepository.findByCurrencyCode("BRL")).thenReturn(Optional.of(rate("BRL", "5.40")));
        lenient().when(rateRepository.findByCurrencyCode("EUR")).thenReturn(Optional.of(rate("EUR", "0.92")));
    }

    @Test
    void convert_withoutSpread_usesMidMarketRate() {
        assertThat(service.convert(new BigDecimal("540.00"), "BRL", "USD", false))
                .isEqualByComparingTo("100.00");
    }

    @Test
    void convert_withSpread_deductsOnePercent() {
        // 100 USD * 5.40 = 540.00 ; -1% = 534.60
        assertThat(service.convert(new BigDecimal("100.00"), "USD", "BRL", true))
                .isEqualByComparingTo("534.60");
    }

    @Test
    void convert_sameCurrency_returnsSameAmount() {
        assertThat(service.convert(new BigDecimal("12.345"), "usd", "USD", true))
                .isEqualByComparingTo("12.35");
    }

    @Test
    void convert_unsupportedCurrency_throws400() {
        assertThatThrownBy(() -> service.convert(BigDecimal.TEN, "USD", "XXX", false))
                .isInstanceOf(ApiException.class)
                .satisfies(t -> assertThat(((ApiException) t).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void quote_reportsRateFeeAndConvertedAmount() {
        QuoteResponse q = service.quote(new QuoteRequest("usd", "brl", new BigDecimal("100.00")));
        assertThat(q.from()).isEqualTo("USD");
        assertThat(q.to()).isEqualTo("BRL");
        assertThat(q.converted()).isEqualByComparingTo("534.60");
        assertThat(q.fee()).isEqualByComparingTo("5.40");
        assertThat(q.rate()).isEqualByComparingTo("5.346");
    }

    @Test
    void rates_exposeBuyAndSellAroundTheMidRate() {
        when(rateRepository.findAllByOrderByCurrencyCodeAsc()).thenReturn(List.of(rate("BRL", "5.40")));
        RateResponse r = service.rates().get(0);
        assertThat(r.buy()).isEqualByComparingTo("5.3730"); // 5.40 * (1 - 0.005)
        assertThat(r.sell()).isEqualByComparingTo("5.4270"); // 5.40 * (1 + 0.005)
    }

    @Test
    void exchange_sameAccount_isRejected() {
        assertThatThrownBy(() -> service.exchange(7L, new ExchangeRequest(1L, 1L, BigDecimal.TEN)))
                .isInstanceOf(ApiException.class)
                .satisfies(t -> assertThat(((ApiException) t).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void exchange_sameCurrencyAccounts_isRejected() {
        Account a = account(1L, "USD", "1000.00");
        Account b = account(2L, "USD", "0.00");
        when(accountService.getOwnedForUpdate(7L, 1L)).thenReturn(a);
        when(accountService.getOwnedForUpdate(7L, 2L)).thenReturn(b);

        assertThatThrownBy(() -> service.exchange(7L, new ExchangeRequest(1L, 2L, BigDecimal.TEN)))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("same currency");
    }

    @Test
    void exchange_debitsSourceAndCreditsConvertedAmountToDestination() {
        Account usd = account(1L, "USD", "1000.00");
        Account eur = account(2L, "EUR", "0.00");
        when(accountService.getOwnedForUpdate(7L, 1L)).thenReturn(usd);
        when(accountService.getOwnedForUpdate(7L, 2L)).thenReturn(eur);
        when(ledger.debit(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(BankTransaction.builder().reference("TXOUT").build());

        ExchangeResponse res = service.exchange(7L, new ExchangeRequest(1L, 2L, new BigDecimal("100.00")));

        // 100 USD -> 92.00 EUR - 1% = 91.08
        assertThat(res.bought()).isEqualByComparingTo("91.08");
        assertThat(res.reference()).isEqualTo("TXOUT");
        verify(ledger).debit(
                eq(usd),
                eq(new BigDecimal("100.00")),
                any(),
                eq(TransactionType.EXCHANGE_OUT),
                any(),
                any(),
                any(),
                any()
        );
        verify(ledger).credit(
                eq(eur),
                eq(new BigDecimal("91.08")),
                eq(TransactionType.EXCHANGE_IN),
                any(),
                any(),
                any(),
                any()
        );
    }

    private static Account account(Long id, String currency, String balance) {
        return Account.builder()
                .id(id)
                .accountNumber("100000000" + id)
                .type(AccountType.CHECKING)
                .currency(currency)
                .balance(new BigDecimal(balance))
                .build();
    }
}