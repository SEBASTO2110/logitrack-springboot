package com.logitrack.dto.response;

import com.logitrack.model.enums.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.List;

public record MovimientoResponseDto(
        Long id,
        LocalDateTime fecha,
        TipoMovimiento tipo,
        String usuario,
        Long bodegaOrigenId,
        String bodegaOrigen,
        Long bodegaDestinoId,
        String bodegaDestino,
        Integer totalUnidades,
        List<DetalleMovimientoResponseDto> detalles
) {
}
