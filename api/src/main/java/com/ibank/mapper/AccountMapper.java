package com.ibank.mapper;

import com.ibank.domain.entity.Account;
import com.ibank.dto.account.response.AccountLookupResponse;
import com.ibank.dto.account.response.AccountResponse;
import org.springframework.stereotype.Component;

@Component
public final class AccountMapper {

    private AccountMapper() {
    }

    public static AccountResponse toResponse(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getAccountNumber(),
                account.getType(),
                account.getCurrency(),
                account.getBalance(),
                account.isActive(),
                account.getCreatedAt()
        );
    }

    public static AccountLookupResponse toLookupResponse(Account account, String bankName) {
        return new AccountLookupResponse(
                account.getAccountNumber(),
                account.getOwner().getFullName(),
                account.getCurrency(),
                bankName
        );
    }
}
