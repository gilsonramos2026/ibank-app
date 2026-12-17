package com.ibank.service;

import com.ibank.dto.withdrawal.request.WithdrawalRequest;
import com.ibank.dto.withdrawal.response.WithdrawalResponse;

import java.util.List;

public interface WithdrawalService {

    WithdrawalResponse create(Long userId, WithdrawalRequest request);

    List<WithdrawalResponse> list(Long userId);

    /** Cancela um saque ainda READY e devolve o valor para a conta. */
    WithdrawalResponse cancel(Long userId, Long withdrawalId);
}

