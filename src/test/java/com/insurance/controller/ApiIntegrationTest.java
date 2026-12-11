package com.insurance.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test: starts the whole application (controllers, security, services, JPA)
 * against an in-memory H2 database. Each test is rolled back afterwards.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiIntegrationTest {

    private static final String PASSWORD = "secret123";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper mapper;

    private void register(String email) throws Exception {
        String body = """
                {"fullName":"Ravi Kumar","email":"%s","password":"%s","age":30}
                """.formatted(email, PASSWORD);
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
    }

    private JsonNode json(String content) throws Exception {
        return mapper.readTree(content);
    }

    @Test
    void anyoneCanListSeededPolicies() throws Exception {
        mvc.perform(get("/api/policies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void protectedEndpointRequiresLogin() throws Exception {
        mvc.perform(get("/api/subscriptions")).andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        register("wrong@test.com");
        mvc.perform(get("/api/auth/me").with(httpBasic("wrong@test.com", "not-it")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void customerCannotUseAdminEndpoints() throws Exception {
        register("customer@test.com");
        mvc.perform(get("/api/admin/claims").with(httpBasic("customer@test.com", PASSWORD)))
                .andExpect(status().isForbidden());
    }

    @Test
    void duplicateEmailReturnsConflict() throws Exception {
        register("dup@test.com");
        String body = """
                {"fullName":"Other","email":"dup@test.com","password":"secret123","age":40}
                """;
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void invalidRegistrationReturnsFieldErrors() throws Exception {
        String body = """
                {"fullName":"","email":"not-an-email","password":"123","age":12}
                """;
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.age").exists());
    }

    @Test
    void fullFlow_registerBuyClaimAndAdminApproves() throws Exception {
        register("flow@test.com");

        String policies = mvc.perform(get("/api/policies")).andReturn().getResponse().getContentAsString();
        long policyId = json(policies).get(0).get("id").asLong();

        // see the premium
        mvc.perform(get("/api/subscriptions/quote/" + policyId).with(httpBasic("flow@test.com", PASSWORD)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.premium").exists());

        // buy the policy
        String bought = mvc.perform(post("/api/subscriptions").with(httpBasic("flow@test.com", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"policyId\":" + policyId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn().getResponse().getContentAsString();
        long subscriptionId = json(bought).get("id").asLong();

        // file a claim
        String claimBody = """
                {"subscriptionId":%d,"amount":5000,"description":"Hospital bill"}
                """.formatted(subscriptionId);
        String filed = mvc.perform(post("/api/claims").with(httpBasic("flow@test.com", PASSWORD))
                        .contentType(MediaType.APPLICATION_JSON).content(claimBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andReturn().getResponse().getContentAsString();
        long claimId = json(filed).get("id").asLong();

        // admin approves it
        mvc.perform(put("/api/admin/claims/" + claimId + "/decision")
                        .with(httpBasic("admin@insurance.com", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"APPROVED\",\"remarks\":\"Documents verified\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }
}
