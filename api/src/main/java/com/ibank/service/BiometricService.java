package com.ibank.service;

import com.ibank.dto.auth.response.AuthResponse;
import com.ibank.dto.biometric.request.AssertionPayloadRequest;
import com.ibank.dto.biometric.request.RegisterBiometricRequest;
import com.ibank.dto.biometric.response.AssertionOptionsResponse;
import com.ibank.dto.biometric.response.BiometricCredentialResponse;
import com.ibank.dto.biometric.response.RegistrationOptionsResponse;
import com.ibank.dto.transfer.response.TransferResponse;

import java.util.List;

public interface BiometricService {

    // ---- cadastro e gerenciamento (usuario logado)
    RegistrationOptionsResponse registrationOptions(Long userId);

    BiometricCredentialResponse register(Long userId, RegisterBiometricRequest request);

    List<BiometricCredentialResponse> list(Long userId);

    void remove(Long userId, Long credentialId);

    // ---- login (publico)
    AssertionOptionsResponse loginOptions(String email);

    AuthResponse login(AssertionPayloadRequest assertion);

    // ---- confirmacao de transferencia (usuario logado)
    AssertionOptionsResponse transferOptions(Long userId, Long transferId);

    TransferResponse confirmTransfer(Long userId, Long transferId, AssertionPayloadRequest assertion);
}