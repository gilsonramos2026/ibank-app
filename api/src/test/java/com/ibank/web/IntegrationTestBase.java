package com.ibank.web;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.jayway.jsonpath.JsonPath;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
/**
 * Sobe a aplicacao inteira (H2 em memoria + seeds de referencia) e expoe helpers para chamar a API como
 * um cliente real. Cada teste cria o proprio usuario, entao os testes nao dependem uns dos outros.
 */
@SpringBootTest
@AutoConfigureMockMvc
abstract class IntegrationTestBase {
    protected static final String PASSWORD = "Password@123";
    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper om;
    // ------------------------------------------------------------------ users
    protected static String newEmail() {
        return "user" + UUID.randomUUID().toString().substring(0, 8) + "@test.com";
    }
    /** Registra um usuario novo (conta USD com 500.00 de bonus) e devolve o access token. */
    protected String registerUser() throws Exception {
        return registerUser(newEmail());
    }
    protected String registerUser(String email) throws Exception {
        ResultActions res = post(null, "/api/v1/auth/register", Map.of(
                "fullName", "Test User", "email", email, "phone", "5511988887777", "password", PASSWORD));
        res.andExpect(status().isCreated());
        return read(res, "$.accessToken");
    }
    protected long firstAccountId(String token) throws Exception {
        Number id = read(get(token, "/api/v1/accounts"), "$[0].id");
        return id.longValue();
    }
    protected String firstAccountNumber(String token) throws Exception {
        return read(get(token, "/api/v1/accounts"), "$[0].accountNumber");
    }
    protected BigDecimal balanceOf(String token, long accountId) throws Exception {
        return money(get(token, "/api/v1/accounts/" + accountId), "$.balance");
    }
    // ------------------------------------------------------------------- HTTP
    protected ResultActions call(HttpMethod method, String url, String token, Object body) throws Exception
    {
        MockHttpServletRequestBuilder req = MockMvcRequestBuilders.request(method, url)
                .accept(MediaType.APPLICATION_JSON);
        if (token != null) {
            req.header(HttpHeaders.AUTHORIZATION, "Bearer " + token);
        }
        if (body != null) {
            req.contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsString(body));
        }
        return mvc.perform(req);
    }
    protected ResultActions get(String token, String url) throws Exception {
        return call(HttpMethod.GET, url, token, null);
    }
    protected ResultActions post(String token, String url, Object body) throws Exception {
        return call(HttpMethod.POST, url, token, body);
    }
    protected ResultActions put(String token, String url, Object body) throws Exception {
        return call(HttpMethod.PUT, url, token, body);
    }
    protected ResultActions patch(String token, String url, Object body) throws Exception {
        return call(HttpMethod.PATCH, url, token, body);
    }
    protected ResultActions delete(String token, String url) throws Exception {
        return call(HttpMethod.DELETE, url, token, null);
    }
    // ---------------------------------------------------------------- parsing
    protected <T> T read(ResultActions result, String jsonPath) throws Exception {
        return JsonPath.read(result.andReturn().getResponse().getContentAsString(), jsonPath);
    }
    protected BigDecimal money(ResultActions result, String jsonPath) throws Exception {
        Object value = read(result, jsonPath);
        return new BigDecimal(value.toString());
    }
}
