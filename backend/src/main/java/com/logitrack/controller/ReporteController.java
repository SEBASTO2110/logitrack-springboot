package com.logitrack.controller;

import com.logitrack.dto.response.ReporteResumenDto;
import com.logitrack.service.ReporteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "6. Reportes", description = "Reporte general en JSON")
@RestController
//http://localhost:8080/reportes
@RequestMapping("/reportes")
@RequiredArgsConstructor
@Validated
public class ReporteController {
    private final ReporteService reporteService;

    //http://localhost:8080/reportes/resumen?top=5
    @Operation(summary = "Resumen general",
            description = "Totales, stock total por bodega y los productos mas movidos (top 5 por defecto)")
    @GetMapping("/resumen")
    public ResponseEntity<ReporteResumenDto> resumen(
            @RequestParam(defaultValue = "5") @Min(1) @Max(50) int top) {
        return ResponseEntity.ok(reporteService.resumen(top));
    }
}
