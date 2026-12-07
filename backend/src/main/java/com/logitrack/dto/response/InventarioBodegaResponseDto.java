package com.logitrack.dto.response;

//Lo que hay de un producto dentro de una bodega
public record InventarioBodegaResponseDto(Long productoId, String producto, String categoria, Integer cantidad) {
}
