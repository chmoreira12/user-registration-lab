package com.chmoreira.notifications;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class RegistrationListener {
    private final NotificationService notifications;
    private final ObjectMapper json;

    public RegistrationListener(NotificationService notifications, ObjectMapper json) {
        this.notifications = notifications;
        this.json = json;
    }

    @KafkaListener(topics = "user.registered")
    public void receive(String value) {
        var event = parse(value);
        String id = event.correlationId();
        if (id == null || !id.matches("[A-Za-z0-9_-]{1,64}")) {
            id = event.eventId().toString();
        }
        try (var ignored = org.slf4j.MDC.putCloseable("correlationId", id)) {
            notifications.welcome(event);
        }
    }

    UserRegistered parse(String value) {
        try {
            if (value == null) throw new IllegalArgumentException("Evento vazio");
            var event = json.readValue(value, UserRegistered.class);
            if (event == null || event.userId() <= 0 || event.eventId() == null || event.createdAt() == null
                    || event.name() == null || event.name().isBlank() || event.name().length() > 100) {
                throw new IllegalArgumentException("Cadastro incompleto");
            }
            return event;
        } catch (JsonProcessingException malformed) {
            throw new IllegalArgumentException("JSON inválido");
        }
    }
}
