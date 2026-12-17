package com.ibank.service.impl;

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
import com.ibank.domain.entity.BillInvoice;
import com.ibank.domain.entity.OtpToken;
import com.ibank.domain.enums.AccountType;
import com.ibank.domain.enums.BillType;
import com.ibank.domain.enums.OtpPurpose;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.bill.request.PayBillRequest;
import com.ibank.dto.bill.response.InvoiceResponse;
import com.ibank.dto.bill.response.PayBillResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.BillMapper;
import com.ibank.repository.BillInvoiceRepository;
import com.ibank.repository.OtpTokenRepository;
import com.ibank.service.AccountService;
import com.ibank.service.LedgerService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BillAndOtpServiceTest {

    private static void assertApi(ThrowingCallable call, HttpStatus status) {
        assertThatThrownBy(call)
                .isInstanceOf(ApiException.class)
                .satisfies(t -> assertThat(((ApiException) t).getStatus()).isEqualTo(status));
    }

    // ================================================================== BILLS
    @Nested
    class Bills {

        @Mock
        BillInvoiceRepository invoices;

        @Mock
        AccountService accountService;

        @Mock
        LedgerService ledger;

        private final BillMapper billMapper = new BillMapper();

        BillServiceImpl service;
        Account account;
        BillInvoice invoice;

        @BeforeEach
        void setUp() {
            service = new BillServiceImpl(invoices, accountService, ledger, billMapper);
            account = Account.builder()
                    .id(1L)
                    .accountNumber("1000000001")
                    .type(AccountType.CHECKING)
                    .currency("USD")
                    .balance(new BigDecimal("500.00"))
                    .build();

            invoice = BillInvoice.builder()
                    .id(3L)
                    .type(BillType.TV)
                    .customerCode("TV33009")
                    .customerName("John")
                    .address("25 Main Street")
                    .provider("CableMax TV")
                    .period("2026-12")
                    .amount(new BigDecimal("79.00"))
                    .fee(new BigDecimal("0.00"))
                    .currency("USD")
                    .dueDate(LocalDate.now().plusDays(5))
                    .build();

            lenient().when(accountService.getOwnedForUpdate(7L, 1L)).thenReturn(account);
            lenient().when(invoices.lockById(3L)).thenReturn(Optional.of(invoice));
            lenient().when(ledger.debit(any(), any(), any(), any(), any(), any(), any(), any()))
                    .thenReturn(BankTransaction.builder().reference("TXBILL").build());
        }

        @Test
        void lookup_knownCustomerCode_returnsInvoiceWithTotal() {
            lenient().when(invoices.findFirstByTypeAndCustomerCodeIgnoreCaseOrderByDueDateDesc(
                            eq(BillType.TV), any()))
                    .thenReturn(Optional.of(invoice));

            InvoiceResponse res = service.lookup(BillType.TV, " TV33009 ");
            assertThat(res.customerName()).isEqualTo("John");
            assertThat(res.total()).isEqualByComparingTo("79.00");
            assertThat(res.paid()).isFalse();
        }

        @Test
        void lookup_unknownCode_is404() {
            assertApi(() -> service.lookup(BillType.GAS, "NOPE"), HttpStatus.NOT_FOUND);
        }

        @Test
        void pay_debitsAccountAndMarksInvoicePaid() {
            PayBillResponse res = service.pay(7L, new PayBillRequest(3L, 1L));
            assertThat(res.reference()).isEqualTo("TXBILL");
            assertThat(res.invoice().paid()).isTrue();
            assertThat(invoice.isPaid()).isTrue();
            assertThat(invoice.getPaidAt()).isNotNull();
            verify(ledger).debit(
                    eq(account),
                    eq(new BigDecimal("79.00")),
                    eq(new BigDecimal("0.00")),
                    eq(TransactionType.BILL_PAYMENT),
                    eq(TransactionCategory.BILLS),
                    any(),
                    any(),
                    any()
            );
        }

        @Test
        void pay_alreadyPaid_isConflictAndNeverDebits() {
            invoice.setPaid(true);
            assertApi(() -> service.pay(7L, new PayBillRequest(3L, 1L)), HttpStatus.CONFLICT);
            verify(ledger, never()).debit(any(), any(), any(), any(), any(), any(), any(), any());
        }

        @Test
        void pay_withAccountInAnotherCurrency_is422() {
            account.setCurrency("EUR");
            assertApi(() -> service.pay(7L, new PayBillRequest(3L, 1L)), HttpStatus.UNPROCESSABLE_ENTITY);
            assertThat(invoice.isPaid()).isFalse();
        }
    }

    // ==================================================================== OTP
    @Nested
    class Otp {

        @Mock
        OtpTokenRepository repository;

        OtpServiceImpl service;

        @BeforeEach
        void setUp() {
            service = new OtpServiceImpl(repository, TestProps.props());
        }

        private OtpToken token(String code, Instant expiresAt) {
            OtpToken t = OtpToken.builder()
                    .email("a@b.com")
                    .purpose(OtpPurpose.TRANSFER)
                    .code(code)
                    .referenceId(10L)
                    .expiresAt(expiresAt)
                    .build();
            lenient().when(repository.findFirstByEmailAndPurposeAndReferenceIdAndUsedFalseOrderByIdDesc(
                    "a@b.com", OtpPurpose.TRANSFER, 10L)).thenReturn(Optional.of(t));
            return t;
        }

        @Test
        void generate_createsSixDigitCode_andInvalidatesPreviousOpenCodes() {
            OtpToken old = OtpToken.builder()
                    .email("a@b.com")
                    .purpose(OtpPurpose.TRANSFER)
                    .code("111111")
                    .referenceId(10L)
                    .expiresAt(Instant.now().plusSeconds(60))
                    .build();
            lenient().when(repository.findByEmailAndPurposeAndReferenceIdAndUsedFalse(
                    "a@b.com", OtpPurpose.TRANSFER, 10L)).thenReturn(List.of(old));

            String code = service.generate("A@B.com", OtpPurpose.TRANSFER, 7L, 10L);
            assertThat(code).matches("\\d{6}");
            assertThat(old.isUsed()).isTrue();

            ArgumentCaptor<OtpToken> saved = ArgumentCaptor.forClass(OtpToken.class);
            verify(repository).save(saved.capture());
            assertThat(saved.getValue().getEmail()).isEqualTo("a@b.com");
            assertThat(saved.getValue().getCode()).isEqualTo(code);
            assertThat(saved.getValue().getExpiresAt()).isAfter(Instant.now());
        }

        @Test
        void validate_correctCode_consumesTokenOnlyWhenAsked() {
            OtpToken t = token("123456", Instant.now().plusSeconds(60));
            service.validate("A@B.com", OtpPurpose.TRANSFER, 10L, "123456", false);
            assertThat(t.isUsed()).isFalse();

            service.validate("a@b.com", OtpPurpose.TRANSFER, 10L, "123456", true);
            assertThat(t.isUsed()).isTrue();
        }

        @Test
        void validate_wrongCode_incrementsAttemptsAndFails() {
            OtpToken t = token("123456", Instant.now().plusSeconds(60));
            assertApi(() -> service.validate("a@b.com", OtpPurpose.TRANSFER, 10L, "000000", true),
                    HttpStatus.BAD_REQUEST);
            assertThat(t.getAttempts()).isEqualTo(1);
            assertThat(t.isUsed()).isFalse();
        }

        @Test
        void validate_expiredCode_failsAndBurnsToken() {
            OtpToken t = token("123456", Instant.now().minusSeconds(1));
            assertApi(() -> service.validate("a@b.com", OtpPurpose.TRANSFER, 10L, "123456", true),
                    HttpStatus.BAD_REQUEST);
            assertThat(t.isUsed()).isTrue();
        }

        @Test
        void validate_afterFiveFailedAttempts_blocksEvenTheCorrectCode() {
            OtpToken t = token("123456", Instant.now().plusSeconds(60));
            t.setAttempts(5);
            assertThatThrownBy(() -> service.validate("a@b.com", OtpPurpose.TRANSFER, 10L, "123456", true))
                    .isInstanceOf(ApiException.class)
                    .hasMessageContaining("Too many attempts");
            assertThat(t.isUsed()).isTrue();
        }

        @Test
        void validate_withoutOpenToken_fails() {
            assertApi(() -> service.validate("a@b.com", OtpPurpose.TRANSFER, 10L, "123456", true),
                    HttpStatus.BAD_REQUEST);
        }
    }
}