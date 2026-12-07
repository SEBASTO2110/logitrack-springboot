package com.logitrack.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @Schema(example = "admin")
        @NotBlank(message = "El username es obligatorio")
        String username,

        @Schema(example = "admin123")
        @NotBlank(message = "La contraseña es obligatoria")
        String password
) {
}
