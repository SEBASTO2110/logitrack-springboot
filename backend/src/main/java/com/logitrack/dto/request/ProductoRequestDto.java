package com.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/*
 * El stock NO viene en el request: un producto nuevo empieza con stock 0
 * y el stock solo cambia con movimientos (ENTRADA, SALIDA, TRANSFERENCIA).
 */
@Schema(description = "Datos para crear o actualizar un producto")
public record ProductoRequestDto(
        @Schema(description = "Nombre del producto", example = "Monitor 24 pulgadas")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 2, max = 80, message = "El nombre debe tener entre 2 y 80 caracteres")
        String nombre,

        @Schema(description = "Categoria", example = "Tecnologia")
        @NotBlank(message = "La categoria es obligatoria")
        @Size(min = 2, max = 50, message = "La categoria debe tener entre 2 y 50 caracteres")
        String categoria,

        @Schema(description = "Precio unitario", example = "650000")
        @NotNull(message = "El precio es obligatorio")
        @Positive(message = "El precio debe ser mayor a 0")
        @Digits(integer = 10, fraction = 2, message = "El precio admite maximo 10 digitos y 2 decimales")
        BigDecimal precio
) {
}
