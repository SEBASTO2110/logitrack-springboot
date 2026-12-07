package com.logitrack.exception;

/*
 * Error de una regla del negocio -> responde 400.
 * Ejemplos: stock insuficiente, bodega llena, una ENTRADA sin bodega destino,
 * borrar un producto que ya tiene movimientos.
 */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String message) {
        super(message);
    }
}
