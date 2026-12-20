package com.chmoreira.userservice.messaging;

import java.time.Instant;
import java.util.UUID;

public record UserRegistered(UUID eventId, long userId, String name, Instant createdAt, String correlationId) {
    public UserRegistered(UUID eventId, long userId, String name, Instant createdAt) {
        this(eventId, userId, name, createdAt, eventId.toString());
    }
}
