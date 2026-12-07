package com.logitrack.dto.request;

import com.logitrack.model.enums.TipoMovimiento;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/*
 * La fecha y el usuario responsable NO se envian: la fecha es la del momento
 * y el usuario se saca del token del empleado logueado.
 *
 * ENTRADA       -> bodegaDestinoId
 * SALIDA        -> bodegaOrigenId
 * TRANSFERENCIA -> bodegaOrigenId y bodegaDestinoId
 */
@Schema(description = "Datos para registrar un movimiento de inventario")
public record MovimientoRequestDto(
        @Schema(description = "ENTRADA, SALIDA o TRANSFERENCIA", example = "TRANSFERENCIA")
        @NotNull(message = "El tipo de movimiento es obligatorio")
        TipoMovimiento tipo,

        @Schema(description = "Bodega de donde sale la mercancia (SALIDA y TRANSFERENCIA)", example = "1")
        Long bodegaOrigenId,

        @Schema(description = "Bodega a donde llega la mercancia (ENTRADA y TRANSFERENCIA)", example = "2")
        Long bodegaDestinoId,

        @NotEmpty(message = "El movimiento debe tener al menos un producto")
        @Valid //valida tambien cada detalle de la lista
        List<DetalleMovimientoRequestDto> detalles
) {
}
