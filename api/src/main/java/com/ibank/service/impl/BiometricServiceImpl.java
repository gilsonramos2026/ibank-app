package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.BiometricCredential;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.TransferStatus;
import com.ibank.dto.auth.response.AuthResponse;
import com.ibank.dto.biometric.request.AssertionPayloadRequest;
import com.ibank.dto.biometric.request.RegisterBiometricRequest;
import com.ibank.dto.biometric.response.AssertionOptionsResponse;
import com.ibank.dto.biometric.response.BiometricCredentialResponse;
import com.ibank.dto.biometric.response.RegistrationOptionsResponse;
import com.ibank.dto.transfer.response.TransferResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.BiometricMapper;
import com.ibank.repository.BiometricCredentialRepository;
import com.ibank.repository.UserRepository;
import com.ibank.security.webauth.WebAuthnChallengeStore;
import com.ibank.security.webauth.WebAuthnException;
import com.ibank.security.webauth.WebAuthnVerifier;
import com.ibank.service.AuthService;
import com.ibank.service.BiometricService;
import com.ibank.service.MessageService;
import com.ibank.service.TransferService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Impressao digital via WebAuthn. ATENCAO a transacao: os metodos de verificacao NAO sao @Transactional de
 * proposito — o contador de assinaturas precisa ser gravado mesmo que a etapa seguinte (ex.: confirmar a
 * transferencia) falhe, e confirmTransfer chama outro service transacional.
 */
@Service
@RequiredArgsConstructor
public class BiometricServiceImpl implements BiometricService {

    private static final int MAX_CREDENTIALS_PER_USER = 5;
    private static final int TIMEOUT_MS = 60_000;

    private final BiometricCredentialRepository credentials;
    private final UserRepository users;
    private final WebAuthnVerifier verifier;
    private final WebAuthnChallengeStore challenges;
    private final AuthService authService;
    private final TransferService transferService;
    private final MessageService messages;
    private final AppProperties props;

    // ------------------------------------------------------------ cadastro

    @Override
    public RegistrationOptionsResponse registrationOptions(Long userId) {
        User user = users.findById(userId).orElseThrow(() -> ApiException.notFound("User not found"));
        if (credentials.countByUserId(userId) >= MAX_CREDENTIALS_PER_USER) {
            throw ApiException.unprocessable("Limit of " + MAX_CREDENTIALS_PER_USER
                    + " fingerprints reached. Remove one to add another.");
        }
        List<String> exclude = credentials.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(BiometricCredential::getCredentialId).toList();
        return BiometricMapper.toRegistrationOptionsResponse(
                issue(WebAuthnChallengeStore.Purpose.REGISTER, userId, null),
                props.webauthn().rpId(),
                props.webauthn().rpName(),
                userHandle(userId),
                user.getEmail(),
                user.getFullName(),
                exclude,
                TIMEOUT_MS
        );
    }

    @Override
    @Transactional
    public BiometricCredentialResponse register(Long userId, RegisterBiometricRequest req) {
        WebAuthnVerifier.Registration reg;
        try {
            byte[] clientData = WebAuthnVerifier.decode(req.clientDataJSON());
            String challenge = WebAuthnVerifier.challengeOf(clientData);
            challenges.consume(challenge, WebAuthnChallengeStore.Purpose.REGISTER, userId, null);
            reg = verifier.verifyRegistration(challenge, clientData, WebAuthnVerifier.decode(req.attestationObject()));
        } catch (WebAuthnException e) {
            throw ApiException.unprocessable("Could not register the fingerprint: " + e.getMessage());
        }
        String credentialId = WebAuthnVerifier.encode(reg.credentialId());
        if (credentials.existsByCredentialId(credentialId)) {
            throw ApiException.conflict("This device is already registered");
        }
        if (credentials.countByUserId(userId) >= MAX_CREDENTIALS_PER_USER) {
            throw ApiException.unprocessable("Limit of " + MAX_CREDENTIALS_PER_USER + " fingerprints reached");
        }
        BiometricCredential entity = BiometricMapper.toEntity(
                userId,
                req,
                credentialId,
                WebAuthnVerifier.encode(reg.publicKey()),
                reg.algorithm(),
                reg.signCount()
        );
        BiometricCredential saved = credentials.save(entity);
        messages.notifyUser(userId, "Fingerprint added", "\"" + saved.getDeviceName() + "\" can now be used to sign in and to "
                + "confirm transfers. If this wasn't you, remove it in Settings and change your password.");
        return BiometricMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BiometricCredentialResponse> list(Long userId) {
        return BiometricMapper.toResponseList(credentials.findByUserIdOrderByCreatedAtDesc(userId));
    }

    @Override
    @Transactional
    public void remove(Long userId, Long credentialId) {
        BiometricCredential c = credentials.findByIdAndUserId(credentialId, userId)
                .orElseThrow(() -> ApiException.notFound("Fingerprint not found"));
        credentials.delete(c);
        messages.notifyUser(userId, "Fingerprint removed", "\"" + c.getDeviceName() + "\" can no longer be used.");
    }

    // ------------------------------------------------------------ login

    @Override
    public AssertionOptionsResponse loginOptions(String email) {
        User user = users.findByEmailIgnoreCase(email.trim()).orElse(null);
        List<String> ids = user == null ? List.of() : credentials.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream().map(BiometricCredential::getCredentialId).toList();
        // mesma resposta para "email inexistente" e "sem biometria": nao revela se a conta existe
        if (user == null || ids.isEmpty()) {
            throw ApiException.badRequest("Fingerprint sign-in is not available for this account");
        }
        return BiometricMapper.toAssertionOptionsResponse(
                issue(WebAuthnChallengeStore.Purpose.LOGIN, user.getId(), null),
                props.webauthn().rpId(),
                ids,
                TIMEOUT_MS
        );
    }

    @Override
    public AuthResponse login(AssertionPayloadRequest payload) {
        BiometricCredential cred;
        try {
            cred = verifyAssertion(WebAuthnChallengeStore.Purpose.LOGIN, null, null, payload);
        } catch (WebAuthnException e) {
            // 401 so e seguro aqui porque /auth/** e ignorado pelo refresh automatico do frontend
            throw ApiException.unauthorized("Fingerprint authentication failed");
        }
        return authService.issueSession(cred.getUserId());
    }

    // ------------------------------------------------------------ confirmar transferencia

    @Override
    public AssertionOptionsResponse transferOptions(Long userId, Long transferId) {
        TransferResponse t = transferService.get(userId, transferId); // 404 se nao for do usuario
        if (t.status() != TransferStatus.PENDING) {
            throw ApiException.unprocessable("Only pending transfers can be confirmed");
        }
        List<String> ids = credentials.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(BiometricCredential::getCredentialId).toList();
        if (ids.isEmpty()) {
            throw ApiException.badRequest("No fingerprint registered. Add one in Settings or use the OTP code.");
        }
        return BiometricMapper.toAssertionOptionsResponse(
                issue(WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, userId, transferId),
                props.webauthn().rpId(),
                ids,
                TIMEOUT_MS
        );
    }

    @Override
    public TransferResponse confirmTransfer(Long userId, Long transferId, AssertionPayloadRequest payload) {
        try {
            verifyAssertion(WebAuthnChallengeStore.Purpose.CONFIRM_TRANSFER, userId, transferId, payload);
        } catch (WebAuthnException e) {
            // 422 (e nao 401): um 401 aqui faria o frontend tentar renovar o token e deslogar o usuario
            throw ApiException.unprocessable("Fingerprint verification failed: " + e.getMessage());
        }
        return transferService.confirmByBiometric(userId, transferId);
    }

    // ------------------------------------------------------------ internos

    /** Valida a assertion e atualiza o contador. Lanca WebAuthnException em qualquer falha. */
    private BiometricCredential verifyAssertion(WebAuthnChallengeStore.Purpose purpose, Long expectedUserId, Long reference,
                                                AssertionPayloadRequest p) {
        byte[] clientData = WebAuthnVerifier.decode(p.clientDataJSON());
        String challenge = WebAuthnVerifier.challengeOf(clientData);
        BiometricCredential cred = credentials.findByCredentialId(p.credentialId())
                .orElseThrow(() -> new WebAuthnException("Unknown credential"));
        if (expectedUserId != null && !expectedUserId.equals(cred.getUserId())) {
            throw new WebAuthnException("Credential does not belong to this user");
        }
        challenges.consume(challenge, purpose, cred.getUserId(), reference);
        long newCount = verifier.verifyAssertion(challenge, WebAuthnVerifier.decode(cred.getPublicKey()),
                cred.getAlgorithm(), cred.getSignCount(), clientData, WebAuthnVerifier.decode(p.authenticatorData()),
                WebAuthnVerifier.decode(p.signature()));
        cred.setSignCount(newCount);
        cred.setLastUsedAt(Instant.now());
        return credentials.save(cred);
    }

    private String issue(WebAuthnChallengeStore.Purpose purpose, Long userId, Long reference) {
        try {
            return challenges.issue(purpose, userId, reference);
        } catch (WebAuthnException e) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, e.getMessage());
        }
    }

    /** Identificador opaco e estavel do usuario para o autenticador (nao contem dados pessoais). */
    static String userHandle(Long userId) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                    .digest(("ibank-user:" + userId).getBytes(StandardCharsets.UTF_8));
            return WebAuthnVerifier.encode(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}