package com.chmoreira.userservice.controller;

import com.chmoreira.userservice.dto.LoginRequest;
import com.chmoreira.userservice.dto.TokenResponse;
import com.chmoreira.userservice.service.LoginService;
import com.chmoreira.userservice.dto.RegisterRequest;
import com.chmoreira.userservice.dto.UserResponse;
import com.chmoreira.userservice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserService users;

    private final LoginService loginService;

    public AuthController(UserService users, LoginService loginService) {
        this.loginService = loginService;
        this.users = users;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return users.register(request);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }
}
