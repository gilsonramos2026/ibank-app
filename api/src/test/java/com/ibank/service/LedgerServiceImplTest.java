package com.ibank.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.enums.AccountType;
import com.ibank.domain.enums.Direction;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.exception.ApiException;
import com.ibank.repository.AccountRepository;
import com.ibank.repository.BankTransactionRepository;
import com.ibank.service.impl.LedgerServiceImpl;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
class LedgerServiceImplTest {

    @Mock
    private AccountRepository accounts;

    @Mock
    private BankTransactionRepository transactions;

    private LedgerServiceImpl ledger;

    @BeforeEach
    void setUp() {
        ledger = new LedgerServiceImpl(accounts, transactions);
        lenient().when(accounts.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        lenient().when(transactions.save(any(BankTransaction.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private Account account(String balance) {
        return Account.builder()
                .id(1L)
                .accountNumber("1000000001")
                .type(AccountType.CHECKING)
                .currency("BRL")
                .balance(new BigDecimal(balance))
                .active(true)
                .build();
    }

    @Test
    void debit_reducesBalanceByAmountPlusFee_andRecordsTransaction() {
        Account acc = account("100.00");

        BankTransaction tx = ledger.debit(
                acc,
                new BigDecimal("40.00"),
                new BigDecimal("2.50"),
                TransactionType.TRANSFER_OUT,
                TransactionCategory.TRANSFER,
                "Aluguel",
                "Maria",
                "1000000002"
        );

        assertThat(acc.getBalance()).isEqualByComparingTo("57.50");
        assertThat(tx.getAmount()).isEqualByComparingTo("40.00");
        assertThat(tx.getFee()).isEqualByComparingTo("2.50");
        assertThat(tx.getBalanceAfter()).isEqualByComparingTo("57.50");
        assertThat(tx.getDirection()).isEqualTo(Direction.DEBIT);
        assertThat(tx.getReference()).startsWith("TX");
    }

    @Test
    void debit_withInsufficientFunds_throws422_andDoesNotTouchBalance() {
        Account acc = account("100.00");

        assertThatThrownBy(() -> ledger.debit(
                acc,
                new BigDecimal("100.00"),
                new BigDecimal("2.50"),
                TransactionType.TRANSFER_OUT,
                TransactionCategory.TRANSFER,
                "x",
                "y",
                null
        ))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getStatus()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY));

        assertThat(acc.getBalance()).isEqualByComparingTo("100.00");
        verify(transactions, never()).save(any(BankTransaction.class));
    }

    @Test
    void debit_exactBalance_isAllowed() {
        Account acc = account("100.00");

        ledger.debit(
                acc,
                new BigDecimal("100.00"),
                null,
                TransactionType.WITHDRAWAL,
                TransactionCategory.CASH,
                "Saque",
                "iBank",
                null
        );

        assertThat(acc.getBalance()).isEqualByComparingTo("0.00");
    }

    @Test
    void credit_increasesBalance_andRecordsCreditEntry() {
        Account acc = account("10.00");

        BankTransaction tx = ledger.credit(
                acc,
                new BigDecimal("25.25"),
                TransactionType.DEPOSIT,
                TransactionCategory.SALARY,
                "Salario",
                "Empresa",
                null
        );

        assertThat(acc.getBalance()).isEqualByComparingTo("35.25");
        assertThat(tx.getDirection()).isEqualTo(Direction.CREDIT);
        assertThat(tx.getBalanceAfter()).isEqualByComparingTo("35.25");
    }

    @Test
    void nonPositiveAmount_isRejectedWith400() {
        Account acc = account("10.00");

        assertThatThrownBy(() -> ledger.debit(
                acc,
                BigDecimal.ZERO,
                null,
                TransactionType.WITHDRAWAL,
                TransactionCategory.CASH,
                "x",
                "y",
                null
        ))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));

        assertThatThrownBy(() -> ledger.credit(
                acc,
                new BigDecimal("-1"),
                TransactionType.DEPOSIT,
                TransactionCategory.OTHER,
                "x",
                "y",
                null
        ))
                .isInstanceOf(ApiException.class)
                .satisfies(ex -> assertThat(((ApiException) ex).getStatus()).isEqualTo(HttpStatus.BAD_REQUEST));
    }

    @Test
    void inactiveAccount_isRejected() {
        Account acc = account("100.00");
        acc.setActive(false);

        assertThatThrownBy(() -> ledger.credit(
                acc,
                BigDecimal.TEN,
                TransactionType.DEPOSIT,
                TransactionCategory.OTHER,
                "x",
                "y",
                null
        ))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("nao esta ativa");

        assertThat(acc.getBalance()).isEqualByComparingTo("100.00");
    }
}