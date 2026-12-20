package com.chmoreira.notifications;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.kafka.KafkaContainer;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class NotificationIT {
    @MockitoBean JwtDecoder decoder;
    @Autowired MockMvc mvc;
    @Autowired KafkaTemplate<String, String> kafka;
    @Autowired ObjectMapper json;
    @Autowired NotificationService notifications;

    @DynamicPropertySource
    static void broker(DynamicPropertyRegistry props) {
        String external = System.getenv("KAFKA_TEST_BOOTSTRAP");
        if (external != null) {
            props.add("spring.kafka.bootstrap-servers", () -> external);
            return;
        }
        var broker = new KafkaContainer("apache/kafka:3.9.1");
        broker.start();
        props.add("spring.kafka.bootstrap-servers", broker::getBootstrapServers);
    }

    @Test
    void requiresLogin() throws Exception {
        mvc.perform(get("/api/v1/notifications/me")).andExpect(status().isUnauthorized());
    }
}
