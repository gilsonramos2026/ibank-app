package com.ibank.domain.entity;

import com.ibank.domain.enums.OtpPurpose;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(
        name = "otp_tokens",
        indexes = @Index(name = "idx_otp_lookup",
                columnList = "email, purpose"))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OtpToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(name = "purpose", nullable = false, length = 20)
    private OtpPurpose purpose;

    @Column(name = "code", nullable = false, length = 6)
    private String code;

    @Column(name = "user_id")
    private Long userId;

    /** Ex.: id da transferencia que esse OTP autoriza. */
    @Column(name = "reference_id")
    private Long referenceId;

    @Builder.Default
    @Column(name = "attempts", nullable = false)
    private int attempts = 0;

    @Builder.Default
    @Column(name = "used", nullable = false)
    private boolean used = false;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = Instant.now();
        }
    }

    public boolean isExpired() {
        return this.expiresAt == null || Instant.now().isAfter(this.expiresAt);
    }

    public void incrementAttempts() {
        this.attempts++;
    }
}
