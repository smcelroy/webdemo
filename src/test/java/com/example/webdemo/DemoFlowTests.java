package com.example.webdemo;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

/** End-to-end checks of the three demo pieces, against an in-memory H2 so ./data isn't touched. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:demo-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class DemoFlowTests {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;

    @Test
    void batchJobLoadsTheCsv() throws Exception {
        mvc.perform(post("/api/batch/import-people"))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.status").value("COMPLETED"))
           .andExpect(jsonPath("$.peopleInDb").value(12));
        // Running again must not duplicate rows (the clearPeople step empties the table first).
        mvc.perform(post("/api/batch/import-people")).andExpect(jsonPath("$.peopleInDb").value(12));
        mvc.perform(get("/api/people")).andExpect(jsonPath("$[0].lastName").value("LOVELACE"));
    }

    @Test
    void secureEndpointNeedsAToken() throws Exception {
        mvc.perform(get("/api/secure/hello")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/secure/hello").header("Authorization", "Bearer not-a-jwt"))
           .andExpect(status().isUnauthorized());
    }

    @Test
    void clientCredentialsTokenOpensTheSecureEndpoint() throws Exception {
        String body = mvc.perform(post("/oauth2/token")
                        .with(r -> { r.addHeader("Authorization", "Basic " +
                                java.util.Base64.getEncoder().encodeToString("demo-client:demo-secret".getBytes())); return r; })
                        .param("grant_type", "client_credentials")
                        .param("scope", "demo.read"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = json.readTree(body).get("access_token").asText();

        mvc.perform(get("/api/secure/hello").header("Authorization", "Bearer " + token))
           .andExpect(status().isOk())
           .andExpect(jsonPath("$.subject").value("demo-client"));
    }

    @Test
    void publicNearMissApiStillWorks() throws Exception {
        mvc.perform(get("/api/words")).andExpect(status().isOk());
    }
}
