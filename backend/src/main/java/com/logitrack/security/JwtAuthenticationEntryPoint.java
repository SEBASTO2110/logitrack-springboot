package com.logitrack.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;

//401: se intento entrar a una ruta protegida sin token, o con un token invalido/vencido
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        RespuestaJsonError.escribir(response, HttpServletResponse.SC_UNAUTHORIZED,
                "Debes iniciar sesion: el token no existe, es invalido o ya vencio",
                "UNAUTHORIZED");
    }
}
