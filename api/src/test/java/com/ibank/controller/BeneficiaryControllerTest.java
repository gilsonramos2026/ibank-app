package com.ibank.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import com.ibank.web.IntegrationTestBase;
import org.junit.jupiter.api.Test;

class BeneficiaryControllerTest extends IntegrationTestBase {

    private static final Map<String, Object> MARY = Map.of(
            "name", "Mary",
            "accountNumber", "1000000002",
            "favorite", true
    );

    @Test
    void crud_flow() throws Exception {
        String token = registerUser();

        long id = ((Number) read(
                post(token, "/api/v1/beneficiaries", MARY).andExpect(status().isCreated()),
                "$.id"
        )).longValue();

        post(token, "/api/v1/beneficiaries", MARY)
                .andExpect(status().isConflict());

        post(token, "/api/v1/beneficiaries", Map.of("name", "", "accountNumber", "12", "favorite", false))
                .andExpect(status().isBadRequest());

        put(token, "/api/v1/beneficiaries/" + id, Map.of("name", "Mary J", "accountNumber", "1000000002", "favorite", false))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mary J"));

        delete(token, "/api/v1/beneficiaries/" + id)
                .andExpect(status().isNoContent());

        get(token, "/api/v1/beneficiaries")
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void isolatedBetweenUsers_andRequiresLogin() throws Exception {
        String alice = registerUser();
        String mallory = registerUser();

        long id = ((Number) read(
                post(alice, "/api/v1/beneficiaries", MARY).andExpect(status().isCreated()),
                "$.id"
        )).longValue();

        delete(mallory, "/api/v1/beneficiaries/" + id)
                .andExpect(status().isNotFound());

        get(null, "/api/v1/beneficiaries")
                .andExpect(status().isUnauthorized());
    }
}