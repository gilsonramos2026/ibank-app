package com.ibank.security.webauth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class WebAuthnChallengeStoreTest {

    /** Relogio controlavel para testar expiracao sem dormir. */
    static class MutableClock extends Clock {
        Instant now = Instant.parse("2026-12-01T10:00:00Z");
        @Override public java.time.ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(java.time.ZoneId zone) { return this; }
        @Override public Instant instant() { return now; }
    }

    final MutableClock clock = new MutableClock();
    final WebAuthnChallengeStore store = new WebAuthnChallengeStore(Duration.ofSeconds(120), clock);

    @Test
    void challengeIsRandomAndSingleUse() {
        String a = store.issue(WebAuthnChallengeStore.Purpose.LOGIN, 1L, null);
        String b = store.issue(WebAuthnChallengeStore.Purpose.LOGIN, 1L, null);
        assertTrue(!a.equals(b));
        assertEquals(43, a.length()); // 32 bytes em base64url sem padding

        store.consume(a, WebAuthnChallengeStore.Purpose.LOGIN, 1L, null);
        assertThrows(WebAuthnException.class, () -> store.consume(a, WebAuthnChallengeStore.Purpose.LOGIN, 1L, null)); // replay
    }

    @Test
    void challengeIsBoundToPurposeUserAndReference() {
        String c = store.issue(WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, 1L, 10L);
        assertThrows(WebAuthnException.class, () -> store.consume(c, WebAuthnChallengeStore.Purpose.LOGIN, 1L, 10L));
        String d = store.issue(WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, 1L, 10L);
        assertThrows(WebAuthnException.class, () -> store.consume(d, WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, 2L, 10L)); // outro usuario
        String e = store.issue(WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, 1L, 10L);
        assertThrows(WebAuthnException.class, () -> store.consume(e, WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, 1L, 11L)); // outra transferencia
        String ok = store.issue(WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, 1L, 10L);
        store.consume(ok, WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, 1L, 10L);
    }

    @Test
    void expiredAndUnknownChallengesAreRejected() {
        String c = store.issue(WebAuthnChallengeStore.Purpose.REGISTER, 1L, null);
        clock.now = clock.now.plusSeconds(121);
        assertThrows(WebAuthnException.class, () -> store.consume(c, WebAuthnChallengeStore.Purpose.REGISTER, 1L, null));
        assertThrows(WebAuthnException.class, () -> store.consume("nao-existe", WebAuthnChallengeStore.Purpose.REGISTER, 1L, null));
        assertThrows(WebAuthnException.class, () -> store.consume(null, WebAuthnChallengeStore.Purpose.REGISTER, 1L, null));
    }

    @Test
    void expiredEntriesArePurgedOnIssue() {
        store.issue(WebAuthnChallengeStore.Purpose.LOGIN, 1L, null);
        store.issue(WebAuthnChallengeStore.Purpose.LOGIN, 2L, null);
        assertEquals(2, store.size());
        clock.now = clock.now.plusSeconds(500);
        store.issue(WebAuthnChallengeStore.Purpose.LOGIN, 3L, null);
        assertEquals(1, store.size());
    }
}
