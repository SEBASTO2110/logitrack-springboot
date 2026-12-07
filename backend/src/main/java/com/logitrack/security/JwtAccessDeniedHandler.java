package com.logitrack.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

//403: el usuario si inicio sesion pero su rol no tiene permiso (ej. un EMPLEADO borrando una bodega)
@Component
public class JwtAccessDeniedHandler implements AccessDeniedHandler {

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        RespuestaJsonError.escribir(response, HttpServletResponse.SC_FORBIDDEN,
                "No tienes permisos para realizar esta accion",
                "FORBIDDEN");
    }
}
