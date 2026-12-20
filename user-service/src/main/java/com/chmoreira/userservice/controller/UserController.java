package com.chmoreira.userservice.controller;

import com.chmoreira.userservice.dto.UserResponse;
import com.chmoreira.userservice.dto.RenameRequest;
import jakarta.validation.Valid;
import com.chmoreira.userservice.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.ProblemDetail;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/users/me")
public class UserController {
    private final UserService users;

    public UserController(UserService users) {
        this.users = users;
    }

    @Operation(summary = "Consultar meu perfil")
    @ApiResponse(responseCode = "200", description = "Perfil encontrado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content)
    @ApiResponse(responseCode = "404", description = "Conta ausente",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping
    public UserResponse profile(@AuthenticationPrincipal Jwt jwt) {
        return users.profile(Long.valueOf(jwt.getSubject()));
    }

    @Operation(summary = "Editar meu nome")
    @ApiResponse(responseCode = "200", description = "Nome atualizado", useReturnTypeSchema = true)
    @ApiResponse(responseCode = "400", description = "Nome inválido",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente ou inválido", content = @Content)
    @ApiResponse(responseCode = "404", description = "Conta ausente",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @PatchMapping
    public UserResponse rename(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody RenameRequest request) {
        return users.rename(Long.valueOf(jwt.getSubject()), request.name());
    }
}
