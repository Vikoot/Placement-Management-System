package com.college.placement;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PlacementManagementIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;

    @Test
    void publicRegistrationCannotGrantAdminAndCanLogIn() throws Exception {
        String response = mvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"new-student\",\"password\":\"test-pass\",\"role\":\"ADMIN\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("STUDENT")))
                .andReturn().getResponse().getContentAsString();

        mvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"new-student\",\"password\":\"test-pass\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role", is("STUDENT")))
                .andExpect(jsonPath("$.token").isNotEmpty());

        String token = objectMapper.readTree(response).get("token").asText();
        mvc.perform(get("/students").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void studentCrudValidationAndRoleAuthorizationWork() throws Exception {
        String token = login("admin", "admin123");
        String payload = "{\"name\":\"Test Student\",\"email\":\"test.student@example.edu\",\"branch\":\"CSE\",\"cgpa\":8.1,\"backlogs\":0}";

        String created = mvc.perform(post("/students/add").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name", is("Test Student")))
                .andReturn().getResponse().getContentAsString();
        JsonNode student = objectMapper.readTree(created);
        String id = student.get("id").asText();

        mvc.perform(get("/students").header("Authorization", "Bearer " + token).param("name", "Test")
                        .param("branch", "CSE").param("cgpaMin", "8").param("placed", "no"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.totalElements", is(1)));

        mvc.perform(put("/students/" + id).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Updated Student\",\"email\":\"test.student@example.edu\",\"branch\":\"ECE\",\"cgpa\":8.4,\"backlogs\":0}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.name", is("Updated Student")));

        mvc.perform(delete("/students/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/students/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());

        mvc.perform(post("/students/add").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void protectedEndpointsRejectAnonymousRequests() throws Exception {
        mvc.perform(get("/students")).andExpect(status().isUnauthorized());
        mvc.perform(post("/students/add").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized());
    }

    private String login(String username, String password) throws Exception {
        String response = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("token").asText();
    }
}
