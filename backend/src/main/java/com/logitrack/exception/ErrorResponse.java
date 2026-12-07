package com.logitrack.exception;

import java.time.LocalDateTime;

/**
 * Formato de todas las respuestas de error:
 * {
 *     "timestamp": "2026-12-06T10:15:30",
 *     "status": 404,
 *     "message": "Bodega con id 99 no encontrada",
 *     "errorCode": "RESOURCE_NOT_FOUND"
 * }
 */
public record ErrorResponse(LocalDateTime timestamp, int status, String message, String errorCode) {
}
