package com.logitrack.repository;

import com.logitrack.dto.response.StockBodegaDto;
import com.logitrack.model.BodegaProducto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BodegaProductoRepository extends JpaRepository<BodegaProducto, Long> {

    Optional<BodegaProducto> findByBodegaIdAndProductoId(Long bodegaId, Long productoId);

    List<BodegaProducto> findByBodegaIdOrderByProductoNombreAsc(Long bodegaId);

    //Unidades que hay hoy en una bodega (para no pasarse de su capacidad)
    @Query("SELECT COALESCE(SUM(bp.cantidad), 0) FROM BodegaProducto bp WHERE bp.bodega.id = :bodegaId")
    Long sumarUnidadesPorBodega(@Param("bodegaId") Long bodegaId);

    /*
     * REPORTE: stock total por bodega.
     * LEFT JOIN para que tambien salgan las bodegas vacias (con 0).
     * "select new" arma el DTO directamente con el resultado de la consulta.
     */
    @Query("""
            SELECT new com.logitrack.dto.response.StockBodegaDto(
                b.id, b.nombre, b.capacidad, COALESCE(SUM(bp.cantidad), 0))
            FROM Bodega b LEFT JOIN BodegaProducto bp ON bp.bodega = b
            GROUP BY b.id, b.nombre, b.capacidad
            ORDER BY b.id
            """)
    List<StockBodegaDto> stockPorBodega();
}
