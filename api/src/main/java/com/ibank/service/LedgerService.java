package com.ibank.service;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.BankTransaction;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;

import java.math.BigDecimal;

/**
 * Unico ponto que altera saldo de conta e grava lancamentos.
 * Deve ser chamado dentro de uma transacao ja aberta pelo service de negocio.
 */

public interface LedgerService {

    BankTransaction debit(
            Account account,
            BigDecimal amount,
            BigDecimal fee,
            TransactionType type,
            TransactionCategory category,
            String description,
            String counterpartName,
            String counterpartAccount);

    BankTransaction credit(
            Account account,
            BigDecimal amount,
            TransactionType type,
            TransactionCategory categoria,
            String description,
            String counterpartName,
            String counterpartAccount);

}
