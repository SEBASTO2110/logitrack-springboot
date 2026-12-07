package com.logitrack.controller;

import com.logitrack.dto.request.ProductoRequestDto;
import com.logitrack.dto.response.ProductoResponseDto;
import com.logitrack.service.ProductoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "3. Productos", description = "CRUD de productos. Crear, editar y eliminar: solo ADMIN. El stock cambia con movimientos")
@RestController
//http://localhost:8080/productos
@RequestMapping("/productos")
@RequiredArgsConstructor
public class ProductoController {
    private final ProductoService productoService;

    @Operation(summary = "Crear producto (ADMIN)", description = "El producto empieza con stock 0; el stock se carga con una ENTRADA")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Producto creado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos"),
            @ApiResponse(responseCode = "403", description = "No es ADMIN")
    })
    @PostMapping
    public ResponseEntity<ProductoResponseDto> crear(@Valid @RequestBody ProductoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.guardar(dto));
    }

    //http://localhost:8080/productos?categoria=Tecnologia (la categoria es opcional)
    @Operation(summary = "Listar productos", description = "Filtro opcional por categoria")
    @GetMapping
    public ResponseEntity<List<ProductoResponseDto>> listar(
            @Parameter(description = "Categoria", example = "Tecnologia")
            @RequestParam(required = false) String categoria) {
        return ResponseEntity.ok(productoService.listar(categoria));
    }

    //http://localhost:8080/productos/stock-bajo?limite=10
    @Operation(summary = "Productos con stock bajo", description = "Productos con stock menor al limite (por defecto 10)")
    @GetMapping("/stock-bajo")
    public ResponseEntity<List<ProductoResponseDto>> stockBajo(
            @RequestParam(defaultValue = "10") Integer limite) {
        return ResponseEntity.ok(productoService.stockBajo(limite));
    }

    @Operation(summary = "Buscar producto por id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Producto encontrado"),
            @ApiResponse(responseCode = "404", description = "El producto no existe")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ProductoResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(productoService.buscarId(id));
    }

    @Operation(summary = "Actualizar producto (ADMIN)", description = "Actualiza nombre, categoria y precio (no el stock)")
    @PutMapping("/{id}")
    public ResponseEntity<ProductoResponseDto> actualizar(@PathVariable Long id, @Valid @RequestBody ProductoRequestDto dto) {
        return ResponseEntity.ok(productoService.actualizar(dto, id));
    }

    @Operation(summary = "Eliminar producto (ADMIN)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Producto eliminado"),
            @ApiResponse(responseCode = "400", description = "Ya aparece en movimientos"),
            @ApiResponse(responseCode = "404", description = "El producto no existe")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        productoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
