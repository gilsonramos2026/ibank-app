package com.ibank.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.ResultActions;

/** Demais funcionalidades: contas, cartoes, cambio, contas a pagar, recarga, saque, poupanca, etc. */
class BankingFeaturesTest extends IntegrationTestBase {

    // --------------------------------------------------------------- accounts

    @Test
    void accounts_openEurAccount_lookupAndClose() throws Exception {
        String token = registerUser();
        ResultActions created = post(token, "/api/v1/accounts", Map.of("type", "SAVINGS", "currency", "eur"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.currency").value("EUR"))
                .andExpect(jsonPath("$.active").value(true));

        long eurId = ((Number) read(created, "$.id")).longValue();
        String eurNumber = read(created, "$.accountNumber");

        get(token, "/api/v1/accounts").andExpect(jsonPath("$", hasSize(2)));
        get(token, "/api/v1/accounts/lookup/" + eurNumber).andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerName").value("Test User"))
                .andExpect(jsonPath("$.bankName").value("iBank"));

        post(token, "/api/v1/accounts", Map.of("type", "CHECKING", "currency", "XXX"))
                .andExpect(status().isBadRequest());

        // a conta USD tem saldo, nao pode ser encerrada; a EUR (saldo zero) pode
        post(token, "/api/v1/accounts/" + firstAccountId(token) + "/close", null)
                .andExpect(status().isUnprocessableEntity());

        post(token, "/api/v1/accounts/" + eurId + "/close", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.active").value(false));
    }

    @Test
    void accounts_areIsolatedBetweenUsers() throws Exception {
        String alice = registerUser();
        String mallory = registerUser();
        get(mallory, "/api/v1/accounts/" + firstAccountId(alice)).andExpect(status().isNotFound());
    }

    // --------------------------------------------------------------- exchange

    @Test
    void exchange_publicRates_quoteAndConversionBetweenOwnAccounts() throws Exception {
        get(null, "/api/v1/exchange/rates").andExpect(status().isOk())
                .andExpect(jsonPath("$.length()", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$[*].currencyCode", hasItem("BRL")));

        String token = registerUser();
        // Seed atual: BRL usdRate = 5.50 -> 100 USD * 5.50 = 550.00 ; spread 1% => 544.50
        ResultActions quote = post(token, "/api/v1/exchange/quote", Map.of("from", "USD", "to", "BRL", "amount", "100.00"))
                .andExpect(status().isOk());
        assertThat(money(quote, "$.converted")).isEqualByComparingTo("544.50");

        long usd = firstAccountId(token);
        long eur = ((Number) read(
                post(token, "/api/v1/accounts", Map.of("type", "CHECKING", "currency", "EUR")),
                "$.id"
        )).longValue();

        // 100 USD -> 92.00 EUR - 1% = 91.08
        ResultActions done = post(token, "/api/v1/exchange", Map.of("fromAccountId", usd, "toAccountId", eur, "amount", "100.00"))
                .andExpect(status().isOk());
        assertThat(money(done, "$.bought")).isEqualByComparingTo("91.08");
        assertThat(balanceOf(token, usd)).isEqualByComparingTo("400.00");
        assertThat(balanceOf(token, eur)).isEqualByComparingTo("91.08");

        post(token, "/api/v1/exchange", Map.of("fromAccountId", usd, "toAccountId", usd, "amount", "1.00"))
                .andExpect(status().isBadRequest());
        post(token, "/api/v1/exchange", Map.of("fromAccountId", usd, "toAccountId", eur, "amount", "99999.00"))
                .andExpect(status().isUnprocessableEntity());
    }

    // ------------------------------------------------------------------ cards

    @Test
    void cards_issueCreditCard_lockUnlock_andRepayRules() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);

        ResultActions issued = post(token, "/api/v1/cards", Map.of("accountId", acc, "type", "CREDIT", "brand", "MASTERCARD"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("CREDIT"))
                .andExpect(jsonPath("$.locked").value(false));

        long cardId = ((Number) read(issued, "$.id")).longValue();
        String masked = read(issued, "$.maskedNumber");
        assertThat(masked).matches("5\\d{3} \\*{4} \\*{4} \\d{4}");
        assertThat(money(issued, "$.availableCredit")).isEqualByComparingTo("2000.00");

        patch(token, "/api/v1/cards/" + cardId + "/lock", Map.of("locked", true))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locked").value(true));
        patch(token, "/api/v1/cards/" + cardId + "/lock", Map.of("locked", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.locked").value(false));

        // fatura zerada: nao ha o que pagar
        post(token, "/api/v1/cards/" + cardId + "/repay", Map.of("accountId", acc, "amount", "10.00"))
                .andExpect(status().isUnprocessableEntity());

        get(token, "/api/v1/cards").andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void cards_repayOnDebitCard_isRejected() throws Exception {
        String token = read(
                post(null, "/api/v1/auth/login", Map.of("email", "mary@ibank.com", "password", PASSWORD)),
                "$.accessToken"
        );

        // mary so tem cartao de debito: repay deve falhar com 422
        long cardId = ((Number) read(get(token, "/api/v1/cards"), "$[0].id")).longValue();
        post(token, "/api/v1/cards/" + cardId + "/repay", Map.of("accountId", firstAccountId(token), "amount", "1"))
                .andExpect(status().isUnprocessableEntity());
    }

    // ------------------------------------------------------------------ bills

    @Test
    void bills_typesAndLookup() throws Exception {
        String token = registerUser();
        get(token, "/api/v1/bills/types").andExpect(jsonPath("$", hasSize(5)));

        ResultActions lookup = get(token, "/api/v1/bills/lookup?type=ELECTRIC&customerCode=PE04000456")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.provider").value("City Power Co."))
                .andExpect(jsonPath("$.paid").value(false));
        assertThat(money(lookup, "$.total")).isEqualByComparingTo("210.35");

        get(token, "/api/v1/bills/lookup?type=GAS&customerCode=NOPE").andExpect(status().isNotFound());
    }

    @Test
    void bills_payInvoice_debitsAccount_andCannotBePaidTwice() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);

        ResultActions lookup = get(token, "/api/v1/bills/lookup?type=TV&customerCode=TV33009")
                .andExpect(status().isOk());
        long invoiceId = ((Number) read(lookup, "$.id")).longValue();
        boolean alreadyPaid = Boolean.TRUE.equals(read(lookup, "$.paid"));

        if (!alreadyPaid) {
            post(token, "/api/v1/bills/pay", Map.of("invoiceId", invoiceId, "accountId", acc))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.invoice.paid").value(true))
                    .andExpect(jsonPath("$.reference").isNotEmpty());
            assertThat(balanceOf(token, acc)).isEqualByComparingTo("421.00");

            post(token, "/api/v1/bills/pay", Map.of("invoiceId", invoiceId, "accountId", acc))
                    .andExpect(status().isConflict());
            assertThat(balanceOf(token, acc)).isEqualByComparingTo("421.00");
        } else {
            post(token, "/api/v1/bills/pay", Map.of("invoiceId", invoiceId, "accountId", acc))
                    .andExpect(status().isConflict());
            assertThat(balanceOf(token, acc)).isEqualByComparingTo("500.00");
        }
    }

    // ----------------------------------------------------------------- top-up

    @Test
    void topup_debitsAccount_andValidatesCarrierAndPhone() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);

        get(token, "/api/v1/topups/carriers").andExpect(jsonPath("$", hasSize(6)));

        post(token, "/api/v1/topups", Map.of("accountId", acc, "phoneNumber", "5511977776666", "carrier", "VIVO", "amount", "20.00"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.carrier").value("Vivo"));
        assertThat(balanceOf(token, acc)).isEqualByComparingTo("480.00");

        post(token, "/api/v1/topups", Map.of("accountId", acc, "phoneNumber", "5511977776666", "carrier", "NOPE", "amount", "20.00"))
                .andExpect(status().isBadRequest());
        post(token, "/api/v1/topups", Map.of("accountId", acc, "phoneNumber", "abc", "carrier", "VIVO", "amount", "20.00"))
                .andExpect(status().isBadRequest());
        post(token, "/api/v1/topups", Map.of("accountId", acc, "phoneNumber", "5511977776666", "carrier", "VIVO", "amount", "501.00"))
                .andExpect(status().isBadRequest());
    }

    // ------------------------------------------------------------ withdrawals

    @Test
    void withdrawal_generatesCode_debitsImmediately_andCancelRefunds() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);

        ResultActions created = post(token, "/api/v1/withdrawals", Map.of(
                "accountId", acc,
                "currency", "USD",
                "amount", "100.00",
                "method", "ATM"
        ))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("READY"));
        assertThat((String) read(created, "$.code")).matches("\\d{6}");

        long id = ((Number) read(created, "$.id")).longValue();
        assertThat(balanceOf(token, acc)).isEqualByComparingTo("400.00");

        get(token, "/api/v1/withdrawals").andExpect(jsonPath("$", hasSize(1)));

        post(token, "/api/v1/withdrawals/" + id + "/cancel", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
        assertThat(balanceOf(token, acc)).isEqualByComparingTo("500.00");

        post(token, "/api/v1/withdrawals/" + id + "/cancel", null)
                .andExpect(status().isConflict());

        post(token, "/api/v1/withdrawals", Map.of(
                "accountId", acc,
                "currency", "USD",
                "amount", "2000.01",
                "method", "ATM"
        ))
                .andExpect(status().isUnprocessableEntity());

        post(token, "/api/v1/withdrawals", Map.of(
                "accountId", acc,
                "currency", "USD",
                "amount", "600.00",
                "method", "BRANCH"
        ))
                .andExpect(status().isUnprocessableEntity());
    }

    // ---------------------------------------------------------------- savings

    @Test
    void savings_publicInterestTable_openAndEarlyClose() throws Exception {
        get(null, "/api/v1/interest-rates").andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(5)));

        String token = registerUser();
        long acc = firstAccountId(token);

        ResultActions opened = post(token, "/api/v1/savings", Map.of("accountId", acc, "name", "Trip", "amount", "200.00", "termMonths", 3))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        assertThat(money(opened, "$.annualRate")).isEqualByComparingTo("4.00");

        long id = ((Number) read(opened, "$.id")).longValue();
        assertThat(balanceOf(token, acc)).isEqualByComparingTo("300.00");

        // fechando no mesmo dia (antes do vencimento): so volta o principal
        ResultActions closed = post(token, "/api/v1/savings/" + id + "/close", null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.early").value(true));
        assertThat(money(closed, "$.payout")).isEqualByComparingTo("200.00");
        assertThat(balanceOf(token, acc)).isEqualByComparingTo("500.00");

        post(token, "/api/v1/savings/" + id + "/close", null).andExpect(status().isConflict());
    }

    @Test
    void savings_rejectsUnsupportedTermAndBelowMinimum() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);

        post(token, "/api/v1/savings", Map.of("accountId", acc, "name", "x", "amount", "200.00", "termMonths", 5))
                .andExpect(status().isBadRequest());
        post(token, "/api/v1/savings", Map.of("accountId", acc, "name", "x", "amount", "50.00", "termMonths", 3))
                .andExpect(status().isUnprocessableEntity());

        assertThat(balanceOf(token, acc)).isEqualByComparingTo("500.00");
    }

    // ----------------------------------------------------------- beneficiaries

    @Test
    void beneficiaries_crud() throws Exception {
        String token = registerUser();
        Map<String, Object> body = Map.of(
                "name", "David Lee",
                "accountNumber", "5521009988",
                "bankName", "Bank of America",
                "favorite", true
        );

        ResultActions created = post(token, "/api/v1/beneficiaries", body).andExpect(status().isCreated());
        long id = ((Number) read(created, "$.id")).longValue();

        post(token, "/api/v1/beneficiaries", body).andExpect(status().isConflict());
        post(token, "/api/v1/beneficiaries", Map.of("name", "Bad", "accountNumber", "12"))
                .andExpect(status().isBadRequest());

        put(token, "/api/v1/beneficiaries/" + id, Map.of("name", "David L.", "accountNumber", "5521009988", "favorite", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("David L."));

        get(token, "/api/v1/beneficiaries").andExpect(jsonPath("$", hasSize(1)));

        delete(token, "/api/v1/beneficiaries/" + id).andExpect(status().isNoContent());
        get(token, "/api/v1/beneficiaries").andExpect(jsonPath("$", hasSize(0)));
        delete(token, "/api/v1/beneficiaries/" + id).andExpect(status().isNotFound());
    }

    // ---------------------------------------------- dashboard, reports, messages

    @Test
    void dashboard_and_report_reflectTheUsersActivity() throws Exception {
        String token = registerUser();
        long acc = firstAccountId(token);

        post(token, "/api/v1/topups", Map.of("accountId", acc, "phoneNumber", "5511977776666", "carrier", "TIM", "amount", "50.00"))
                .andExpect(status().isCreated());

        ResultActions dash = get(token, "/api/v1/dashboard")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.baseCurrency").value("USD"))
                .andExpect(jsonPath("$.accounts", hasSize(1)))
                .andExpect(jsonPath("$.cards", hasSize(1)))
                .andExpect(jsonPath("$.recentTransactions", hasSize(2)))
                .andExpect(jsonPath("$.unreadMessages").value(1));

        assertThat(money(dash, "$.totalBalance")).isEqualByComparingTo("450.00");
        assertThat(money(dash, "$.monthIncome")).isEqualByComparingTo("500.00");
        assertThat(money(dash, "$.monthExpense")).isEqualByComparingTo("50.00");

        ResultActions report = get(token, "/api/v1/reports?months=3")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.months", hasSize(3)))
                .andExpect(jsonPath("$.categories[0].category").value("TOPUP"));

        assertThat(money(report, "$.totalExpense")).isEqualByComparingTo("50.00");
        assertThat(money(report, "$.categories[0].percentage")).isEqualByComparingTo("100.0");
    }

    @Test
    void messages_notificationsAndSupportChat() throws Exception {
        String token = registerUser();

        get(token, "/api/v1/messages/unread-count")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1));

        post(token, "/api/v1/messages/read-all", null).andExpect(status().isOk());

        get(token, "/api/v1/messages/unread-count")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0));
    }

    // ------------------------------------------------------- settings/branches

    @Test
    void settings_languagePreference() throws Exception {
        String token = registerUser();

        patch(token, "/api/v1/users/me/language", Map.of("language", "pt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.language").value("pt"));

        patch(token, "/api/v1/users/me/language", Map.of("language", "xx"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void branches_arePublicAndSearchable() throws Exception {
        get(null, "/api/v1/branches").andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(8)));
        get(null, "/api/v1/branches?type=ATM").andExpect(jsonPath("$", hasSize(3)));
        get(null, "/api/v1/branches?q=curitiba").andExpect(jsonPath("$", hasSize(2)));
        get(null, "/api/v1/branches?type=ATM&q=curitiba").andExpect(jsonPath("$", hasSize(1)));
        get(null, "/api/v1/branches/999999").andExpect(status().isNotFound());
    }
}