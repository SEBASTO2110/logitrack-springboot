package com.logitrack.model;

import com.logitrack.model.enums.TipoOperacion;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/*
 * Registro de auditoria: quien cambio que, cuando y como estaba antes / despues.
 * Esta tabla NO se llena desde los servicios: la llena sola el AuditoriaListener.
 */
@Entity
@Table(name = "auditoria")
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Auditoria {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private TipoOperacion operacion;

    @Column(nullable = false)
    private LocalDateTime fecha;

    //username de quien hizo el cambio
    @Column(nullable = false, length = 50)
    private String usuario;

    //Nombre de la entidad afectada: Bodega, Producto, Movimiento
    @Column(nullable = false, length = 50)
    private String entidad;

    @Column(name = "entidad_id")
    private Long entidadId;

    //Valores en formato JSON. null en un INSERT (no habia nada antes)
    @Column(name = "valores_anteriores", columnDefinition = "TEXT")
    private String valoresAnteriores;

    //null en un DELETE (ya no queda nada)
    @Column(name = "valores_nuevos", columnDefinition = "TEXT")
    private String valoresNuevos;
}
