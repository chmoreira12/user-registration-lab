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
}
