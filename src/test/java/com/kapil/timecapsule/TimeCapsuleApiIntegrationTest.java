package com.kapil.timecapsule;

import com.fasterxml.jackson.databind.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class TimeCapsuleApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void publicClientCanCreateUserCapsuleRuleAndLockWithoutCredentials() throws Exception {
        String userJson = mvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Kapil\",\"email\":\"kapil@test.local\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long userId = json.readTree(userJson).get("id").asLong();

        String capsuleJson = mvc.perform(post("/api/capsules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Future notes\",\"description\":\"Integration test\",\"ownerId\":" + userId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn().getResponse().getContentAsString();
        long capsuleId = json.readTree(capsuleJson).get("id").asLong();

        mvc.perform(post("/api/capsules/{id}/rules", capsuleId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ruleType\":\"CONTENT_COUNT\",\"requiredContentCount\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.ruleType").value("CONTENT_COUNT"));

        mvc.perform(post("/api/capsules/{id}/lock", capsuleId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("LOCKED"));
    }

    @Test
    void createUserRejectsInvalidEmail() throws Exception {
        mvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Bad\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void updateUserRejectsInvalidEmail() throws Exception {
        String userJson = mvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid\",\"email\":\"valid-update@test.local\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long userId = json.readTree(userJson).get("id").asLong();

        mvc.perform(put("/api/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Valid\",\"email\":\"still@@broken\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.validationErrors.email").exists());
    }

    @Test
    void publicEndpointsNeedNoCredentialsAndOpenApiDeclaresNoSecurityScheme() throws Exception {
        mvc.perform(get("/api/users")).andExpect(status().isOk());
        mvc.perform(get("/api/capsules")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes").doesNotExist());
    }
}
