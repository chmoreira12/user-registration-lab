package com.chmoreira.userservice.controller;

import com.chmoreira.userservice.dto.UserResponse;
import com.chmoreira.userservice.dto.RenameRequest;
import jakarta.validation.Valid;
import com.chmoreira.userservice.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users/me")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping
    public UserResponse profile(@AuthenticationPrincipal Jwt jwt) {
        return users.profile(Long.valueOf(jwt.getSubject()));
    }

    @PatchMapping
    public UserResponse rename(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RenameRequest request) {
        return users.rename(Long.valueOf(jwt.getSubject()), request.name());
    }
}
