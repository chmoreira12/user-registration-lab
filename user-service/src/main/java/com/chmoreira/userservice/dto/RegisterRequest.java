package com.chmoreira.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

public record RegisterRequest(
        @NotBlank @Size(max = 100)
        @Schema(example = "Ana Lima") String name,
        @NotBlank @Email @Size(max = 255)
        @Schema(example = "ana@example.com") String email,
        @NotBlank @Size(min = 8, max = 72)
        @Schema(example = "Exemplo-somente-local-123", accessMode = Schema.AccessMode.WRITE_ONLY, description = "Até 72 bytes em UTF-8") String password) {
}
