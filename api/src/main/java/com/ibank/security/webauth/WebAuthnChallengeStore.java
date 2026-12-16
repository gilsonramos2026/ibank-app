package com.ibank.security.webauth;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Guarda os desafios (challenges) WebAuthn emitidos, em memoria. Cada desafio:
 * <ul>
 *   <li>e aleatorio (32 bytes), de USO UNICO e expira em poucos segundos;</li>
 *   <li>fica preso a um proposito (registro, login, confirmacao de transferencia), a um usuario e, quando
 *       aplicavel, a uma referencia (id da transferencia) — por isso a assinatura de uma transferencia nao serve
 *       para outra.</li>
 * </ul>
 * Producao com varias instancias: troque por Redis/banco (a interface publica ja serve de contrato).
 */
public class WebAuthnChallengeStore {

    public enum Purpose { REGISTER, LOGIN, CONFIRM_TRANSFER }

    private record Entry(Purpose purpose, Long userId, Long reference, Instant expiresAt) {}

    private static final int MAX_PENDING = 10_000;

    private final SecureRandom random = new SecureRandom();
    private final ConcurrentHashMap<String, Entry> pending = new ConcurrentHashMap<>();
    private final Duration ttl;
    private final Clock clock;

    public WebAuthnChallengeStore(Duration ttl) {
        this(ttl, Clock.systemUTC());
    }

    WebAuthnChallengeStore(Duration ttl, Clock clock) {
        this.ttl = ttl;
        this.clock = clock;
    }

    /** Emite um desafio novo (base64url, sem padding). */
    public String issue(Purpose purpose, Long userId, Long reference) {
        purgeExpired();
        if (pending.size() >= MAX_PENDING) {
            throw new WebAuthnException("Too many pending challenges, try again shortly");
        }
        byte[] raw = new byte[32];
        random.nextBytes(raw);
        String challenge = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        pending.put(challenge, new Entry(purpose, userId, reference, clock.instant().plus(ttl)));
        return challenge;
    }

    /** Consome o desafio (so funciona uma vez) e confere proposito/usuario/referencia e validade. */
    public void consume(String challenge, Purpose purpose, Long userId, Long reference) {
        Entry e = challenge == null ? null : pending.remove(challenge);
        if (e == null || e.expiresAt.isBefore(clock.instant())) {
            throw new WebAuthnException("Challenge is invalid, expired or already used");
        }
        if (e.purpose != purpose || !Objects.equals(e.userId, userId) || !Objects.equals(e.reference, reference)) {
            throw new WebAuthnException("Challenge was issued for a different request");
        }
    }

    int size() {
        return pending.size();
    }

    private void purgeExpired() {
        Instant now = clock.instant();
        pending.entrySet().removeIf(en -> en.getValue().expiresAt.isBefore(now));
    }
}

