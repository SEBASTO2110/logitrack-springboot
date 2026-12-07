package com.logitrack.audit;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;

import java.util.Map;

/*
 * Clase padre de las entidades que se auditan (Bodega, Producto, Movimiento).
 *
 * - datosAuditoria(): cada entidad dice que campos se guardan en la auditoria.
 * - estadoAnterior: copia de los valores tal como venian de la base de datos.
 *   Sirve para guardar los "valores anteriores" cuando se actualiza o se elimina.
 *   @Transient = NO es una columna, solo vive en memoria.
 */
@MappedSuperclass
public abstract class EntidadAuditable {

    @Transient
    private Map<String, Object> estadoAnterior;

    public abstract Long getId();

    public abstract Map<String, Object> datosAuditoria();

    public Map<String, Object> getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(Map<String, Object> estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }
}
