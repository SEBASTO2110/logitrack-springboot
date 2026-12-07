package com.logitrack.controller;

import com.logitrack.dto.response.AuditoriaResponseDto;
import com.logitrack.model.enums.TipoOperacion;
import com.logitrack.service.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "5. Auditorias", description = "Historial automatico de cambios (solo ADMIN)")
@RestController
//http://localhost:8080/auditorias
@RequestMapping("/auditorias")
@RequiredArgsConstructor
public class AuditoriaController {
    private final AuditoriaService auditoriaService;

    //http://localhost:8080/auditorias?usuario=admin&operacion=UPDATE (todos los filtros son opcionales)
    @Operation(summary = "Consultar auditorias",
            description = "Filtros opcionales: usuario, operacion (INSERT, UPDATE, DELETE) y entidad (Bodega, Producto, Movimiento)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de auditorias"),
            @ApiResponse(responseCode = "403", description = "No es ADMIN")
    })
    @GetMapping
    public ResponseEntity<List<AuditoriaResponseDto>> listar(
            @Parameter(example = "admin") @RequestParam(required = false) String usuario,
            @Parameter(description = "INSERT, UPDATE o DELETE") @RequestParam(required = false) TipoOperacion operacion,
            @Parameter(example = "Producto") @RequestParam(required = false) String entidad) {
        return ResponseEntity.ok(auditoriaService.listar(usuario, operacion, entidad));
    }
}
