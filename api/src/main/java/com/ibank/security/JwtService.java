package com.ibank.security;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.User;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    public static final String TYPE_ACCESS = "access";
    public static final String TYPE_REFRESH = "refresh";

    private final SecretKey key;
    private final AppProperties.Jwt cfg;

    public JwtService(AppProperties props) {
        this.cfg = props.jwt();
        this.key = Keys.hmacShaKeyFor(cfg.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(User user) {
        return build(user, TYPE_ACCESS, Duration.ofMinutes(cfg.accessExpirationMinutes()));
    }

    public String generateRefreshToken(User user) {
        return build(user, TYPE_REFRESH, Duration.ofDays(cfg.refreshExpirationDays()));
    }

    public long accessExpiresInSeconds() {
        return Duration.ofMinutes(cfg.accessExpirationMinutes()).toSeconds();
    }

    /** Valida assinatura e expiracao; lanca JwtException se invalido. */
    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public AuthenticatedUser toPrincipal(Claims claims) {
        Object rawUid = claims.get("uid");
        if (!(rawUid instanceof Number number)) {
            throw new IllegalArgumentException("Invalid or missing uid claim");
        }
        String role = claims.get("role", String.class);
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("Missing role claim");
        }
        return new AuthenticatedUser(number.longValue(), claims.getSubject(), role);
    }

    private String build(User user, String type, Duration ttl) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(user.getEmail())
                .claim("uid", user.getId())
                .claim("role", user.getRole().name())
                .claim("type", type)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(ttl)))
                .signWith(key)
                .compact();
    }
}
