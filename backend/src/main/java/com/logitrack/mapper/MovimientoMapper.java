package com.logitrack.mapper;

import com.logitrack.dto.response.DetalleMovimientoResponseDto;
import com.logitrack.dto.response.MovimientoResponseDto;
import com.logitrack.model.Bodega;
import com.logitrack.model.DetalleMovimiento;
import com.logitrack.model.Movimiento;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MovimientoMapper {

    // ENTIDAD A DTO (la entidad se arma en el servicio porque necesita buscar bodegas y productos)
    public MovimientoResponseDto entityToDto(Movimiento m) {
        if (m == null) return null;
        List<DetalleMovimientoResponseDto> detalles = m.getDetalles().stream()
                .map(this::detalleToDto)
                .toList();
        int totalUnidades = m.getDetalles().stream().mapToInt(DetalleMovimiento::getCantidad).sum();
        Bodega origen = m.getBodegaOrigen();
        Bodega destino = m.getBodegaDestino();
        return new MovimientoResponseDto(
                m.getId(),
                m.getFecha(),
                m.getTipo(),
                m.getUsuario().getUsername(),
                origen != null ? origen.getId() : null,
                origen != null ? origen.getNombre() : null,
                destino != null ? destino.getId() : null,
                destino != null ? destino.getNombre() : null,
                totalUnidades,
                detalles
        );
    }

    public DetalleMovimientoResponseDto detalleToDto(DetalleMovimiento d) {
        if (d == null) return null;
        return new DetalleMovimientoResponseDto(d.getProducto().getId(), d.getProducto().getNombre(), d.getCantidad());
    }
}
