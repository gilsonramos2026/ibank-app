package com.ibank.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Fluxo de transferencia em 2 passos (criar -> confirmar com OTP) de ponta a ponta. */
class TransferFlowTest extends IntegrationTestBase {

    private ResultActions initiate(String token, long fromId, String toNumber, String amount) throws Exception {
        return post(token, "/api/v1/transfers", Map.of(
                "fromAccountId", fromId,
                "toAccountNumber", toNumber,
                "amount", amount,
                "note", "Lunch"
        ));
    }

    @Test
    void internalTransfer_twoSteps_movesMoneyBetweenUsers() throws Exception {
        String alice = registerUser();
        String bob = registerUser();
        long aliceAcc = firstAccountId(alice);
        long bobAcc = firstAccountId(bob);

        ResultActions created = initiate(alice, aliceAcc, firstAccountNumber(bob), "120.50")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.externalBank").value(false))
                .andExpect(jsonPath("$.recipientName").value("Test User"));

        long id = ((Number) read(created, "$.id")).longValue();
        String otp = read(created, "$.devOtp");
        assertThat(otp).matches("\\d{6}");

        // passo 1 nao move dinheiro
        assertThat(balanceOf(alice, aliceAcc)).isEqualByComparingTo("500.00");

        String wrong = otp.equals("000000") ? "111111" : "000000";
        post(alice, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", wrong))
                .andExpect(status().isBadRequest());

        post(alice, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", otp))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"))
                .andExpect(jsonPath("$.transactionReference").isNotEmpty());

        assertThat(balanceOf(alice, aliceAcc)).isEqualByComparingTo("379.50");
        assertThat(balanceOf(bob, bobAcc)).isEqualByComparingTo("620.50");

        // extrato do remetente e notificacao do destinatario
        get(alice, "/api/v1/transactions?type=TRANSFER_OUT")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].direction").value("DEBIT"));

        get(bob, "/api/v1/messages")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].title", hasItem("Money received")));

        // reconfirmar a mesma transferencia e conflito
        post(alice, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", otp))
                .andExpect(status().isConflict());

        assertThat(balanceOf(alice, aliceAcc)).isEqualByComparingTo("379.50");
    }

    @Test
    void externalTransfer_chargesFeeAndCanSaveTheBeneficiary() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);

        ResultActions created = post(token, "/api/v1/transfers", Map.of(
                "fromAccountId", acc,
                "toAccountNumber", "7788990011",
                "bankName", "Chase",
                "recipientName", "Bob Marley",
                "amount", "100.00",
                "saveBeneficiary", true
        ))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.externalBank").value(true));

        assertThat(money(created, "$.fee")).isEqualByComparingTo("2.50");
        assertThat(money(created, "$.total")).isEqualByComparingTo("102.50");

        long id = ((Number) read(created, "$.id")).longValue();
        post(token, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", (String) read(created, "$.devOtp")))
                .andExpect(status().isOk());

        assertThat(balanceOf(token, acc)).isEqualByComparingTo("397.50");

        get(token, "/api/v1/beneficiaries")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name", hasItem("Bob Marley")));
    }

    @Test
    void transfer_validationAndBusinessRules() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);
        String own = firstAccountNumber(token);
        String other = firstAccountNumber(registerUser());

        initiate(token, acc, own, "10.00").andExpect(status().isBadRequest()); // mesma conta
        initiate(token, acc, other, "9000.00").andExpect(status().isUnprocessableEntity()); // saldo insuficiente
        initiate(token, acc, other, "10000.01").andExpect(status().isUnprocessableEntity()); // acima do limite
        initiate(token, acc, "1999999999", "10.00").andExpect(status().isNotFound()); // conta inexistente
        initiate(token, acc, other, "0").andExpect(status().isBadRequest()); // valor invalido

        post(token, "/api/v1/transfers", Map.of(
                "fromAccountId", acc,
                "toAccountNumber", "7788990011",
                "bankName", "Chase",
                "amount", "10.00"
        )).andExpect(status().isBadRequest()); // falta o nome

        assertThat(balanceOf(token, acc)).isEqualByComparingTo("500.00");
    }

    @Test
    void pendingTransfer_canBeCancelled_andThenCannotBeConfirmed() throws Exception {
        String token = registerUser();
        ResultActions created = initiate(token, firstAccountId(token), firstAccountNumber(registerUser()), "50.00")
                .andExpect(status().isCreated());

        long id = ((Number) read(created, "$.id")).longValue();
        String otp = read(created, "$.devOtp");

        post(token, "/api/v1/transfers/" + id + "/cancel", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        post(token, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", otp))
                .andExpect(status().isConflict());
    }

    @Test
    void resendOtp_issuesANewCodeThatReplacesTheOldOne() throws Exception {
        String token = registerUser();
        ResultActions created = initiate(token, firstAccountId(token), firstAccountNumber(registerUser()), "50.00");
        long id = ((Number) read(created, "$.id")).longValue();
        String first = read(created, "$.devOtp");

        String second = read(
                post(token, "/api/v1/transfers/" + id + "/resend-otp", null).andExpect(status().isOk()),
                "$.devOtp"
        );

        if (!first.equals(second)) {
            // o codigo antigo foi invalidado
            post(token, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", first))
                    .andExpect(status().isBadRequest());
        }

        post(token, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", second))
                .andExpect(status().isOk());
    }

    @Test
    void transfer_isInvisibleToOtherUsers() throws Exception {
        String alice = registerUser();
        String mallory = registerUser();
        ResultActions created = initiate(alice, firstAccountId(alice), firstAccountNumber(registerUser()), "50.00");
        long id = ((Number) read(created, "$.id")).longValue();
        String otp = read(created, "$.devOtp");

        get(mallory, "/api/v1/transfers/" + id).andExpect(status().isNotFound());
        post(mallory, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", otp))
                .andExpect(status().isNotFound());

        // e ninguem usa a conta de outra pessoa como origem
        initiate(mallory, firstAccountId(alice), firstAccountNumber(mallory), "10.00")
                .andExpect(status().isNotFound());
    }

    @Test
    void transactionHistory_isPaginatedAndFilterable() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);
        String dest = firstAccountNumber(registerUser());

        for (int i = 0; i < 3; i++) {
            ResultActions c = initiate(token, acc, dest, "10.00");
            long id = ((Number) read(c, "$.id")).longValue();
            post(token, "/api/v1/transfers/" + id + "/confirm", Map.of("otp", (String) read(c, "$.devOtp")))
                    .andExpect(status().isOk());
        }

        get(token, "/api/v1/transactions?size=2&page=0")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(4)) // bonus + 3 transferencias
                .andExpect(jsonPath("$.totalPages").value(2));

        get(token, "/api/v1/transactions?direction=DEBIT")
                .andExpect(jsonPath("$.totalElements").value(3));

        get(token, "/api/v1/transactions?q=welcome")
                .andExpect(jsonPath("$.totalElements").value(1));

        get(token, "/api/v1/transactions?accountId=" + acc)
                .andExpect(jsonPath("$.totalElements", greaterThanOrEqualTo(4)));

        long txId = ((Number) read(get(token, "/api/v1/transactions?size=1"), "$.content[0].id")).longValue();
        get(token, "/api/v1/transactions/" + txId).andExpect(status().isOk());
        get(registerUser(), "/api/v1/transactions/" + txId).andExpect(status().isNotFound());
    }
}