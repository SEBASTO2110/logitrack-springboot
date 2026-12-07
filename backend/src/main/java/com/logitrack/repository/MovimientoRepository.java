package com.logitrack.repository;

import com.logitrack.model.Movimiento;
import com.logitrack.model.enums.TipoMovimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {

    List<Movimiento> findAllByOrderByFechaDesc();

    //Movimientos por rango de fechas: ... WHERE fecha BETWEEN ? AND ?
    List<Movimiento> findByFechaBetweenOrderByFechaAsc(LocalDateTime inicio, LocalDateTime fin);

    List<Movimiento> findByTipoOrderByFechaDesc(TipoMovimiento tipo);

    //Para no borrar una bodega que ya tiene historial de movimientos
    boolean existsByBodegaOrigenIdOrBodegaDestinoId(Long origenId, Long destinoId);
}
