package com.ibank.security.webauth;

/** Falha na verificacao de uma resposta WebAuthn (registro ou autenticacao). */
public class WebAuthnException extends RuntimeException {

    public WebAuthnException(String message) {
        super(message);
    }
}
