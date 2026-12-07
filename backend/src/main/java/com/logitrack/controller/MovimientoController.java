package com.logitrack.controller;

import com.logitrack.dto.request.MovimientoRequestDto;
import com.logitrack.dto.response.MovimientoResponseDto;
import com.logitrack.model.enums.TipoMovimiento;
import com.logitrack.service.MovimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "4. Movimientos", description = "Entradas, salidas y transferencias de inventario (ADMIN y EMPLEADO)")
@RestController
//http://localhost:8080/movimientos
@RequestMapping("/movimientos")
@RequiredArgsConstructor
public class MovimientoController {
    private final MovimientoService movimientoService;

    @Operation(summary = "Registrar movimiento",
            description = """
                    ENTRADA: solo bodegaDestinoId. SALIDA: solo bodegaOrigenId. \
                    TRANSFERENCIA: bodegaOrigenId y bodegaDestinoId. \
                    La fecha y el usuario responsable se toman automaticamente (del token).""")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Movimiento registrado y stock actualizado"),
            @ApiResponse(responseCode = "400", description = "Datos invalidos, stock insuficiente o bodega sin espacio"),
            @ApiResponse(responseCode = "404", description = "Bodega o producto no existe")
    })
    @PostMapping
    public ResponseEntity<MovimientoResponseDto> registrar(@Valid @RequestBody MovimientoRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(movimientoService.registrar(dto));
    }

    //http://localhost:8080/movimientos?tipo=ENTRADA (tipo opcional)
    @Operation(summary = "Listar movimientos", description = "Del mas reciente al mas antiguo. Filtro opcional por tipo")
    @GetMapping
    public ResponseEntity<List<MovimientoResponseDto>> listar(
            @Parameter(description = "ENTRADA, SALIDA o TRANSFERENCIA")
            @RequestParam(required = false) TipoMovimiento tipo) {
        return ResponseEntity.ok(movimientoService.listar(tipo));
    }

    //http://localhost:8080/movimientos/rango?inicio=2026-12-01&fin=2026-12-31
    @Operation(summary = "Movimientos por rango de fechas (BETWEEN)", description = "Fechas en formato yyyy-MM-dd, ambas incluidas")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Movimientos del rango"),
            @ApiResponse(responseCode = "400", description = "Fechas invalidas o inicio posterior a fin")
    })
    @GetMapping("/rango")
    public ResponseEntity<List<MovimientoResponseDto>> porRango(
            @Parameter(example = "2026-12-01") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate inicio,
            @Parameter(example = "2026-12-31") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(movimientoService.porRangoFechas(inicio, fin));
    }

    @Operation(summary = "Buscar movimiento por id")
    @GetMapping("/{id}")
    public ResponseEntity<MovimientoResponseDto> buscarId(@PathVariable Long id) {
        return ResponseEntity.ok(movimientoService.buscarId(id));
    }
}
