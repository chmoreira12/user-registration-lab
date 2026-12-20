package com.chmoreira.notifications;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class NotificationController {
    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping("/api/v1/notifications/me")
    public NotificationView current(@AuthenticationPrincipal Jwt token) {
        return service.current(Long.valueOf(token.getSubject()));
    }
}
