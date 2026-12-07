package com.logitrack.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Producto y cantidad que se mueve")
public record DetalleMovimientoRequestDto(
        @Schema(description = "Id del producto", example = "1")
        @NotNull(message = "El producto es obligatorio")
        Long productoId,

        @Schema(description = "Cantidad de unidades", example = "10")
        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad minima es 1")
        @Max(value = 100000, message = "La cantidad maxima por producto es 100.000")
        Integer cantidad
) {
}
