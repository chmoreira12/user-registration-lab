package com.chmoreira.userservice.service;

import com.chmoreira.userservice.dto.LoginRequest;
import com.chmoreira.userservice.dto.TokenResponse;
import com.chmoreira.userservice.security.Credentials;
import com.chmoreira.userservice.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
public class LoginService {
    private final AuthenticationManager manager;
    private final TokenService tokens;

    public LoginService(AuthenticationManager manager, TokenService tokens) {
        this.manager = manager;
        this.tokens = tokens;
    }

    public TokenResponse login(LoginRequest request) {
        Credentials.checkPassword(request.password());
        var credentials = UsernamePasswordAuthenticationToken.unauthenticated(
                request.email(), request.password());
        var authenticated = manager.authenticate(credentials);
        return tokens.issue(authenticated.getName());
    }
}
