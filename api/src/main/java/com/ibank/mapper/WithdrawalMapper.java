package com.ibank.mapper;

import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.Branch;
import com.ibank.domain.entity.User;
import com.ibank.domain.entity.Withdrawal;
import com.ibank.dto.withdrawal.request.WithdrawalRequest;
import com.ibank.dto.withdrawal.response.WithdrawalResponse;
import org.springframework.stereotype.Component;

@Component
public class WithdrawalMapper {

    public Withdrawal toEntity(
            WithdrawalRequest request,
            User owner,
            Account account,
            Branch branch,
            String code,
            java.time.Instant expiresAt) {
        if (request == null) {
            return null;
        }
        return Withdrawal.builder()
                .owner(owner)
                .account(account)
                .branch(branch)
                .amount(request.amount())
                .currency(request.currency())
                .method(request.method())
                .code(code)
                .expiresAt(expiresAt)
                .build();
    }

    public WithdrawalResponse toResponse(Withdrawal withdrawal) {
        if (withdrawal == null) {
            return null;
        }
        Long accountId = withdrawal.getAccount() != null ? withdrawal.getAccount().getId() : null;
        Long branchId = withdrawal.getBranch() != null ? withdrawal.getBranch().getId() : null;

        return new WithdrawalResponse(
                withdrawal.getId(),
                accountId,
                branchId,
                withdrawal.getAmount(),
                withdrawal.getCurrency(),
                withdrawal.getMethod(),
                withdrawal.getCode(),
                withdrawal.getStatus(),
                withdrawal.getExpiresAt(),
                withdrawal.getCreatedAt()
        );
    }
}
