package com.logitrack.controller;

import com.logitrack.dto.request.BodegaRequestDto;
import com.logitrack.dto.response.BodegaResponseDto;
import com.logitrack.dto.response.InventarioBodegaResponseDto;
import com.logitrack.service.BodegaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "2. Bodegas", description = "CRUD de bodegas. Crear, editar y eliminar: solo ADMIN")
@RestController
//http://localhost:8080/bodegas
@RequestMapping("/bodegas")
@RequiredArgsConstructor
public class BodegaController {
    private final BodegaService bodegaService;

    @Operation(summary = "Crear bodega (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Bodega creada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos"),
            @ApiResponse(responseCode = "401", description = "Sin token"),
            @ApiResponse(responseCode = "403", description = "No es ADMIN")
    })
    @PostMapping
    public ResponseEntity<BodegaResponseDto> crear(@Valid @RequestBody BodegaRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bodegaService.guardar(dto));
    }

    @Operation(summary = "Listar bodegas")
    @GetMapping
    public ResponseEntity<List<BodegaResponseDto>> listar() {
        return ResponseEntity.ok(bodegaService.listar());
    }

    //http://localhost:8080/bodegas/1
    @Operation(summary = "Buscar bodega por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega encontrada"),
            @ApiResponse(responseCode = "404", description = "La bodega no existe")
    })
    @GetMapping("/{id}")
    public ResponseEntity<BodegaResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.buscarId(id));
    }

    //http://localhost:8080/bodegas/1/inventario
    @Operation(summary = "Inventario de una bodega", description = "Productos y cantidades guardados en la bodega")
    @GetMapping("/{id}/inventario")
    public ResponseEntity<List<InventarioBodegaResponseDto>> inventario(@PathVariable Long id) {
        return ResponseEntity.ok(bodegaService.inventario(id));
    }

    @Operation(summary = "Actualizar bodega (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Bodega actualizada"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos o capacidad menor al stock actual"),
            @ApiResponse(responseCode = "404", description = "La bodega no existe")
    })
    @PutMapping("/{id}")
    public ResponseEntity<BodegaResponseDto> actualizar(@PathVariable Long id, @Valid @RequestBody BodegaRequestDto dto) {
        return ResponseEntity.ok(bodegaService.actualizar(dto, id));
    }

    @Operation(summary = "Eliminar bodega (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Bodega eliminada"),
            @ApiResponse(responseCode = "400", description = "Tiene movimientos registrados"),
            @ApiResponse(responseCode = "404", description = "La bodega no existe")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        bodegaService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
