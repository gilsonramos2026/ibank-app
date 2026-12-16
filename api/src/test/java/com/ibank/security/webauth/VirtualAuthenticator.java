package com.ibank.security.webauth;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.interfaces.ECPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Autenticador virtual para testes: simula um autenticador de plataforma (ES256, com verificação
 * de usuário). Gera as mesmas estruturas que o navegador retornaria, assinadas de verdade,
 * permitindo testar o fluxo sem hardware biométrico.
 */
public final class VirtualAuthenticator {

    private final String rpId;
    private final String origin;
    private final byte[] credentialId;
    private final KeyPair keys;
    private long counter;

    public VirtualAuthenticator(String rpId, String origin) {
        try {
            this.rpId = rpId;
            this.origin = origin;
            this.credentialId = MessageDigest.getInstance("SHA-256")
                    .digest(("virtual-" + System.nanoTime()).getBytes(StandardCharsets.UTF_8));
            KeyPairGenerator generator = KeyPairGenerator.getInstance("EC");
            generator.initialize(new ECGenParameterSpec("secp256r1"));
            this.keys = generator.generateKeyPair();
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao inicializar o autenticador virtual", e);
        }
    }

    public String credentialId() {
        return WebAuthnVerifier.encode(credentialId);
    }

    /** Resposta simulada de navigator.credentials.create(): campos do RegisterRequest. */
    public Map<String, Object> register(String challenge, String deviceName) {
        try {
            byte[] ad = authData(0x45, 0, attestedData());
            ByteArrayOutputStream att = new ByteArrayOutputStream();
            head(att, 5, 3);
            text(att, "fmt");
            text(att, "none");
            text(att, "attStmt");
            head(att, 5, 0);
            text(att, "authData");
            bytes(att, ad);

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("clientDataJSON", WebAuthnVerifier.encode(clientData("webauthn.create", challenge)));
            out.put("attestationObject", WebAuthnVerifier.encode(att.toByteArray()));
            out.put("deviceName", deviceName);
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao gerar registro WebAuthn simulado", e);
        }
    }

    /** Resposta simulada de navigator.credentials.get(): campos do AssertionPayload. Incrementa o contador. */
    public Map<String, Object> assertion(String challenge) {
        try {
            byte[] cd = clientData("webauthn.get", challenge);
            byte[] ad = authData(0x05, ++counter, null);
            Signature signature = Signature.getInstance("SHA256withECDSA");
            signature.initSign(keys.getPrivate());
            signature.update(ad);
            signature.update(MessageDigest.getInstance("SHA-256").digest(cd));

            Map<String, Object> out = new LinkedHashMap<>();
            out.put("credentialId", credentialId());
            out.put("clientDataJSON", WebAuthnVerifier.encode(cd));
            out.put("authenticatorData", WebAuthnVerifier.encode(ad));
            out.put("signature", WebAuthnVerifier.encode(signature.sign()));
            return out;
        } catch (Exception e) {
            throw new IllegalStateException("Falha ao gerar asserção WebAuthn simulada", e);
        }
    }

    // ------------------------------------------------------------------ métodos internos

    private byte[] clientData(String type, String challenge) {
        return ("{\"type\":\"" + type + "\",\"challenge\":\"" + challenge + "\",\"origin\":\"" + origin
                + "\",\"crossOrigin\":false}").getBytes(StandardCharsets.UTF_8);
    }

    private byte[] authData(int flags, long count, byte[] attested) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(MessageDigest.getInstance("SHA-256").digest(rpId.getBytes(StandardCharsets.UTF_8)));
        out.write(flags);
        out.write(new byte[] {
                (byte) (count >> 24),
                (byte) (count >> 16),
                (byte) (count >> 8),
                (byte) count
        });
        if (attested != null) {
            out.write(attested);
        }
        return out.toByteArray();
    }

    private byte[] attestedData() throws Exception {
        ECPublicKey pub = (ECPublicKey) keys.getPublic();
        ByteArrayOutputStream cose = new ByteArrayOutputStream();
        head(cose, 5, 5);
        integer(cose, 1);
        integer(cose, 2);
        integer(cose, 3);
        integer(cose, -7);
        integer(cose, -1);
        integer(cose, 1);
        integer(cose, -2);
        bytes(cose, fixed(pub.getW().getAffineX()));
        integer(cose, -3);
        bytes(cose, fixed(pub.getW().getAffineY()));

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[16]); // aaguid zerado para autenticador virtual
        out.write(credentialId.length >> 8);
        out.write(credentialId.length);
        out.write(credentialId);
        out.write(cose.toByteArray());
        return out.toByteArray();
    }

    private static byte[] fixed(BigInteger value) {
        byte[] raw = value.toByteArray();
        byte[] out = new byte[32];
        int copyLength = Math.min(raw.length, 32);
        System.arraycopy(raw, raw.length - copyLength, out, 32 - copyLength, copyLength);
        return out;
    }

    // Codificador CBOR mínimo apenas para atender aos testes
    private static void head(ByteArrayOutputStream out, int major, long length) {
        if (length < 24) {
            out.write((major << 5) | (int) length);
        } else if (length < 256) {
            out.write((major << 5) | 24);
            out.write((int) length);
        } else {
            out.write((major << 5) | 25);
            out.write((int) (length >> 8));
            out.write((int) length);
        }
    }

    private static void integer(ByteArrayOutputStream out, long value) {
        if (value >= 0) {
            head(out, 0, value);
        } else {
            head(out, 1, -1 - value);
        }
    }

    private static void bytes(ByteArrayOutputStream out, byte[] data) throws Exception {
        head(out, 2, data.length);
        out.write(data);
    }

    private static void text(ByteArrayOutputStream out, String text) throws Exception {
        byte[] utf8 = text.getBytes(StandardCharsets.UTF_8);
        head(out, 3, utf8.length);
        out.write(utf8);
    }
}