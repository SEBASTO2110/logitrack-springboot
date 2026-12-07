package com.logitrack.auth;

import com.logitrack.dto.response.UsuarioResponseDto;
import com.logitrack.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "1. Autenticacion", description = "Registro e inicio de sesion (no necesitan token)")
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final UsuarioService usuarioService;

    //http://localhost:8080/auth/register
    @Operation(summary = "Registrar usuario",
            description = "Crea un usuario. Sin rol queda EMPLEADO. Para crear un ADMIN hay que enviar el token de un ADMIN.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Usuario creado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o username repetido"),
            @ApiResponse(responseCode = "403", description = "Se intento crear un ADMIN sin ser ADMIN")
    })
    @SecurityRequirements //sin candado en Swagger
    @PostMapping("/register")
    public ResponseEntity<UsuarioResponseDto> registrar(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarioService.registrar(request));
    }

    //http://localhost:8080/auth/login
    //Body: { "username": "admin", "password": "admin123" }
    @Operation(summary = "Iniciar sesion", description = "Devuelve el token JWT que se envia en el header Authorization: Bearer <token>")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Login correcto, devuelve el token"),
            @ApiResponse(responseCode = "400", description = "Faltan datos"),
            @ApiResponse(responseCode = "401", description = "Credenciales invalidas")
    })
    @SecurityRequirements
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(usuarioService.login(request));
    }
}
