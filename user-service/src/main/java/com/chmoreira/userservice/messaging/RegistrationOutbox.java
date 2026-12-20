package com.chmoreira.userservice.messaging;

import com.chmoreira.userservice.entity.User;
import java.util.List;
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
        jdbc.update("""
                INSERT INTO registration_outbox(event_id, user_id, name, created_at)
                VALUES (?, ?, ?, ?)
                """, UUID.randomUUID(), user.getId(), user.getName(), java.sql.Timestamp.from(user.getCreatedAt()));
    }

    public List<UserRegistered> pending() {
        return jdbc.query("""
                SELECT event_id, user_id, name, created_at FROM registration_outbox
                WHERE published_at IS NULL ORDER BY created_at LIMIT 20
                """, (row, index) -> new UserRegistered(row.getObject("event_id", UUID.class),
                row.getLong("user_id"), row.getString("name"), row.getTimestamp("created_at").toInstant()));
    }

    public void markPublished(UUID eventId) {
        jdbc.update("UPDATE registration_outbox SET published_at = now() WHERE event_id = ?", eventId);
    }
}
