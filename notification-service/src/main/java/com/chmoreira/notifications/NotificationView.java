package com.chmoreira.notifications;

import java.time.Instant;

public record NotificationView(Notification.Status status, String message, Instant createdAt) {
    static NotificationView from(Notification item) {
        return new NotificationView(item.getStatus(), item.getMessage(), item.getCreatedAt());
    }

    static NotificationView pending() {
        return new NotificationView(Notification.Status.PENDING, "Aguardando processamento.", null);
    }
}
