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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.ProblemDetail;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final UserService users;

    private final LoginService loginService;

    public AuthController(UserService users, LoginService loginService) {
        this.loginService = loginService;
        this.users = users;
    }

    @Operation(summary = "Cadastrar conta")
    @ApiResponse(responseCode = "201", description = "Conta criada", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "E-mail existente",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return users.register(request);
    }

    @Operation(summary = "Obter token de acesso")
    @ApiResponse(responseCode = "200", description = "Token emitido", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Dados inválidos",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Credenciais inválidas",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return loginService.login(request);
    }
}
