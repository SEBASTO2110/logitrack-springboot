package com.logitrack.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;

@Service
public class JwtService {
    /*
     * Clave secreta con la que se firma el token.
     * Se lee de application.properties -> variable de entorno JWT_SECRET.
     * Solo quien tiene esta clave puede generar tokens validos.
     */
    @Value("${jwt.secret}")
    private String secret;

    //Duracion del token (application.properties -> jwt.expiration-minutes)
    @Value("${jwt.expiration-minutes}")
    private long expirationMinutes;

    //Convierte el texto secreto en una llave valida para firmar con HS256
    private Key getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /*
     * Genera el token. ¿Que lleva adentro (payload)?
     * - sub -> username
     * - rol -> ADMIN o EMPLEADO (para saber que puede hacer)
     * - iat -> fecha de creacion
     * - exp -> fecha de expiracion
     * Y al final la firma digital.
     */
    public String generateToken(String username, String rol) {
        return Jwts.builder()
                .setSubject(username)
                .claim("rol", rol)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expirationMinutes * 60 * 1000))
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /*
     * Valida el token:
     * - que la firma sea correcta (no fue inventado ni modificado)
     * - que no este vencido
     * Si todo esta bien devuelve los datos (claims): username y rol. Si algo falla devuelve null.
     */
    public Claims validarToken(String token) {
        try {
            return Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            return null;
        }
    }

    public long getExpirationMinutes() {
        return expirationMinutes;
    }
}
