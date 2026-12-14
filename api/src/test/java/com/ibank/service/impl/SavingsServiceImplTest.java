package com.ibank.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.InterestRate;
import com.ibank.domain.entity.SavingsDeposit;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.AccountType;
import com.ibank.domain.enums.SavingsStatus;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.savings.request.OpenSavingsRequest;
import com.ibank.dto.savings.response.CloseSavingsResponse;
import com.ibank.dto.savings.response.SavingsResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.SavingsMapper;
import com.ibank.repository.InterestRateRepository;
import com.ibank.repository.SavingsDepositRepository;
import com.ibank.repository.UserRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import com.ibank.service.AccountService;
import com.ibank.service.LedgerService;
import com.ibank.service.MessageService;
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
class SavingsServiceImplTest {

    @Mock
    SavingsDepositRepository deposits;

    @Mock
    InterestRateRepository rates;

    @Mock
    UserRepository users;

    @Mock
    AccountService accountService;

    @Mock
    LedgerService ledger;

    @Mock
    MessageService messages;

    SavingsMapper savingsMapper = new SavingsMapper();
    SavingsServiceImpl service;
    Account account;

    @BeforeEach
    void setUp() {
        service = new SavingsServiceImpl(
                deposits, rates, users, accountService, ledger, messages, savingsMapper);
        User user = User.builder()
                .id(7L)
                .fullName("John")
                .email("john@ibank.com")
                .passwordHash("x")
                .build();
        account = Account.builder()
                .id(1L)
                .owner(user)
                .accountNumber("1000000001")
                .type(AccountType.CHECKING)
                .currency("USD")
                .balance(new BigDecimal("5000.00"))
                .build();

        lenient().when(accountService.getOwnedForUpdate(7L, 1L)).thenReturn(account);
        lenient().when(users.getReferenceById(7L)).thenReturn(user);
        lenient().when(deposits.save(any(SavingsDeposit.class))).thenAnswer(inv -> {
            SavingsDeposit d = inv.getArgument(0);
            d.setId(9L);
            return d;
        });
    }

    private SavingsDeposit deposit(LocalDate opened, LocalDate maturity) {
        SavingsDeposit d = SavingsDeposit.builder()
                .id(5L)
                .sourceAccount(account)
                .name("Trip")
                .principal(new BigDecimal("1000.00"))
                .currency("USD")
                .termMonths(6)
                .annualRate(new BigDecimal("6.00"))
                .openedAt(opened)
                .maturityDate(maturity)
                .build();
        lenient().when(deposits.findByIdAndOwnerId(5L, 7L)).thenReturn(Optional.of(d));
        return d;
    }

    @Test
    void open_debitsAccountAndCreatesDepositWithTermRate() {
        lenient().when(rates.findByTermMonths(6)).thenReturn(Optional.of(InterestRate.builder()
                .termMonths(6)
                .annualRate(new BigDecimal("5.00"))
                .minAmount(new BigDecimal("500"))
                .build()));

        SavingsResponse res = service.open(
                7L, new OpenSavingsRequest(1L, " Holiday ", new BigDecimal("1000.00"), 6));

        assertThat(res.name()).isEqualTo("Holiday");
        assertThat(res.principal()).isEqualByComparingTo("1000.00");
        assertThat(res.annualRate()).isEqualByComparingTo("5.00");
        assertThat(res.status()).isEqualTo(SavingsStatus.ACTIVE);
        assertThat(res.maturityDate()).isEqualTo(LocalDate.now().plusMonths(6));
        verify(ledger).debit(eq(account), eq(new BigDecimal("1000.00")), any(),
                eq(TransactionType.SAVINGS_DEPOSIT), any(), any(), any(), any());
    }

    @Test
    void open_unsupportedTerm_is400() {
        assertThatThrownBy(() -> service.open(
                7L, new OpenSavingsRequest(1L, "x", new BigDecimal("1000"), 7)))
                .isInstanceOf(ApiException.class)
                .satisfies(t -> assertThat(((ApiException) t).getStatus())
                        .isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void open_belowMinimumForTerm_is422() {
        lenient().when(rates.findByTermMonths(6)).thenReturn(Optional.of(InterestRate.builder()
                .termMonths(6)
                .annualRate(new BigDecimal("5.00"))
                .minAmount(new BigDecimal("500"))
                .build()));

        assertThatThrownBy(() -> service.open(
                7L, new OpenSavingsRequest(1L, "x", new BigDecimal("100"), 6)))
                .isInstanceOf(ApiException.class)
                .satisfies(t -> assertThat(((ApiException) t).getStatus())
                        .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY));
        verify(ledger, never()).debit(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void close_atMaturity_paysFullContractedInterest() {
        // 365 dias a 6% a.a. sobre 1000.00 = 60.00
        SavingsDeposit d = deposit(LocalDate.now().minusDays(366), LocalDate.now().minusDays(1));

        CloseSavingsResponse res = service.close(7L, 5L);

        assertThat(res.early()).isFalse();
        assertThat(res.interest()).isEqualByComparingTo("60.00");
        assertThat(res.payout()).isEqualByComparingTo("1060.00");
        assertThat(d.getStatus()).isEqualTo(SavingsStatus.CLOSED);
        verify(ledger).credit(eq(account), eq(new BigDecimal("1060.00")),
                eq(TransactionType.SAVINGS_WITHDRAWAL), any(), any(), any(), any());
    }

    @Test
    void close_beforeMaturity_paysOnlyReducedDemandRate() {
        // 73 dias a 0,10% a.a. sobre 1000.00 = 0.20
        SavingsDeposit d = deposit(LocalDate.now().minusDays(73), LocalDate.now().plusDays(107));

        CloseSavingsResponse res = service.close(7L, 5L);

        assertThat(res.early()).isTrue();
        assertThat(res.interest()).isEqualByComparingTo("0.20");
        assertThat(res.payout()).isEqualByComparingTo("1000.20");
        assertThat(d.getStatus()).isEqualTo(SavingsStatus.CLOSED);
    }

    @Test
    void close_alreadyClosed_isConflict() {
        SavingsDeposit d = deposit(LocalDate.now().minusDays(10), LocalDate.now().plusDays(10));
        d.setStatus(SavingsStatus.CLOSED);

        assertThatThrownBy(() -> service.close(7L, 5L))
                .isInstanceOf(ApiException.class)
                .satisfies(t -> assertThat(((ApiException) t).getStatus())
                        .isEqualTo(HttpStatus.CONFLICT));
        verify(ledger, never()).credit(any(), any(), any(), any(), any(), any(), any());
    }
}