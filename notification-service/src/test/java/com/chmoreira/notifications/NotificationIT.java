package com.chmoreira.notifications;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import java.util.List;
import java.util.Map;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.beans.factory.annotation.Value;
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

    @Test
    void deliversOnceAndRecoversFailedEvent() throws Exception {
        long id = java.util.concurrent.ThreadLocalRandom.current().nextLong(1, Long.MAX_VALUE);
        var event = new UserRegistered(UUID.randomUUID(), id, "Ana", Instant.now());
        notifications.failed(event);
        assertEquals(Notification.Status.FAILED, notifications.current(id).status());

        kafka.send("user.registered", Long.toString(id), json.writeValueAsString(event))
                .get(10, TimeUnit.SECONDS);
        await().atMost(Duration.ofSeconds(30)).untilAsserted(() ->
                assertEquals(Notification.Status.PROCESSED, notifications.current(id).status()));

        var processed = notifications.current(id);
        assertEquals("Boas-vindas, Ana!", processed.message());
        notifications.welcome(event);
        notifications.failed(event);
        assertEquals(processed, notifications.current(id));
    }

    @Test
    void quarantinesInvalidJson(@Value("${spring.kafka.bootstrap-servers}") String broker) throws Exception {
        var settings = Map.<String, Object>of("bootstrap.servers", broker, "auto.offset.reset", "earliest",
                "group.id", "dlt-test-" + UUID.randomUUID());
        try (var reader = new KafkaConsumer<>(settings, new StringDeserializer(), new StringDeserializer())) {
            reader.subscribe(List.of("user.registered.DLT"));
            String invalid = "invalid-" + UUID.randomUUID();
            kafka.send("user.registered", invalid).get(10, TimeUnit.SECONDS);
            await().pollInSameThread().atMost(Duration.ofSeconds(30)).until(() -> {
                for (var record : reader.poll(Duration.ofMillis(500))) {
                    if (invalid.equals(record.value())) return true;
                }
                return false;
            });
        }
    }
}
