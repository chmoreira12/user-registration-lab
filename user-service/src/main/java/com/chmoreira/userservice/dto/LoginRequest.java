package com.chmoreira.userservice.dto;

import jakarta.validation.constraints.*;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginRequest(
        @NotBlank @Email @Size(max = 255)
        @Schema(example = "ana@example.com") String email,
        @NotBlank @Size(max = 72)
        @Schema(example = "Exemplo-somente-local-123", accessMode = Schema.AccessMode.WRITE_ONLY, description = "Até 72 bytes em UTF-8") String password) {
}
