package com.ibank.service;

import com.ibank.dto.transfer.request.TransferRequest;
import com.ibank.dto.transfer.response.TransferResponse;

public interface TransferService {

    /** Passo 1: valida e cria a transferência PENDING + OTP. */
    TransferResponse initiate(Long userId, TransferRequest request);

    /** Passo 2: confirma com o OTP e move o dinheiro. */
    TransferResponse confirm(Long userId, Long transferId, String otp);

    TransferResponse resendOtp(Long userId, Long transferId);

    TransferResponse cancel(Long userId, Long transferId);

    TransferResponse get(Long userId, Long transferId);
}
