package com.logitrack.service;

import com.logitrack.dto.request.ProductoRequestDto;
import com.logitrack.dto.response.ProductoResponseDto;

import java.util.List;

public interface ProductoService {

    ProductoResponseDto guardar(ProductoRequestDto dto);

    ProductoResponseDto actualizar(ProductoRequestDto dto, Long id);

    List<ProductoResponseDto> listar(String categoria);

    ProductoResponseDto buscarId(Long id);

    void eliminar(Long id);

    //Productos con stock menor al limite (por defecto 10)
    List<ProductoResponseDto> stockBajo(Integer limite);
}
