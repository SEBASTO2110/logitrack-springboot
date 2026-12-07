package com.logitrack.dto.response;

//Fila del reporte: cuantas unidades de un producto se han movido y en cuantos movimientos
public record ProductoMovidoDto(Long productoId, String producto, Long unidadesMovidas, Long cantidadMovimientos) {
}
