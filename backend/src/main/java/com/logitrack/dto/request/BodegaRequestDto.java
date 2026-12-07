package com.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

@Schema(description = "Datos para crear o actualizar una bodega")
public record BodegaRequestDto(
        @Schema(description = "Nombre de la bodega", example = "Bodega Norte")
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
        String nombre,

        @Schema(description = "Ciudad o direccion", example = "Bogota - Calle 80 #45-12")
        @NotBlank(message = "La ubicacion es obligatoria")
        @Size(min = 3, max = 120, message = "La ubicacion debe tener entre 3 y 120 caracteres")
        String ubicacion,

        @Schema(description = "Capacidad maxima en unidades", example = "5000")
        @NotNull(message = "La capacidad es obligatoria")
        @Min(value = 1, message = "La capacidad minima es 1 unidad")
        @Max(value = 1000000, message = "La capacidad maxima es 1.000.000 unidades")
        Integer capacidad,

        @Schema(description = "Nombre del encargado", example = "Carlos Ramirez")
        @NotBlank(message = "El encargado es obligatorio")
        @Size(min = 3, max = 80, message = "El encargado debe tener entre 3 y 80 caracteres")
        String encargado
) {
}
