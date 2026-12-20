package com.chmoreira.userservice;

import com.chmoreira.userservice.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@org.springframework.boot.test.autoconfigure.actuate.observability.AutoConfigureObservability
@ActiveProfiles("test")
@AutoConfigureMockMvc
class UserApiIT {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired UserRepository users;
    @Autowired PasswordEncoder encoder;
    @Autowired JdbcTemplate database;

    private static final String REGISTER = "/api/v1/auth/register";
    private static final String LOGIN = "/api/v1/auth/login";
    private static final String ME = "/api/v1/users/me";
    private static final String PASSWORD = "Senha-teste-123";

    private String email() {
        return UUID.randomUUID() + "@example.com";
    }

    private String registration(String email) throws Exception {
        return json.writeValueAsString(Map.of("name", "Ana", "email", email, "password", PASSWORD));
    }

    @Test
    void startsWithMigratedDatabase() {
        assertEquals(1, database.queryForObject(
                "select count(*) from flyway_schema_history where version = '1' and success", Integer.class));
    }

    @Test
    void registersAndRejectsDuplicate() throws Exception {
        String email = email();
        mvc.perform(post(REGISTER).contentType(MediaType.APPLICATION_JSON).content(registration(email)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist())
                .andExpect(jsonPath("$.id").isNumber());
        assertTrue(encoder.matches(PASSWORD, users.findByEmail(email).orElseThrow().getPasswordHash()));
        mvc.perform(post(REGISTER).contentType(MediaType.APPLICATION_JSON)
                        .content(registration(email.toUpperCase(java.util.Locale.ROOT))))
                .andExpect(status().isConflict());
    }

    @Test
    void rejectsInvalidInput() throws Exception {
        mvc.perform(post(REGISTER).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    private String createAndLogin(String email) throws Exception {
        mvc.perform(post(REGISTER).contentType(MediaType.APPLICATION_JSON).content(registration(email)))
                .andExpect(status().isCreated());
        String body = json.writeValueAsString(Map.of("email", email, "password", PASSWORD));
        var response = mvc.perform(post(LOGIN).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(900))
                .andReturn().getResponse();
        return "Bearer " + json.readTree(response.getContentAsString()).get("accessToken").asText();
    }

    @Test
    void readsProfileWithSignedToken() throws Exception {
        String email = email();
        String bearer = createAndLogin(email);
        mvc.perform(get(ME).header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(email));
    }

    @Test
    void rejectsWrongPassword() throws Exception {
        String email = email();
        createAndLogin(email);
        String body = json.writeValueAsString(Map.of("email", email, "password", "senha-errada"));
        mvc.perform(post(LOGIN).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void requiresValidToken() throws Exception {
        mvc.perform(get(ME)).andExpect(status().isUnauthorized());
        mvc.perform(get(ME).header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void editsOnlyAuthenticatedAccount() throws Exception {
        String first = email();
        String second = email();
        String bearer = createAndLogin(first);
        createAndLogin(second);
        Long otherId = users.findByEmail(second).orElseThrow().getId();
        String body = json.writeValueAsString(Map.of("name", "Lia", "id", otherId, "email", second));
        mvc.perform(patch(ME).header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(first));
        assertEquals("Lia", users.findByEmail(first).orElseThrow().getName());
        assertEquals("Ana", users.findByEmail(second).orElseThrow().getName());
    }

    @Test
    void rejectsBlankName() throws Exception {
        String bearer = createAndLogin(email());
        mvc.perform(patch(ME).header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\" \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void documentsBearerForProfile() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.paths['/api/v1/users/me'].get.security").isArray());
    }

    @Test
    void allowsOnlyConfiguredFrontendOrigins() throws Exception {
        mvc.perform(options(ME).header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "PATCH"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(options(ME).header("Origin", "http://localhost:5174")
                        .header("Access-Control-Request-Method", "PATCH"))
                .andExpect(status().isForbidden());
    }

    @Test
    void exposesProbesAndMetricsWithoutLogin() throws Exception {
        for (String probe : java.util.List.of("liveness", "readiness")) {
            mvc.perform(get("/actuator/health/" + probe))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
        }
        mvc.perform(get("/actuator/prometheus")).andExpect(status().isOk());
        mvc.perform(get("/actuator/env")).andExpect(status().isUnauthorized());
    }

    @Test
    void preservesCorrelationWhenRegistrationIsQueued() throws Exception {
        String address = email();
        mvc.perform(post(REGISTER).header("X-Correlation-ID", "aula112")
                        .contentType(MediaType.APPLICATION_JSON).content(registration(address)))
                .andExpect(status().isCreated())
                .andExpect(header().string("X-Correlation-ID", "aula112"));
        assertEquals("aula112", database.queryForObject("""
                SELECT correlation_id FROM registration_outbox o JOIN users u ON u.id = o.user_id
                WHERE u.email = ?
                """, String.class, address));
    }
}
