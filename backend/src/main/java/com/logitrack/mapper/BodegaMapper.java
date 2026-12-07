package com.logitrack.mapper;

import com.logitrack.dto.request.BodegaRequestDto;
import com.logitrack.dto.response.BodegaResponseDto;
import com.logitrack.model.Bodega;
import org.springframework.stereotype.Component;

@Component
public class BodegaMapper {

    // DTO A ENTIDAD
    public Bodega dtoToEntity(BodegaRequestDto dto) {
        if (dto == null) return null;
        Bodega b = new Bodega();
        updateEntityFromDto(dto, b);
        return b;
    }

    // ENTIDAD A DTO
    public BodegaResponseDto entityToDto(Bodega b) {
        if (b == null) return null;
        return new BodegaResponseDto(b.getId(), b.getNombre(), b.getUbicacion(), b.getCapacidad(), b.getEncargado());
    }

    public void updateEntityFromDto(BodegaRequestDto dto, Bodega b) {
        if (dto == null || b == null) return;
        b.setNombre(dto.nombre());
        b.setUbicacion(dto.ubicacion());
        b.setCapacidad(dto.capacidad());
        b.setEncargado(dto.encargado());
    }
}
