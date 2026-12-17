package com.ibank.service;

import com.ibank.domain.enums.OtpPurpose;

public interface OtpService {

    /** Gera (e invalida os anteriores) um OTP de 6 digitos. Retorna o codigo para o canal de envio. */
    String generate(String email, OtpPurpose purpose, Long userId, Long referenceId);

    /** Valida o codigo; se consume=true, marca como usado. Lanca ApiException se invalido/expirado. */
    void validate(String email, OtpPurpose purpose, Long referenceId, String code, boolean consume);
}
