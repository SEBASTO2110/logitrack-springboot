package com.logitrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/*
 * Swagger: http://localhost:8080/swagger-ui.html
 * El esquema "bearerAuth" agrega el boton Authorize para pegar el token JWT.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("LogiTrack - Sistema de gestion de bodegas")
                        .version("1.0")
                        .description("""
                                API para administrar bodegas, productos y movimientos de inventario \
                                (entradas, salidas y transferencias) con auditoria automatica de cambios.

                                **Como probar:** 1) POST /auth/login con admin / admin123. \
                                2) Copiar el token. 3) Boton **Authorize** y pegar el token.""")
                        .contact(new Contact().name("LogiTrack S.A.")))
                .components(new Components()
                        .addSecuritySchemes("bearerAuth", new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")))
                .addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
    }
}
