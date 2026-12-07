package com.logitrack.dto.response;

/*
 * Fila del reporte: stock total de una bodega.
 * Se llena directo desde una consulta JPQL con "select new ...".
 */
public record StockBodegaDto(Long bodegaId, String bodega, Integer capacidad, Long stockTotal) {
}
