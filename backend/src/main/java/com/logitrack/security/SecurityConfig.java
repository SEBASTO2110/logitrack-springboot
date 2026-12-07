package com.logitrack.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@RequiredArgsConstructor
@EnableMethodSecurity //permite usar @PreAuthorize en los controladores
public class SecurityConfig {
    private final JwtFilter jwtFilter;
    private final JwtAuthenticationEntryPoint authenticationEntryPoint;
    private final JwtAccessDeniedHandler accessDeniedHandler;

    //Origenes permitidos (application.properties -> app.cors.allowed-origins). "*" = cualquiera
    @Value("${app.cors.allowed-origins}")
    private List<String> allowedOrigins;

    //CORS: deja que el frontend (Live Server, puerto 5500) consuma la API
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(allowedOrigins);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    //Cifra las contraseñas con BCrypt (de un solo sentido: no se descifra, solo se compara)
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                //Sin CSRF: la API no usa sesiones ni formularios, usa JWT
                .csrf(csrf -> csrf.disable())
                //Sin sesiones: cada peticion trae su token
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        //Rutas libres (sin token)
                        .requestMatchers("/auth/login", "/auth/register").permitAll()
                        .requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/swagger-ui.html").permitAll()
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        //Solo ADMIN: ver auditorias
                        .requestMatchers("/auditorias/**").hasRole("ADMIN")
                        //Solo ADMIN: crear, editar y borrar bodegas y productos
                        .requestMatchers(HttpMethod.POST, "/bodegas/**", "/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/bodegas/**", "/productos/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/bodegas/**", "/productos/**").hasRole("ADMIN")
                        //Todo lo demas (/bodegas, /productos, /movimientos, /reportes...): cualquier usuario logueado
                        .anyRequest().authenticated())
                //Respuestas JSON para 401 (sin token) y 403 (sin permiso)
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}
