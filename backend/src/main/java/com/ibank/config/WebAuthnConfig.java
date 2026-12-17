package com.ibank.config;

import java.time.Duration;
import java.util.List;

import com.ibank.security.webauth.WebAuthnChallengeStore;
import com.ibank.security.webauth.WebAuthnVerifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** As classes em security.webauthn são Java puro (sem Spring); aqui elas são registradas como beans. */
@Configuration
public class WebAuthnConfig {

    @Bean
    public WebAuthnVerifier webAuthnVerifier(AppProperties props) {
        String rpId = (props.webauthn() != null && props.webauthn().rpId() != null && !props.webauthn().rpId().isBlank())
                ? props.webauthn().rpId()
                : "localhost";

        List<String> allowedOrigins = (props.cors() != null && props.cors().allowedOrigins() != null && !props.cors().allowedOrigins().isEmpty())
                ? props.cors().allowedOrigins()
                : List.of("http://localhost:3000", "http://localhost:5173");

        return new WebAuthnVerifier(rpId, allowedOrigins);
    }

    @Bean
    public WebAuthnChallengeStore webAuthnChallengeStore() {
        return new WebAuthnChallengeStore(Duration.ofMinutes(5));
    }
}