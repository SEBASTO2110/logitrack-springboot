package com.logitrack.repository;

import com.logitrack.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {

    //Productos con stock bajo: SELECT * FROM producto WHERE stock < ? ORDER BY stock
    List<Producto> findByStockLessThanOrderByStockAsc(Integer limite);

    long countByStockLessThan(Integer limite);

    //Busqueda por categoria (sin importar mayusculas)
    List<Producto> findByCategoriaIgnoreCase(String categoria);
}
