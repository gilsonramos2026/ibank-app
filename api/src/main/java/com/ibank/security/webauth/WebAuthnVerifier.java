package com.ibank.security.webauth;

import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.AlgorithmParameters;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.ECFieldFp;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.ECParameterSpec;
import java.security.spec.ECPoint;
import java.security.spec.ECPublicKeySpec;
import java.security.spec.RSAPublicKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Verificador WebAuthn (W3C Level 2) em Java puro, sem dependencias. Cobre o necessario para "login com impressao
 * digital" (passkeys de plataforma):
 * <ul>
 *   <li>registro: valida clientData, rpIdHash, flags (UP + UV + AT) e extrai a chave publica COSE (ES256 ou RS256);</li>
 *   <li>autenticacao: valida clientData, rpIdHash, flags, assinatura sobre authData||SHA-256(clientData) e o contador.</li>
 * </ul>
 * Limitacao conhecida: a declaracao de atestado (attStmt) NAO e verificada (equivale a "attestation: none"), o que e o
 * padrao recomendado para passkeys de consumo.
 */
public final class WebAuthnVerifier {

    public static final int ALG_ES256 = -7;
    public static final int ALG_RS256 = -257;

    private static final int FLAG_UP = 0x01;
    private static final int FLAG_UV = 0x04;
    private static final int FLAG_AT = 0x40;

    private static final ECParameterSpec P256 = p256();

    private final String rpId;
    private final Set<String> allowedOrigins;

    public WebAuthnVerifier(String rpId, Collection<String> allowedOrigins) {
        this.rpId = rpId;
        this.allowedOrigins = Set.copyOf(allowedOrigins);
    }

    /** Resultado de um registro valido. {@code publicKey} esta em X.509 (SubjectPublicKeyInfo). */
    public record Registration(byte[] credentialId, int algorithm, byte[] publicKey, long signCount) {}

    // ------------------------------------------------------------------ base64url

    public static byte[] decode(String base64Url) {
        try {
            return Base64.getUrlDecoder().decode(base64Url);
        } catch (IllegalArgumentException e) {
            throw new WebAuthnException("Invalid base64url value");
        }
    }

    public static String encode(byte[] data) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(data);
    }

    /** Le o campo "challenge" do clientDataJSON (o service usa para localizar o desafio emitido). */
    public static String challengeOf(byte[] clientDataJson) {
        String challenge = parseFlatJson(clientDataJson).get("challenge");
        if (challenge == null || challenge.isEmpty()) {
            throw new WebAuthnException("clientDataJSON has no challenge");
        }
        return challenge;
    }

    // ------------------------------------------------------------------ registro

    public Registration verifyRegistration(String expectedChallenge, byte[] clientDataJson, byte[] attestationObject) {
        checkClientData(clientDataJson, "webauthn.create", expectedChallenge);

        Cbor.Reader reader = new Cbor.Reader(attestationObject, 0);
        Object root = reader.read();
        if (reader.position() != attestationObject.length || !(root instanceof Map<?, ?> att)) {
            throw new WebAuthnException("Malformed attestationObject");
        }
        if (!(att.get("fmt") instanceof String) || !(att.get("authData") instanceof byte[] authData)) {
            throw new WebAuthnException("attestationObject is missing fmt/authData");
        }

        AuthData ad = parseAuthData(authData);
        if ((ad.flags & FLAG_AT) == 0) {
            throw new WebAuthnException("Attested credential data is missing");
        }
        int pos = 37;
        if (authData.length < pos + 18) {
            throw new WebAuthnException("authData too short");
        }
        pos += 16; // aaguid
        int credIdLen = ((authData[pos] & 0xff) << 8) | (authData[pos + 1] & 0xff);
        pos += 2;
        if (credIdLen == 0 || credIdLen > 1023 || authData.length < pos + credIdLen) {
            throw new WebAuthnException("Invalid credential id length");
        }
        byte[] credentialId = Arrays.copyOfRange(authData, pos, pos + credIdLen);
        pos += credIdLen;

        Object cose = new Cbor.Reader(authData, pos).read();
        if (!(cose instanceof Map<?, ?> coseKey)) {
            throw new WebAuthnException("Malformed COSE public key");
        }
        int alg = (int) number(coseKey, 3);
        byte[] publicKey = coseToX509(coseKey, alg);
        return new Registration(credentialId, alg, publicKey, ad.signCount);
    }

    // ------------------------------------------------------------------ autenticacao

    /** Valida a assertion e devolve o novo contador de assinaturas a persistir. */
    public long verifyAssertion(String expectedChallenge, byte[] publicKeyX509, int algorithm, long storedSignCount,
                                byte[] clientDataJson, byte[] authenticatorData, byte[] signature) {
        checkClientData(clientDataJson, "webauthn.get", expectedChallenge);
        AuthData ad = parseAuthData(authenticatorData);

        byte[] signed = concat(authenticatorData, sha256(clientDataJson));
        try {
            PublicKey key = KeyFactory.getInstance(algorithm == ALG_ES256 ? "EC" : "RSA")
                    .generatePublic(new X509EncodedKeySpec(publicKeyX509));
            Signature sig = Signature.getInstance(algorithm == ALG_ES256 ? "SHA256withECDSA" : "SHA256withRSA");
            sig.initVerify(key);
            sig.update(signed);
            if (!sig.verify(signature)) {
                throw new WebAuthnException("Invalid signature");
            }
        } catch (GeneralSecurityException e) {
            throw new WebAuthnException("Invalid signature");
        }

        // contador: autenticadores que sempre devolvem 0 sao aceitos; senao precisa crescer (detecta clone)
        if ((ad.signCount != 0 || storedSignCount != 0) && ad.signCount <= storedSignCount) {
            throw new WebAuthnException("Signature counter did not increase (possible cloned authenticator)");
        }
        return ad.signCount;
    }

    // ------------------------------------------------------------------ internos

    private record AuthData(int flags, long signCount) {}

    private AuthData parseAuthData(byte[] ad) {
        if (ad.length < 37) {
            throw new WebAuthnException("authData too short");
        }
        byte[] rpIdHash = Arrays.copyOfRange(ad, 0, 32);
        if (!MessageDigest.isEqual(rpIdHash, sha256(rpId.getBytes(StandardCharsets.UTF_8)))) {
            throw new WebAuthnException("rpId hash mismatch");
        }
        int flags = ad[32] & 0xff;
        if ((flags & FLAG_UP) == 0) {
            throw new WebAuthnException("User presence flag is not set");
        }
        if ((flags & FLAG_UV) == 0) {
            throw new WebAuthnException("User verification (fingerprint/PIN) flag is not set");
        }
        long counter = ((long) (ad[33] & 0xff) << 24) | ((long) (ad[34] & 0xff) << 16)
                | ((long) (ad[35] & 0xff) << 8) | (ad[36] & 0xff);
        return new AuthData(flags, counter);
    }

    private void checkClientData(byte[] clientDataJson, String expectedType, String expectedChallenge) {
        Map<String, String> cd = parseFlatJson(clientDataJson);
        if (!expectedType.equals(cd.get("type"))) {
            throw new WebAuthnException("Unexpected clientData type");
        }
        String challenge = cd.get("challenge");
        if (challenge == null || expectedChallenge == null || !MessageDigest.isEqual(
                challenge.getBytes(StandardCharsets.UTF_8), expectedChallenge.getBytes(StandardCharsets.UTF_8))) {
            throw new WebAuthnException("Challenge mismatch");
        }
        if (!allowedOrigins.contains(cd.get("origin"))) {
            throw new WebAuthnException("Origin not allowed");
        }
        if ("true".equals(cd.get("crossOrigin"))) {
            throw new WebAuthnException("Cross-origin requests are not allowed");
        }
    }

    private static byte[] coseToX509(Map<?, ?> cose, int alg) {
        long kty = number(cose, 1);
        try {
            if (kty == 2 && alg == ALG_ES256) {
                if (number(cose, -1) != 1) {
                    throw new WebAuthnException("Unsupported EC curve (only P-256)");
                }
                BigInteger x = new BigInteger(1, bytes(cose, -2));
                BigInteger y = new BigInteger(1, bytes(cose, -3));
                requireOnCurve(x, y);
                return KeyFactory.getInstance("EC").generatePublic(new ECPublicKeySpec(new ECPoint(x, y), P256))
                        .getEncoded();
            }
            if (kty == 3 && alg == ALG_RS256) {
                BigInteger n = new BigInteger(1, bytes(cose, -1));
                BigInteger e = new BigInteger(1, bytes(cose, -2));
                if (n.bitLength() < 2048) {
                    throw new WebAuthnException("RSA key too small");
                }
                return KeyFactory.getInstance("RSA").generatePublic(new RSAPublicKeySpec(n, e)).getEncoded();
            }
        } catch (GeneralSecurityException e) {
            throw new WebAuthnException("Invalid public key");
        }
        throw new WebAuthnException("Unsupported key type/algorithm (use ES256 or RS256)");
    }

    private static void requireOnCurve(BigInteger x, BigInteger y) {
        BigInteger p = ((ECFieldFp) P256.getCurve().getField()).getP();
        if (x.signum() < 0 || y.signum() < 0 || x.compareTo(p) >= 0 || y.compareTo(p) >= 0) {
            throw new WebAuthnException("EC point out of range");
        }
        BigInteger left = y.multiply(y).mod(p);
        BigInteger right = x.pow(3).add(P256.getCurve().getA().multiply(x)).add(P256.getCurve().getB()).mod(p);
        if (!left.equals(right)) {
            throw new WebAuthnException("EC point is not on the P-256 curve");
        }
    }

    private static long number(Map<?, ?> map, long key) {
        Object v = map.get(key);
        if (!(v instanceof Long l)) {
            throw new WebAuthnException("COSE key is missing numeric field " + key);
        }
        return l;
    }

    private static byte[] bytes(Map<?, ?> map, long key) {
        Object v = map.get(key);
        if (!(v instanceof byte[] b)) {
            throw new WebAuthnException("COSE key is missing byte field " + key);
        }
        return b;
    }

    private static ECParameterSpec p256() {
        try {
            AlgorithmParameters ap = AlgorithmParameters.getInstance("EC");
            ap.init(new ECGenParameterSpec("secp256r1"));
            return ap.getParameterSpec(ECParameterSpec.class);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("P-256 is not available", e);
        }
    }

    private static byte[] sha256(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(data);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    private static byte[] concat(byte[] a, byte[] b) {
        byte[] out = Arrays.copyOf(a, a.length + b.length);
        System.arraycopy(b, 0, out, a.length, b.length);
        return out;
    }

    // ------------------------------------------------------------------ JSON plano (clientDataJSON)

    /**
     * Le um objeto JSON "plano" (o clientDataJSON do navegador). Valores string viram String; numeros/booleanos viram
     * o texto cru; objetos/arrays aninhados sao ignorados. Chaves duplicadas sao rejeitadas.
     */
    static Map<String, String> parseFlatJson(byte[] bytes) {
        String s = new String(bytes, StandardCharsets.UTF_8);
        int[] p = {0};
        Map<String, String> out = new LinkedHashMap<>();
        skipWs(s, p);
        expect(s, p, '{');
        skipWs(s, p);
        if (peek(s, p) == '}') {
            p[0]++;
        } else {
            while (true) {
                skipWs(s, p);
                String key = readString(s, p);
                skipWs(s, p);
                expect(s, p, ':');
                skipWs(s, p);
                String value;
                char c = peek(s, p);
                if (c == '"') {
                    value = readString(s, p);
                } else if (c == '{' || c == '[') {
                    skipBalanced(s, p);
                    value = "{}";
                } else {
                    int start = p[0];
                    while (p[0] < s.length() && ",}".indexOf(s.charAt(p[0])) < 0
                            && !Character.isWhitespace(s.charAt(p[0]))) {
                        p[0]++;
                    }
                    value = s.substring(start, p[0]);
                    if (value.isEmpty()) throw new WebAuthnException("Malformed clientDataJSON");
                }
                if (out.put(key, value) != null) {
                    throw new WebAuthnException("Duplicate key in clientDataJSON");
                }
                skipWs(s, p);
                char next = peek(s, p);
                p[0]++;
                if (next == '}') break;
                if (next != ',') throw new WebAuthnException("Malformed clientDataJSON");
            }
        }
        skipWs(s, p);
        if (p[0] != s.length()) throw new WebAuthnException("Trailing data in clientDataJSON");
        return out;
    }

    private static char peek(String s, int[] p) {
        if (p[0] >= s.length()) throw new WebAuthnException("Malformed clientDataJSON");
        return s.charAt(p[0]);
    }

    private static void expect(String s, int[] p, char c) {
        if (peek(s, p) != c) throw new WebAuthnException("Malformed clientDataJSON");
        p[0]++;
    }

    private static void skipWs(String s, int[] p) {
        while (p[0] < s.length() && Character.isWhitespace(s.charAt(p[0]))) p[0]++;
    }

    private static String readString(String s, int[] p) {
        expect(s, p, '"');
        StringBuilder sb = new StringBuilder();
        while (true) {
            char c = peek(s, p);
            p[0]++;
            if (c == '"') return sb.toString();
            if (c != '\\') {
                sb.append(c);
                continue;
            }
            char e = peek(s, p);
            p[0]++;
            switch (e) {
                case '"', '\\', '/' -> sb.append(e);
                case 'b' -> sb.append('\b');
                case 'f' -> sb.append('\f');
                case 'n' -> sb.append('\n');
                case 'r' -> sb.append('\r');
                case 't' -> sb.append('\t');
                case 'u' -> {
                    if (p[0] + 4 > s.length()) throw new WebAuthnException("Malformed clientDataJSON");
                    try {
                        sb.append((char) Integer.parseInt(s.substring(p[0], p[0] + 4), 16));
                    } catch (NumberFormatException ex) {
                        throw new WebAuthnException("Malformed clientDataJSON");
                    }
                    p[0] += 4;
                }
                default -> throw new WebAuthnException("Malformed clientDataJSON");
            }
        }
    }

    private static void skipBalanced(String s, int[] p) {
        int depth = 0;
        while (true) {
            char c = peek(s, p);
            if (c == '"') {
                readString(s, p);
                continue;
            }
            p[0]++;
            if (c == '{' || c == '[') depth++;
            if (c == '}' || c == ']') {
                depth--;
                if (depth == 0) return;
            }
        }
    }
}

