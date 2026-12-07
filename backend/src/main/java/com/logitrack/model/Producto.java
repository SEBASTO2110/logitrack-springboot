package com.logitrack.model;

import com.logitrack.audit.AuditoriaListener;
import com.logitrack.audit.EntidadAuditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "producto")
@EntityListeners(AuditoriaListener.class)
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Producto extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;
    @Column(nullable = false, length = 50)
    private String categoria;
    /*
     * Stock TOTAL del producto (la suma de lo que hay en todas las bodegas).
     * No se edita a mano: cambia solo con los movimientos (ENTRADA / SALIDA),
     * asi cada cambio de inventario queda con fecha, usuario y bodega.
     */
    @Column(nullable = false)
    private Integer stock;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal precio;

    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", id);
        datos.put("nombre", nombre);
        datos.put("categoria", categoria);
        datos.put("stock", stock);
        datos.put("precio", precio);
        return datos;
    }
}
