package com.logitrack.repository;

import com.logitrack.dto.response.ProductoMovidoDto;
import com.logitrack.model.DetalleMovimiento;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetalleMovimientoRepository extends JpaRepository<DetalleMovimiento, Long> {

    //Para no borrar un producto que ya aparece en algun movimiento
    boolean existsByProductoId(Long productoId);

    /*
     * REPORTE: productos mas movidos (suma de unidades en todos los movimientos).
     * Pageable limita la cantidad de resultados (ej. el top 5).
     */
    @Query("""
            SELECT new com.logitrack.dto.response.ProductoMovidoDto(
                d.producto.id, d.producto.nombre, SUM(d.cantidad), COUNT(d))
            FROM DetalleMovimiento d
            GROUP BY d.producto.id, d.producto.nombre
            ORDER BY SUM(d.cantidad) DESC
            """)
    List<ProductoMovidoDto> productosMasMovidos(Pageable pageable);
}
