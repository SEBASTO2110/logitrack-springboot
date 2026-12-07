package com.logitrack.mapper;

import com.logitrack.dto.response.AuditoriaResponseDto;
import com.logitrack.model.Auditoria;
import org.springframework.stereotype.Component;

@Component
public class AuditoriaMapper {

    public AuditoriaResponseDto entityToDto(Auditoria a) {
        if (a == null) return null;
        return new AuditoriaResponseDto(a.getId(), a.getOperacion(), a.getFecha(), a.getUsuario(),
                a.getEntidad(), a.getEntidadId(), a.getValoresAnteriores(), a.getValoresNuevos());
    }
}
