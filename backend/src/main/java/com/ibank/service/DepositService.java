package com.ibank.service;

import com.ibank.dto.deposit.request.DepositRequest;
import com.ibank.dto.deposit.response.DepositResponse;
import java.util.List;

public interface DepositService {

    /** Credita o valor na conta do usuario (via LedgerService) e registra o deposito. */
    DepositResponse deposit(Long userId, DepositRequest request);

    /** Ultimos depositos do usuario (mais recentes primeiro). */
    List<DepositResponse> list(Long userId);
}
