package com.logitrack.security;

import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDateTime;

/*
 * Los errores 401 y 403 de seguridad ocurren ANTES de llegar al controlador,
 * por eso el GlobalExceptionHandler no los alcanza a ver.
 * Esta clase escribe la respuesta en el mismo formato JSON que ErrorResponse.
 */
final class RespuestaJsonError {

    private RespuestaJsonError() {
    }

    static void escribir(HttpServletResponse response, int status, String message, String errorCode)
            throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.getWriter().write(
                "{\"timestamp\":\"" + LocalDateTime.now() + "\","
                        + "\"status\":" + status + ","
                        + "\"message\":\"" + message + "\","
                        + "\"errorCode\":\"" + errorCode + "\"}"
        );
    }
}
