package com.logitrack.auth;

//Respuesta del login: { "token": "eyJ...", "tipo": "Bearer", "username": "admin", "rol": "ADMIN", ... }
public record LoginResponse(String token, String tipo, String username, String rol, long expiraEnMinutos) {
}
