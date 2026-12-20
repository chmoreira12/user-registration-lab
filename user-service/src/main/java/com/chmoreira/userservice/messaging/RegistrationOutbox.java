package com.chmoreira.userservice.messaging;

import com.chmoreira.userservice.entity.User;
import java.util.List;
import org.slf4j.MDC;
import java.util.UUID;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class RegistrationOutbox {
    private final JdbcTemplate jdbc;

    public RegistrationOutbox(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void enqueue(User user) {
        UUID eventId = UUID.randomUUID();
        String correlation = MDC.get("correlationId");
        jdbc.update("""
                INSERT INTO registration_outbox(event_id, user_id, name, created_at, correlation_id)
                VALUES (?, ?, ?, ?, ?)
                """, eventId, user.getId(), user.getName(), java.sql.Timestamp.from(user.getCreatedAt()),
                correlation == null ? eventId.toString() : correlation);
    }

    public List<UserRegistered> pending() {
        return jdbc.query("""
                SELECT event_id, user_id, name, created_at, correlation_id FROM registration_outbox
                WHERE published_at IS NULL ORDER BY created_at LIMIT 20
                """, (row, index) -> new UserRegistered(row.getObject("event_id", UUID.class),
                row.getLong("user_id"), row.getString("name"), row.getTimestamp("created_at").toInstant(),
                row.getString("correlation_id")));
    }

    public void markPublished(UUID eventId) {
        jdbc.update("UPDATE registration_outbox SET published_at = now() WHERE event_id = ?", eventId);
    }
}
