package com.ibank.domain.entity;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.*;

/**
 * Credencial WebAuthn (impressao digital/Face ID/Windows Hello) de um usuario. A chave PRIVADA nunca sai do
 * dispositivo; aqui guardamos apenas a chave publica, o contador de assinaturas e o nome do aparelho.
 */
@Entity
@Table(name = "biometric_credentials", indexes = @Index(name = "idx_biometric_user", columnList = "user_id"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BiometricCredential {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Id simples (sem associacao LAZY): o BiometricService roda fora de transacao. */
    @Column(nullable = false)
    private Long userId;

    /** credentialId em base64url. */
    @Column(nullable = false, unique = true, length = 1400)
    private String credentialId;

    /** Chave publica em X.509 (SubjectPublicKeyInfo), base64url. */
    @Column(nullable = false, length = 2048)
    private String publicKey;

    /** Algoritmo COSE: -7 (ES256) ou -257 (RS256). */
    @Column(nullable = false)
    private int algorithm;

    @Column(nullable = false)
    private long signCount;

    @Column(nullable = false, length = 60)
    private String deviceName;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant lastUsedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}