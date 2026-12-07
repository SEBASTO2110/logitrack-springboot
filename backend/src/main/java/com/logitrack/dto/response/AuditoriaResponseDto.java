package com.logitrack.dto.response;

import com.logitrack.model.enums.TipoOperacion;

import java.time.LocalDateTime;

public record AuditoriaResponseDto(
        Long id,
        TipoOperacion operacion,
        LocalDateTime fecha,
        String usuario,
        String entidad,
        Long entidadId,
        String valoresAnteriores,
        String valoresNuevos
) {
}
