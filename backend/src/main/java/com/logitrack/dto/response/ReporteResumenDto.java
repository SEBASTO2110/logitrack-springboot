package com.logitrack.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ReporteResumenDto(
        LocalDateTime generadoEn,
        long totalBodegas,
        long totalProductos,
        long totalMovimientos,
        long productosConStockBajo,
        List<StockBodegaDto> stockPorBodega,
        List<ProductoMovidoDto> productosMasMovidos
) {
}
