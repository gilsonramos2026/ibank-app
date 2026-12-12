package com.ibank.service.impl;

import com.ibank.config.AppProperties;
import com.ibank.domain.entity.Account;
import com.ibank.domain.entity.User;
import com.ibank.domain.enums.AccountType;
import com.ibank.domain.enums.CardBrand;
import com.ibank.domain.enums.CardType;
import com.ibank.domain.enums.OtpPurpose;
import com.ibank.domain.enums.TransactionCategory;
import com.ibank.domain.enums.TransactionType;
import com.ibank.dto.auth.request.ForgotPasswordRequest;
import com.ibank.dto.auth.request.LoginRequest;
import com.ibank.dto.auth.request.RefreshRequest;
import com.ibank.dto.auth.request.RegisterRequest;
import com.ibank.dto.auth.request.ResetPasswordRequest;
import com.ibank.dto.auth.request.VerifyOtpRequest;
import com.ibank.dto.auth.response.AuthResponse;
import com.ibank.dto.auth.response.OtpDispatchResponse;
import com.ibank.dto.common.response.MessageResponse;
import com.ibank.exception.ApiException;
import com.ibank.mapper.AuthMapper;
import com.ibank.mapper.UserMapper;
import com.ibank.repository.UserRepository;
import com.ibank.security.JwtService;
import com.ibank.service.AccountService;
import com.ibank.service.AuthService;
import com.ibank.service.CardService;
import com.ibank.service.LedgerService;
import com.ibank.service.MessageService;
import com.ibank.service.OtpService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AccountService accountService;
    private final CardService cardService;
    private final LedgerService ledger;
    private final MessageService messages;
    private final OtpService otpService;
    private final AppProperties props;
    private final AuthMapper authMapper;

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw ApiException.conflict("Email already registered");
        }

        User newUser = authMapper.toUser(req, passwordEncoder.encode(req.password()));
        User user = users.save(newUser);

        Account account = accountService.openAccount(
                user,
                AccountType.CHECKING,
                props.banking().defaultCurrency()
        );

        cardService.issueFor(user, account, CardType.DEBIT, CardBrand.VISA, BigDecimal.ZERO);

        if (props.banking().welcomeBonus().signum() > 0) {
            ledger.credit(
                    account,
                    props.banking().welcomeBonus(),
                    TransactionType.DEPOSIT,
                    TransactionCategory.OTHER,
                    "Welcome bonus",
                    props.banking().bankName(),
                    null
            );
        }

        messages.notifyUser(
                user.getId(),
                "Welcome to iBank",
                "Your account is ready. Explore transfers, exchange, savings and more from the home screen."
        );

        return tokens(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest req) {
        User user = users.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> ApiException.unauthorized("Invalid email or password"));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw ApiException.unauthorized("Invalid email or password");
        }

        if (!user.isEnabled()) {
            throw ApiException.forbidden("This account is disabled");
        }

        return tokens(user);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResponse refresh(RefreshRequest req) {
        try {
            Claims claims = jwtService.parse(req.refreshToken());
            if (!JwtService.TYPE_REFRESH.equals(claims.get("type", String.class))) {
                throw ApiException.unauthorized("Invalid refresh token");
            }

            User user = users.findById(jwtService.toPrincipal(claims).id())
                    .filter(User::isEnabled)
                    .orElseThrow(() -> ApiException.unauthorized("Invalid refresh token"));

            return tokens(user);
        } catch (JwtException | IllegalArgumentException ex) {
            throw ApiException.unauthorized("Invalid refresh token");
        }
    }

    @Override
    @Transactional
    public OtpDispatchResponse forgotPassword(ForgotPasswordRequest req) {
        Optional<User> user = users.findByEmailIgnoreCase(req.email().trim());
        String code = null;
        if (user.isPresent()) {
            code = otpService.generate(
                    user.get().getEmail(),
                    OtpPurpose.PASSWORD_RESET,
                    user.get().getId(),
                    null
            );
        }

        Instant expires = Instant.now().plus(props.otp().expirationMinutes(), ChronoUnit.MINUTES);

        return authMapper.toOtpDispatchResponse(
                "If the email is registered, a verification code was sent.",
                props.otp().exposeInResponse() ? code : null,
                expires
        );
    }

    @Override
    @Transactional(noRollbackFor = ApiException.class)
    public MessageResponse verifyOtp(VerifyOtpRequest req) {
        otpService.validate(req.email().trim(), OtpPurpose.PASSWORD_RESET, null, req.otp(), false);
        return new MessageResponse("Code verified");
    }

    @Override
    @Transactional(noRollbackFor = ApiException.class)
    public MessageResponse resetPassword(ResetPasswordRequest req) {
        otpService.validate(req.email().trim(), OtpPurpose.PASSWORD_RESET, null, req.otp(), true);
        User user = users.findByEmailIgnoreCase(req.email().trim())
                .orElseThrow(() -> ApiException.badRequest("Invalid or expired verification code"));

        user.setPasswordHash(passwordEncoder.encode(req.newPassword()));
        return new MessageResponse("Password changed successfully");
    }

    private AuthResponse tokens(User user) {
        return authMapper.toAuthResponse(
                jwtService.generateAccessToken(user),
                jwtService.generateRefreshToken(user),
                jwtService.accessExpiresInSeconds(),
                UserMapper.toResponse(user)
        );
    }
}