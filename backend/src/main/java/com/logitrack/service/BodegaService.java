package com.logitrack.service;

import com.logitrack.dto.request.BodegaRequestDto;
import com.logitrack.dto.response.BodegaResponseDto;
import com.logitrack.dto.response.InventarioBodegaResponseDto;

import java.util.List;

public interface BodegaService {

    BodegaResponseDto guardar(BodegaRequestDto dto);

    BodegaResponseDto actualizar(BodegaRequestDto dto, Long id);

    List<BodegaResponseDto> listar();

    BodegaResponseDto buscarId(Long id);

    void eliminar(Long id);

    //Productos y cantidades que hay dentro de una bodega
    List<InventarioBodegaResponseDto> inventario(Long id);
}
