package com.chmoreira.userservice.messaging;

import com.chmoreira.userservice.entity.User;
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
}
