package com.chmoreira.notifications;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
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
}
