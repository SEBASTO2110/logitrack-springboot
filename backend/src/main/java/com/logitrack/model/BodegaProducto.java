package com.logitrack.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/*
 * Inventario de cada bodega: cuantas unidades de un producto hay en una bodega.
 * Ejemplo: Bodega Norte - Laptop - 15 unidades.
 * Es la tabla que se mueve con las ENTRADAS, SALIDAS y TRANSFERENCIAS.
 */
@Entity
@Table(name = "bodega_producto",
        uniqueConstraints = @UniqueConstraint(columnNames = {"bodega_id", "producto_id"}))
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class BodegaProducto {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "bodega_id", nullable = false)
    private Bodega bodega;

    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;
}
