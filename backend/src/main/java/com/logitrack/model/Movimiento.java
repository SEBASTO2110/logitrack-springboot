package com.logitrack.model;

import com.logitrack.audit.AuditoriaListener;
import com.logitrack.audit.EntidadAuditable;
import com.logitrack.model.enums.TipoMovimiento;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/*
 * Movimiento de inventario (la "cabecera", como Venta en clase).
 * Sus productos y cantidades van en DetalleMovimiento (como DetalleVenta).
 */
@Entity
@Table(name = "movimiento")
@EntityListeners(AuditoriaListener.class)
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Movimiento extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    //Empleado que estaba logueado cuando se registro el movimiento
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    //null en las ENTRADAS
    @ManyToOne
    @JoinColumn(name = "bodega_origen_id")
    private Bodega bodegaOrigen;

    //null en las SALIDAS
    @ManyToOne
    @JoinColumn(name = "bodega_destino_id")
    private Bodega bodegaDestino;

    //cascade ALL: al guardar el movimiento se guardan tambien sus detalles
    @OneToMany(mappedBy = "movimiento", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetalleMovimiento> detalles = new ArrayList<>();

    //Agrega un detalle y le dice a que movimiento pertenece
    public void agregarDetalle(DetalleMovimiento detalle) {
        detalle.setMovimiento(this);
        detalles.add(detalle);
    }

    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", id);
        datos.put("fecha", fecha != null ? fecha.toString() : null);
        datos.put("tipo", tipo);
        datos.put("usuario", usuario != null ? usuario.getUsername() : null);
        datos.put("bodegaOrigenId", bodegaOrigen != null ? bodegaOrigen.getId() : null);
        datos.put("bodegaDestinoId", bodegaDestino != null ? bodegaDestino.getId() : null);
        return datos;
    }
}
