package com.ibank.security.webauth;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.MessageDigest;
import java.security.Signature;
import java.security.interfaces.ECPublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.ECGenParameterSpec;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Testa o verificador com um "autenticador" simulado: gera chaves reais (ES256 e RS256),
 * monta authData, clientDataJSON e attestationObject como um navegador/autenticador faria e assina.
 */
class WebAuthnVerifierTest {

    static final String RP_ID = "localhost";
    static final String ORIGIN = "http://localhost:5173";
    static final String CHALLENGE = WebAuthnVerifier.encode(
            "challenge-challenge-challenge-12".getBytes(StandardCharsets.UTF_8)
    );
    static final byte[] CRED_ID = "credential-id-0123456789".getBytes(StandardCharsets.UTF_8);

    final WebAuthnVerifier verifier = new WebAuthnVerifier(RP_ID, List.of(ORIGIN));

    // ------------------------------------------------------------------ simulador de autenticador

    static byte[] sha256(byte[] d) throws Exception {
        return MessageDigest.getInstance("SHA-256").digest(d);
    }

    static byte[] clientData(String type, String challenge, String origin) {
        return ("{\"type\":\"" + type + "\",\"challenge\":\"" + challenge + "\",\"origin\":\"" + origin
                + "\",\"crossOrigin\":false}").getBytes(StandardCharsets.UTF_8);
    }

    static byte[] authData(String rpId, int flags, long counter, byte[] attested) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        o.write(sha256(rpId.getBytes(StandardCharsets.UTF_8)));
        o.write(flags);
        o.write(new byte[] {
                (byte) (counter >> 24),
                (byte) (counter >> 16),
                (byte) (counter >> 8),
                (byte) counter
        });
        if (attested != null) {
            o.write(attested);
        }
        return o.toByteArray();
    }

    // --- CBOR (codificador mínimo apenas para o teste)
    static void head(ByteArrayOutputStream o, int major, long n) {
        if (n < 24) {
            o.write((major << 5) | (int) n);
        } else if (n < 256) {
            o.write((major << 5) | 24);
            o.write((int) n);
        } else if (n < 65536) {
            o.write((major << 5) | 25);
            o.write((int) (n >> 8));
            o.write((int) n);
        } else {
            throw new IllegalArgumentException("Valor grande demais para o codificador de teste");
        }
    }

    static void integer(ByteArrayOutputStream o, long v) {
        if (v >= 0) {
            head(o, 0, v);
        } else {
            head(o, 1, -1 - v);
        }
    }

    static void bytes(ByteArrayOutputStream o, byte[] b) throws Exception {
        head(o, 2, b.length);
        o.write(b);
    }

    static void text(ByteArrayOutputStream o, String s) throws Exception {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        head(o, 3, b.length);
        o.write(b);
    }

    static byte[] unsigned(BigInteger v, int len) {
        byte[] raw = v.toByteArray();
        byte[] out = new byte[len];
        int copy = Math.min(raw.length, len);
        System.arraycopy(raw, raw.length - copy, out, len - copy, copy);
        return out;
    }

    static byte[] coseEc(ECPublicKey k) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        head(o, 5, 5);
        integer(o, 1);
        integer(o, 2);
        integer(o, 3);
        integer(o, -7);
        integer(o, -1);
        integer(o, 1);
        integer(o, -2);
        bytes(o, unsigned(k.getW().getAffineX(), 32));
        integer(o, -3);
        bytes(o, unsigned(k.getW().getAffineY(), 32));
        return o.toByteArray();
    }

    static byte[] coseRsa(RSAPublicKey k) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        head(o, 5, 4);
        integer(o, 1);
        integer(o, 3);
        integer(o, 3);
        integer(o, -257);
        integer(o, -1);
        bytes(o, unsigned(k.getModulus(), (k.getModulus().bitLength() + 7) / 8));
        integer(o, -2);
        bytes(o, unsigned(k.getPublicExponent(), 3));
        return o.toByteArray();
    }

    static byte[] attested(byte[] credId, byte[] cose) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        o.write(new byte[16]); // aaguid
        o.write(credId.length >> 8);
        o.write(credId.length);
        o.write(credId);
        o.write(cose);
        return o.toByteArray();
    }

    static byte[] attestationObject(byte[] authData) throws Exception {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        head(o, 5, 3);
        text(o, "fmt");
        text(o, "none");
        text(o, "attStmt");
        head(o, 5, 0);
        text(o, "authData");
        bytes(o, authData);
        return o.toByteArray();
    }

    static KeyPair ecKeys() throws Exception {
        KeyPairGenerator g = KeyPairGenerator.getInstance("EC");
        g.initialize(new ECGenParameterSpec("secp256r1"));
        return g.generateKeyPair();
    }

    static KeyPair rsaKeys() throws Exception {
        KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
        g.initialize(2048);
        return g.generateKeyPair();
    }

    static byte[] sign(String alg, KeyPair kp, byte[] authData, byte[] clientData) throws Exception {
        Signature s = Signature.getInstance(alg);
        s.initSign(kp.getPrivate());
        s.update(authData);
        s.update(sha256(clientData));
        return s.sign();
    }

    /** Registra uma credencial ES256 e devolve (chaves do autenticador, resultado do servidor). */
    record Enrolled(KeyPair keys, WebAuthnVerifier.Registration reg) {}

    Enrolled enrollEc() throws Exception {
        KeyPair kp = ecKeys();
        byte[] ad = authData(RP_ID, 0x45, 0, attested(CRED_ID, coseEc((ECPublicKey) kp.getPublic())));
        var reg = verifier.verifyRegistration(
                CHALLENGE,
                clientData("webauthn.create", CHALLENGE, ORIGIN),
                attestationObject(ad)
        );
        return new Enrolled(kp, reg);
    }

    // ------------------------------------------------------------------ registro

    @Test
    void registro_es256_extraiCredencialEChave() throws Exception {
        Enrolled e = enrollEc();
        assertArrayEquals(CRED_ID, e.reg().credentialId());
        assertEquals(WebAuthnVerifier.ALG_ES256, e.reg().algorithm());
        assertArrayEquals(e.keys().getPublic().getEncoded(), e.reg().publicKey());
        assertEquals(0L, e.reg().signCount());
    }

    @Test
    void registro_rs256_eSuportado() throws Exception {
        KeyPair kp = rsaKeys();
        byte[] ad = authData(RP_ID, 0x45, 0, attested(CRED_ID, coseRsa((RSAPublicKey) kp.getPublic())));
        var reg = verifier.verifyRegistration(
                CHALLENGE,
                clientData("webauthn.create", CHALLENGE, ORIGIN),
                attestationObject(ad)
        );
        assertEquals(WebAuthnVerifier.ALG_RS256, reg.algorithm());

        byte[] cd = clientData("webauthn.get", CHALLENGE, ORIGIN);
        byte[] adGet = authData(RP_ID, 0x05, 1, null);
        long counter = verifier.verifyAssertion(
                CHALLENGE,
                reg.publicKey(),
                reg.algorithm(),
                0,
                cd,
                adGet,
                sign("SHA256withRSA", kp, adGet, cd)
        );
        assertEquals(1L, counter);
    }

    @Test
    void registro_rejeitaEntradasInvalidas() throws Exception {
        KeyPair kp = ecKeys();
        byte[] cose = coseEc((ECPublicKey) kp.getPublic());
        byte[] good = authData(RP_ID, 0x45, 0, attested(CRED_ID, cose));
        byte[] cdOk = clientData("webauthn.create", CHALLENGE, ORIGIN);

        // desafio, origem e tipo inválidos
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyRegistration("outro", cdOk, attestationObject(good)));
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyRegistration(
                        CHALLENGE,
                        clientData("webauthn.create", CHALLENGE, "https://evil.example"),
                        attestationObject(good)
                ));
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyRegistration(
                        CHALLENGE,
                        clientData("webauthn.get", CHALLENGE, ORIGIN),
                        attestationObject(good)
                ));

        // rpId de outro domínio
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyRegistration(
                        CHALLENGE,
                        cdOk,
                        attestationObject(authData("evil.example", 0x45, 0, attested(CRED_ID, cose)))
                ));

        // sem verificação de usuário (UV) / sem dados da credencial (AT)
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyRegistration(
                        CHALLENGE,
                        cdOk,
                        attestationObject(authData(RP_ID, 0x41, 0, attested(CRED_ID, cose)))
                ));
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyRegistration(
                        CHALLENGE,
                        cdOk,
                        attestationObject(authData(RP_ID, 0x05, 0, null))
                ));

        // payload inválido
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyRegistration(CHALLENGE, cdOk, new byte[] {1, 2, 3}));
    }

    @Test
    void registro_rejeitaPontoForaDaCurva() throws Exception {
        KeyPair kp = ecKeys();
        byte[] cose = coseEc((ECPublicKey) kp.getPublic());
        cose[cose.length - 1] ^= 0x01; // altera o último byte de y
        byte[] ad = authData(RP_ID, 0x45, 0, attested(CRED_ID, cose));
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyRegistration(
                        CHALLENGE,
                        clientData("webauthn.create", CHALLENGE, ORIGIN),
                        attestationObject(ad)
                ));
    }

    // ------------------------------------------------------------------ autenticacao

    @Test
    void autenticacao_assinaturaValida_retornaNovoContador() throws Exception {
        Enrolled e = enrollEc();
        byte[] cd = clientData("webauthn.get", CHALLENGE, ORIGIN);
        byte[] ad = authData(RP_ID, 0x05, 7, null);
        long counter = verifier.verifyAssertion(
                CHALLENGE,
                e.reg().publicKey(),
                e.reg().algorithm(),
                6,
                cd,
                ad,
                sign("SHA256withECDSA", e.keys(), ad, cd)
        );
        assertEquals(7L, counter);
    }

    @Test
    void autenticacao_rejeitaAdulteracaoReplayESemVerificacaoDeUsuario() throws Exception {
        Enrolled e = enrollEc();
        byte[] pk = e.reg().publicKey();
        byte[] cd = clientData("webauthn.get", CHALLENGE, ORIGIN);
        byte[] ad = authData(RP_ID, 0x05, 7, null);
        byte[] sig = sign("SHA256withECDSA", e.keys(), ad, cd);

        // assinatura adulterada
        byte[] bad = sig.clone();
        bad[bad.length - 1] ^= 0x01;
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyAssertion(CHALLENGE, pk, -7, 0, cd, ad, bad));

        // clientData adulterado
        byte[] otherCd = clientData("webauthn.get", CHALLENGE, ORIGIN).clone();
        otherCd[otherCd.length - 2] = 'X';
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyAssertion(CHALLENGE, pk, -7, 0, otherCd, ad, sig));

        // desafio incorreto
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyAssertion("outro", pk, -7, 0, cd, ad, sig));

        // contador não avançou (replay ou clone)
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyAssertion(CHALLENGE, pk, -7, 7, cd, ad, sig));

        // sem UV
        byte[] adNoUv = authData(RP_ID, 0x01, 8, null);
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyAssertion(
                        CHALLENGE,
                        pk,
                        -7,
                        0,
                        cd,
                        adNoUv,
                        sign("SHA256withECDSA", e.keys(), adNoUv, cd)
                ));

        // assinatura feita com outra chave
        KeyPair other = ecKeys();
        assertThrows(WebAuthnException.class,
                () -> verifier.verifyAssertion(
                        CHALLENGE,
                        pk,
                        -7,
                        0,
                        cd,
                        ad,
                        sign("SHA256withECDSA", other, ad, cd)
                ));
    }

    @Test
    void autenticacao_aceitaAutenticadorComContadorSempreZero() throws Exception {
        Enrolled e = enrollEc();
        byte[] cd = clientData("webauthn.get", CHALLENGE, ORIGIN);
        byte[] ad = authData(RP_ID, 0x05, 0, null);
        assertEquals(0L, verifier.verifyAssertion(
                CHALLENGE,
                e.reg().publicKey(),
                -7,
                0,
                cd,
                ad,
                sign("SHA256withECDSA", e.keys(), ad, cd)
        ));
    }

    @Test
    void autenticadorVirtual_fluxoCompleto_incrementaContador() throws Exception {
        VirtualAuthenticator device = new VirtualAuthenticator(RP_ID, ORIGIN);
        Map<String, Object> reg = device.register(CHALLENGE, "Celular de teste");
        var registered = verifier.verifyRegistration(
                CHALLENGE,
                WebAuthnVerifier.decode((String) reg.get("clientDataJSON")),
                WebAuthnVerifier.decode((String) reg.get("attestationObject"))
        );
        assertEquals(device.credentialId(), WebAuthnVerifier.encode(registered.credentialId()));

        long last = registered.signCount();
        for (int i = 0; i < 3; i++) {
            Map<String, Object> a = device.assertion(CHALLENGE);
            long now = verifier.verifyAssertion(
                    CHALLENGE,
                    registered.publicKey(),
                    registered.algorithm(),
                    last,
                    WebAuthnVerifier.decode((String) a.get("clientDataJSON")),
                    WebAuthnVerifier.decode((String) a.get("authenticatorData")),
                    WebAuthnVerifier.decode((String) a.get("signature"))
            );
            assertTrue(now > last);
            last = now;
        }
    }

    // ------------------------------------------------------------------ utilidades

    @Test
    void challengeOf_e_leituraJsonSimples() {
        byte[] cd = ("{\"type\":\"webauthn.get\", \"challenge\" : \"abc_-123\","
                + "\"origin\":\"http:\\/\\/x\",\"tokenBinding\":{\"status\":\"present\"},\"crossOrigin\":false}")
                .getBytes(StandardCharsets.UTF_8);
        assertEquals("abc_-123", WebAuthnVerifier.challengeOf(cd));
        assertEquals("http://x", WebAuthnVerifier.parseFlatJson(cd).get("origin"));
        assertEquals("false", WebAuthnVerifier.parseFlatJson(cd).get("crossOrigin"));

        assertThrows(WebAuthnException.class,
                () -> WebAuthnVerifier.challengeOf("{\"type\":\"x\"}".getBytes(StandardCharsets.UTF_8)));
        assertThrows(WebAuthnException.class,
                () -> WebAuthnVerifier.challengeOf("{\"challenge\":\"a\",\"challenge\":\"b\"}".getBytes(StandardCharsets.UTF_8)));
        assertThrows(WebAuthnException.class,
                () -> WebAuthnVerifier.challengeOf("nao e json".getBytes(StandardCharsets.UTF_8)));
        assertThrows(WebAuthnException.class,
                () -> WebAuthnVerifier.challengeOf("{\"challenge\":\"a\"} x".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void base64url_idaEVolta_eEntradaInvalida() {
        byte[] data = {(byte) 0xfb, (byte) 0xff, 0x00, 0x10};
        String enc = WebAuthnVerifier.encode(data);
        assertTrue(!enc.contains("=") && !enc.contains("+") && !enc.contains("/"));
        assertArrayEquals(data, WebAuthnVerifier.decode(enc));
        assertThrows(WebAuthnException.class, () -> WebAuthnVerifier.decode("***"));
    }

    @Test
    void cbor_rejeitaEntradaMalformadaEHostil() {
        // mapa declarando 2^32 itens, array gigante, truncado e aninhamento profundo
        assertThrows(WebAuthnException.class,
                () -> new Cbor.Reader(new byte[] {
                        (byte) 0xbb, 0x7f, (byte) 0xff, (byte) 0xff, (byte) 0xff,
                        (byte) 0xff, (byte) 0xff, (byte) 0xff, (byte) 0xff
                }, 0).read());
        assertThrows(WebAuthnException.class,
                () -> new Cbor.Reader(new byte[] {(byte) 0x99, (byte) 0xff, (byte) 0xff}, 0).read());
        assertThrows(WebAuthnException.class,
                () -> new Cbor.Reader(new byte[] {0x45, 1, 2}, 0).read());
        byte[] deep = new byte[20];
        Arrays.fill(deep, (byte) 0x81); // array de 1 elemento repetido
        assertThrows(WebAuthnException.class, () -> new Cbor.Reader(deep, 0).read());
    }
}