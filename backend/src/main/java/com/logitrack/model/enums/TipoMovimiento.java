package com.logitrack.model.enums;

/*
 * ENTRADA       -> llega mercancia a una bodega (solo bodega destino)
 * SALIDA        -> sale mercancia de una bodega (solo bodega origen)
 * TRANSFERENCIA -> pasa mercancia de una bodega a otra (origen y destino)
 */
public enum TipoMovimiento {
    ENTRADA,
    SALIDA,
    TRANSFERENCIA
}
