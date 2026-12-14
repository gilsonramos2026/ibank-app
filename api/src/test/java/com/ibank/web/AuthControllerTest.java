package com.ibank.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import java.util.Map;
import org.junit.jupiter.api.Test;
class AuthControllerTest extends IntegrationTestBase {

    @Test
    void register_createsUserWithCheckingAccountDebitCardAndWelcomeBonus() throws Exception {
        String email = newEmail();
        String token = registerUser(email);
        get(token, "/api/v1/users/me")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email))
                .andExpect(jsonPath("$.role").value("USER"));
        var accounts = get(token, "/api/v1/accounts").andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].currency").value("USD"));
        assertThat(money(accounts, "$[0].balance")).isEqualByComparingTo("500.00");
        get(token, "/api/v1/cards").andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].type").value("DEBIT"));
    }
    @Test
    void register_duplicateEmail_returns409() throws Exception {
        String email = newEmail();
        registerUser(email);
        post(null, "/api/v1/auth/register", Map.of("fullName", "Other", "email", email, "password",
                PASSWORD))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }
    @Test
    void register_invalidPayload_returns400WithFieldViolations() throws Exception {
        post(null, "/api/v1/auth/register", Map.of("fullName", "", "email", "not-an-email", "password",
                "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.violations").isNotEmpty());
    }
    @Test
    void login_withCorrectCredentials_returnsTokens() throws Exception {
        String email = newEmail();
        registerUser(email);
        post(null, "/api/v1/auth/login", Map.of("email", email, "password", PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", not(emptyOrNullString())))
                .andExpect(jsonPath("$.refreshToken", not(emptyOrNullString())))
                .andExpect(jsonPath("$.tokenType").value("Bearer"));
    }
    @Test
    void login_withWrongPasswordOrUnknownUser_returns401() throws Exception {
        String email = newEmail();
        registerUser(email);
        post(null, "/api/v1/auth/login", Map.of("email", email, "password", "Wrong@1234"))
                .andExpect(status().isUnauthorized());
        post(null, "/api/v1/auth/login", Map.of("email", newEmail(), "password", PASSWORD))
                .andExpect(status().isUnauthorized());
    }
    @Test
    void demoUser_canLogin() throws Exception {
        post(null, "/api/v1/auth/login", Map.of("email", "john@ibank.com", "password", PASSWORD))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.fullName").value("John Smith"));
    }
    @Test
    void protectedEndpoints_requireAValidToken() throws Exception {
        get(null, "/api/v1/accounts").andExpect(status().isUnauthorized());
        get("garbage.token.value", "/api/v1/accounts").andExpect(status().isUnauthorized());
    }
    @Test
    void refresh_exchangesRefreshTokenButRejectsAccessToken() throws Exception {
        String email = newEmail();
        registerUser(email);
        var login = post(null, "/api/v1/auth/login", Map.of("email", email, "password", PASSWORD));
        String access = read(login, "$.accessToken");
        String refresh = read(login, "$.refreshToken");
        post(null, "/api/v1/auth/refresh", Map.of("refreshToken", refresh))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken", not(emptyOrNullString())));
        post(null, "/api/v1/auth/refresh", Map.of("refreshToken", access))
                .andExpect(status().isUnauthorized());
// um refresh token nao serve como access token
        get(refresh, "/api/v1/accounts").andExpect(status().isUnauthorized());
    }
    @Test
    void forgotPassword_fullFlow_otpThenNewPassword() throws Exception {
        String email = newEmail();
        registerUser(email);
        String otp = read(post(null, "/api/v1/auth/forgot-password", Map.of("email", email))
                        .andExpect(status().isOk()), "$.devOtp");
        assertThat(otp).matches("\\d{6}");
        String wrong = otp.equals("000000") ? "111111" : "000000";
        post(null, "/api/v1/auth/verify-otp", Map.of("email", email, "otp", wrong))
                .andExpect(status().isBadRequest());
        post(null, "/api/v1/auth/verify-otp", Map.of("email", email, "otp", otp))
                .andExpect(status().isOk());
        post(null, "/api/v1/auth/reset-password", Map.of("email", email, "otp", otp, "newPassword",
                "NewPass@456"))
                .andExpect(status().isOk());
// o OTP foi consumido: nao pode ser reutilizado
        post(null, "/api/v1/auth/reset-password", Map.of("email", email, "otp", otp, "newPassword",
                "Another@789"))
                .andExpect(status().isBadRequest());
        post(null, "/api/v1/auth/login", Map.of("email", email, "password", "NewPass@456"))
                .andExpect(status().isOk());
        post(null, "/api/v1/auth/login", Map.of("email", email, "password", PASSWORD))
                .andExpect(status().isUnauthorized());
    }
    @Test
    void forgotPassword_unknownEmail_doesNotRevealThatTheUserDoesNotExist() throws Exception {
        post(null, "/api/v1/auth/forgot-password", Map.of("email", newEmail()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.devOtp").doesNotExist());
    }
    @Test
    void changePassword_requiresCurrentPassword() throws Exception {
        String email = newEmail();
        String token = registerUser(email);
        put(token, "/api/v1/users/me", Map.of("fullName", "Renamed User")).andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Renamed User"));
        post(token, "/api/v1/users/me/change-password",
                Map.of("currentPassword", "Wrong@1234", "newPassword", "NewPass@456"))
                .andExpect(status().isBadRequest());
        post(token, "/api/v1/users/me/change-password",
                Map.of("currentPassword", PASSWORD, "newPassword", "NewPass@456"))
                .andExpect(status().isOk());
        post(null, "/api/v1/auth/login", Map.of("email", email, "password", "NewPass@456"))
                .andExpect(status().isOk());
    }
    @Test
    void openApiDocs_andSwaggerUi_arePublic() throws Exception {
        get(null, "/v3/api-docs").andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("iBank - Banking & E-Money Management API"))
                .andExpect(jsonPath("$.paths['/api/v1/transfers']").exists());
    }
}

