package com.chmoreira.notifications;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notifications;

    public NotificationService(NotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Transactional(readOnly = true)
    public NotificationView current(Long userId) {
        return notifications.findByUserId(userId)
                .map(NotificationView::from)
                .orElseGet(NotificationView::pending);
    }

    @Transactional
    public void welcome(UserRegistered event) {
        String message = "Boas-vindas, " + event.name() + "!";
        if (notifications.process(event.eventId(), event.userId(), message) == 1) {
            log.info("Envio simulado de boas-vindas para a conta {}", event.userId());
        }
    }

    @Transactional
    public void failed(UserRegistered event) {
        notifications.fail(event.eventId(), event.userId());
    }
}
