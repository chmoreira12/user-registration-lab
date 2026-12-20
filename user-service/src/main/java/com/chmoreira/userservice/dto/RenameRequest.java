package com.chmoreira.userservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;

public record RenameRequest(@NotBlank @Size(max = 100)
        @Schema(example = "Ana Lima") String name) {
}
