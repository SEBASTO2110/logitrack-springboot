package com.logitrack.security;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/*
 * Filtro que revisa el "carnet" (token) en cada peticion.
 * Header esperado -> Authorization: Bearer eyJhbGciOi...
 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {
    private final JwtService jwtService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            //Quitamos el prefijo "Bearer "
            String token = header.substring(7);
            Claims claims = jwtService.validarToken(token);

            if (claims != null) {
                String username = claims.getSubject();
                String rol = claims.get("rol", String.class);
                /*
                 * Registramos al usuario como autenticado y le damos su rol.
                 * Spring Security espera los roles con el prefijo ROLE_ (ROLE_ADMIN, ROLE_EMPLEADO),
                 * asi funcionan hasRole("ADMIN") y @PreAuthorize.
                 */
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_" + rol))
                );
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }

        //Siempre se continua la cadena de filtros (con o sin token).
        //Spring Security decide despues si la ruta exige autenticacion.
        chain.doFilter(request, response);
    }
}
