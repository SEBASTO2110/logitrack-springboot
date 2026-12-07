package com.logitrack.security;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/*
 * Ayuda para saber QUIEN esta haciendo la peticion (el usuario que viene en el token).
 * Se usa en los movimientos (usuario responsable) y en la auditoria.
 */
public final class UsuarioActual {

    private UsuarioActual() {
    }

    //Devuelve el username del token, o null si nadie ha iniciado sesion
    public static String username() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return auth.getName();
    }

    public static boolean esAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
