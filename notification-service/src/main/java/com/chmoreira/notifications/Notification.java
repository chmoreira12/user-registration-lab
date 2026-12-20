package com.chmoreira.notifications;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long userId;
    private UUID eventId;
    private String message;
    @Enumerated(EnumType.STRING)
    private Status status;
    private Instant createdAt;

    public enum Status { PENDING, PROCESSED, FAILED }

    public String getMessage() { return message; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
