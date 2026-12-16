package com.ibank.service;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.AccountType;
import com.ibank.dto.account.request.CreateAccountRequest;
import com.ibank.dto.account.response.AccountLookupResponse;
import com.ibank.dto.account.response.AccountResponse;
import com.ibank.dto.auth.response.AuthResponse;

import java.util.List;

public interface AccountService {

    List<AccountResponse> list(Long userId);

    AccountResponse create(Long userId, CreateAccountRequest request);

    AccountResponse get(Long userId, Long accountId);

    /** Encerra a conta (somente com saldo zero). */
    AccountResponse close(Long userId, Long accountId);

    AccountLookupResponse lookup(String accountNumber);

    // ---- uso interno entre services ----

    Account openAccount(User owner, AccountType type, String currency);

    Account getOwned(Long userId, Long accountId);

    /** Retorna a conta ja bloqueada (SELECT ... FOR UPDATE) para alterar saldo. */
    Account getOwnedForUpdate(Long userId, Long accountId);

}