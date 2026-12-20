package com.chmoreira.notifications;

import java.time.Instant;
import java.util.UUID;

public record UserRegistered(UUID eventId, long userId, String name, Instant createdAt) {
}
