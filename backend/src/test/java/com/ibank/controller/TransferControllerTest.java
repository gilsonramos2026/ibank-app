package com.ibank.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.ibank.TestProps;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.entity.Transfer;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.AccountType;
import com.ibank.domain.enums.OtpPurpose;
import com.ibank.domain.enums.TransactionType;
import com.ibank.domain.enums.TransferStatus;
import com.ibank.dto.transfer.request.TransferRequest;
import com.ibank.dto.transfer.response.TransferResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.TransferMapper;
import com.ibank.repository.AccountRepository;
import com.ibank.repository.BeneficiaryRepository;
import com.ibank.repository.TransferRepository;
import com.ibank.service.AccountService;
import com.ibank.service.LedgerService;
import com.ibank.service.MessageService;
import com.ibank.service.OtpService;
import com.ibank.service.impl.TransferServiceImpl;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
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
class TransferServiceImplTest {

    @Mock
    TransferRepository transfers;

    @Mock
    AccountRepository accounts;

    @Mock
    BeneficiaryRepository beneficiaries;

    @Mock
    AccountService accountService;

    @Mock
    LedgerService ledger;

    @Mock
    OtpService otpService;

    @Mock
    MessageService messages;

    TransferMapper mapper;
    TransferServiceImpl service;
    Account from;
    Account dest;

    @BeforeEach
    void setUp() {
        mapper = new TransferMapper();
        service = new TransferServiceImpl(
                transfers,
                accounts,
                beneficiaries,
                accountService,
                ledger,
                otpService,
                messages,
                mapper,
                TestProps.props()
        );

        User john = User.builder()
                .id(7L)
                .fullName("John Smith")
                .email("john@ibank.com")
                .passwordHash("x")
                .build();
        User mary = User.builder()
                .id(8L)
                .fullName("Mary Johnson")
                .email("mary@ibank.com")
                .passwordHash("x")
                .build();

        from = Account.builder()
                .id(1L)
                .owner(john)
                .accountNumber("1000000001")
                .type(AccountType.CHECKING)
                .currency("USD")
                .balance(new BigDecimal("1000.00"))
                .build();
        dest = Account.builder()
                .id(2L)
                .owner(mary)
                .accountNumber("1000000002")
                .type(AccountType.CHECKING)
                .currency("USD")
                .balance(new BigDecimal("0.00"))
                .build();

        lenient().when(accountService.getOwned(7L, 1L)).thenReturn(from);
        lenient().when(accounts.findByAccountNumber("1000000002")).thenReturn(Optional.of(dest));
        lenient().when(accounts.lockById(1L)).thenReturn(Optional.of(from));
        lenient().when(accounts.lockById(2L)).thenReturn(Optional.of(dest));
        lenient().when(transfers.save(any(Transfer.class))).thenAnswer(inv -> {
            Transfer t = inv.getArgument(0);
            t.setId(10L);
            return t;
        });
        lenient().when(otpService.generate(any(), any(), any(), any())).thenReturn("123456");
        lenient().when(ledger.debit(any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(BankTransaction.builder().reference("TX1").build());
    }

    private static void assertApi(ThrowingCallable call, HttpStatus status) {
        assertThatThrownBy(call)
                .isInstanceOf(ApiException.class)
                .satisfies(t -> assertThat(((ApiException) t).getStatus()).isEqualTo(status));
    }

    private TransferRequest internal(String amount) {
        return new TransferRequest(1L, "1000000002", null, null, new BigDecimal(amount), "Lunch", false);
    }

    private Transfer pending(boolean external) {
        Transfer t = Transfer.builder()
                .id(10L)
                .reference("TF1")
                .fromAccount(from)
                .toAccountNumber(external ? "7788990011" : "1000000002")
                .recipientName(external ? "Bob" : "Mary Johnson")
                .bankName(external ? "Chase" : "iBank")
                .amount(new BigDecimal("100.00"))
                .fee(external ? new BigDecimal("2.50") : BigDecimal.ZERO)
                .externalBank(external)
                .expiresAt(Instant.now().plusSeconds(300))
                .build();
        lenient().when(transfers.findByIdAndFromAccountOwnerId(10L, 7L)).thenReturn(Optional.of(t));
        return t;
    }

    // ---------------------------------------------------------------- initiate

    @Test
    void initiate_internalTransfer_createsPendingTransferAndOtp() {
        TransferResponse res = service.initiate(7L, internal("100.00"));
        assertThat(res.status()).isEqualTo(TransferStatus.PENDING);
        assertThat(res.devOtp()).isEqualTo("123456");
        assertThat(res.fee()).isEqualByComparingTo("0");
        assertThat(res.total()).isEqualByComparingTo("100.00");
        assertThat(res.recipientName()).isEqualTo("Mary Johnson");
        assertThat(res.externalBank()).isFalse();
        verify(otpService).generate(eq("john@ibank.com"), eq(OtpPurpose.TRANSFER), eq(7L), eq(10L));
        // nada de dinheiro se move no passo 1
        verify(ledger, never()).debit(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void initiate_externalTransfer_appliesFixedFee() {
        TransferResponse res = service.initiate(
                7L,
                new TransferRequest(1L, "7788990011", "Chase", "Bob", new BigDecimal("50.00"), null, true)
        );
        assertThat(res.externalBank()).isTrue();
        assertThat(res.fee()).isEqualByComparingTo("2.50");
        assertThat(res.total()).isEqualByComparingTo("52.50");
        assertThat(res.recipientName()).isEqualTo("Bob");
    }

    @Test
    void initiate_toSameAccount_isRejected() {
        assertApi(
                () -> service.initiate(
                        7L,
                        new TransferRequest(1L, "1000000001", null, null, BigDecimal.TEN, null, false)
                ),
                HttpStatus.BAD_REQUEST
        );
    }

    @Test
    void initiate_aboveLimit_isRejected() {
        assertApi(() -> service.initiate(7L, internal("10000.01")), HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    void initiate_balanceDoesNotCoverAmountPlusFee_isRejected() {
        assertApi(
                () -> service.initiate(
                        7L,
                        new TransferRequest(1L, "7788990011", "Chase", "Bob", new BigDecimal("999.00"), null, false)
                ),
                HttpStatus.UNPROCESSABLE_ENTITY
        );
    }

    @Test
    void initiate_externalWithoutRecipientName_isRejected() {
        assertApi(
                () -> service.initiate(
                        7L,
                        new TransferRequest(1L, "7788990011", "Chase", null, BigDecimal.TEN, null, false)
                ),
                HttpStatus.BAD_REQUEST
        );
    }

    @Test
    void initiate_internalWithDifferentCurrency_isRejected() {
        dest.setCurrency("EUR");
        assertApi(() -> service.initiate(7L, internal("10.00")), HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    void initiate_unknownInternalAccount_is404() {
        lenient().when(accounts.findByAccountNumber("1000000002")).thenReturn(Optional.empty());
        assertApi(() -> service.initiate(7L, internal("10.00")), HttpStatus.NOT_FOUND);
    }

    // ----------------------------------------------------------------- confirm

    @Test
    void confirm_internalTransfer_debitsSourceCreditsDestinationAndCompletes() {
        Transfer t = pending(false);
        TransferResponse res = service.confirm(7L, 10L, "123456");
        assertThat(res.status()).isEqualTo(TransferStatus.COMPLETED);
        assertThat(res.transactionReference()).isEqualTo("TX1");
        assertThat(t.getCompletedAt()).isNotNull();
        verify(otpService).validate(
                eq("john@ibank.com"),
                eq(OtpPurpose.TRANSFER),
                eq(10L),
                eq("123456"),
                eq(true)
        );
        verify(ledger).debit(
                eq(from),
                eq(new BigDecimal("100.00")),
                any(),
                eq(TransactionType.TRANSFER_OUT),
                any(),
                any(),
                any(),
                any()
        );
        verify(ledger).credit(
                eq(dest),
                eq(new BigDecimal("100.00")),
                eq(TransactionType.TRANSFER_IN),
                any(),
                any(),
                any(),
                any()
        );
    }

    @Test
    void confirm_externalTransfer_onlyDebitsSource() {
        pending(true);
        TransferResponse res = service.confirm(7L, 10L, "123456");
        assertThat(res.status()).isEqualTo(TransferStatus.COMPLETED);
        verify(ledger).debit(
                eq(from),
                eq(new BigDecimal("100.00")),
                eq(new BigDecimal("2.50")),
                eq(TransactionType.TRANSFER_OUT),
                any(),
                any(),
                any(),
                any()
        );
        verify(ledger, never()).credit(any(), any(), any(), any(), any(), any(), any());
    }

    /**
     * Regressão: confirm() usa noRollbackFor=ApiException. Se a conta destino foi desativada depois
     * do passo 1, a falha precisa acontecer ANTES do débito, senão o débito seria commitado sem o
     * crédito correspondente.
     */
    @Test
    void confirm_destinationBecameInactive_failsBeforeAnyMoneyMovement() {
        pending(false);
        dest.setActive(false);
        assertApi(() -> service.confirm(7L, 10L, "123456"), HttpStatus.UNPROCESSABLE_ENTITY);
        verify(ledger, never()).debit(any(), any(), any(), any(), any(), any(), any(), any());
        verify(ledger, never()).credit(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void confirm_expiredTransfer_isMarkedExpiredAndOtpIsNotChecked() {
        Transfer t = pending(false);
        t.setExpiresAt(Instant.now().minusSeconds(5));
        assertApi(() -> service.confirm(7L, 10L, "123456"), HttpStatus.UNPROCESSABLE_ENTITY);
        assertThat(t.getStatus()).isEqualTo(TransferStatus.EXPIRED);
        verify(otpService, never()).validate(any(), any(), any(), any(), eq(true));
    }

    @Test
    void confirm_alreadyCompleted_isConflict() {
        Transfer t = pending(false);
        t.setStatus(TransferStatus.COMPLETED);
        assertApi(() -> service.confirm(7L, 10L, "123456"), HttpStatus.CONFLICT);
        verify(ledger, never()).debit(any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void confirm_transferOfAnotherUser_is404() {
        lenient().when(transfers.findByIdAndFromAccountOwnerId(10L, 99L)).thenReturn(Optional.empty());
        assertApi(() -> service.confirm(99L, 10L, "123456"), HttpStatus.NOT_FOUND);
    }

    // ------------------------------------------------------------ cancel/resend

    @Test
    void cancel_pendingTransfer_becomesCancelled() {
        Transfer t = pending(false);
        TransferResponse res = service.cancel(7L, 10L);
        assertThat(res.status()).isEqualTo(TransferStatus.CANCELLED);
        assertThat(t.getStatus()).isEqualTo(TransferStatus.CANCELLED);
    }

    @Test
    void resendOtp_generatesNewCodeForPendingTransfer() {
        pending(false);
        TransferResponse res = service.resendOtp(7L, 10L);
        assertThat(res.devOtp()).isEqualTo("123456");
        verify(otpService).generate(eq("john@ibank.com"), eq(OtpPurpose.TRANSFER), eq(7L), eq(10L));
    }
}