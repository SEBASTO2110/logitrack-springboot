package com.logitrack.service.impl;

import com.logitrack.dto.response.ReporteResumenDto;
import com.logitrack.repository.*;
import com.logitrack.service.ReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@RequiredArgsConstructor
@Service
public class ReporteServiceImpl implements ReporteService {
    private static final int LIMITE_STOCK_BAJO = 10;

    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final MovimientoRepository movimientoRepository;
    private final BodegaProductoRepository bodegaProductoRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;

    @Override
    @Transactional(readOnly = true)
    public ReporteResumenDto resumen(int top) {
        return new ReporteResumenDto(
                LocalDateTime.now(),
                bodegaRepository.count(),
                productoRepository.count(),
                movimientoRepository.count(),
                productoRepository.countByStockLessThan(LIMITE_STOCK_BAJO),
                bodegaProductoRepository.stockPorBodega(),
                //PageRequest.of(0, top) = "dame los primeros 'top' resultados"
                detalleMovimientoRepository.productosMasMovidos(PageRequest.of(0, top))
        );
    }
}
