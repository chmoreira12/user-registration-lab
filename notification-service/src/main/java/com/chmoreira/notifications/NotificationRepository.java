package com.chmoreira.notifications;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    Optional<Notification> findByUserId(Long userId);

    @Modifying
    @Query(value = """
            INSERT INTO notifications(event_id, user_id, message, status)
            VALUES (:eventId, :userId, :message, 'PROCESSED')
            ON CONFLICT (user_id) DO UPDATE
            SET status = 'PROCESSED', message = excluded.message, created_at = now()
            WHERE notifications.status = 'FAILED' AND notifications.event_id = excluded.event_id
            """, nativeQuery = true)
    int process(UUID eventId, long userId, String message);

    @Modifying
    @Query(value = """
            INSERT INTO notifications(event_id, user_id, message, status)
            VALUES (:eventId, :userId, 'Falha no processamento.', 'FAILED')
            ON CONFLICT DO NOTHING
            """, nativeQuery = true)
    int fail(UUID eventId, long userId);
}
