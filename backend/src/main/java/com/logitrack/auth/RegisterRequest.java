package com.logitrack.auth;

import com.logitrack.model.enums.Rol;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @Schema(example = "maria")
        @NotBlank(message = "El username es obligatorio")
        @Size(min = 3, max = 50, message = "El username debe tener entre 3 y 50 caracteres")
        String username,

        @Schema(example = "maria123")
        @NotBlank(message = "La contraseña es obligatoria")
        @Size(min = 6, max = 60, message = "La contraseña debe tener entre 6 y 60 caracteres")
        String password,

        @Schema(description = "ADMIN o EMPLEADO. Si no se envia queda EMPLEADO. Solo un ADMIN puede crear otro ADMIN",
                example = "EMPLEADO")
        Rol rol
) {
}
