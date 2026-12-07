package com.logitrack.audit;

import com.logitrack.model.enums.TipoOperacion;
import com.logitrack.service.AuditoriaService;
import jakarta.persistence.*;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/*
 * AUDITORIA AUTOMATICA (EntityListener de JPA)
 *
 * Es un "vigilante" que JPA llama solo cada vez que pasa algo con una entidad
 * marcada con @EntityListeners(AuditoriaListener.class):
 *
 *  @PostLoad    -> se leyo de la BD     : guardamos una copia de los valores (estado anterior)
 *  @PostPersist -> se inserto (INSERT)  : se audita con los valores nuevos
 *  @PostUpdate  -> se actualizo (UPDATE): se audita con valores anteriores y nuevos
 *  @PostRemove  -> se elimino (DELETE)  : se audita con los valores anteriores
 *
 * Los servicios no tienen que hacer nada: la auditoria pasa sola.
 *
 * @Lazy: el servicio se busca cuando se usa por primera vez. Sin esto Spring tendria un ciclo
 * (JPA necesita el listener -> el listener necesita el servicio -> el servicio necesita JPA).
 */
@Component
public class AuditoriaListener {

    private final AuditoriaService auditoriaService;

    public AuditoriaListener(@Lazy AuditoriaService auditoriaService) {
        this.auditoriaService = auditoriaService;
    }

    @PostLoad
    public void alCargar(EntidadAuditable entidad) {
        entidad.setEstadoAnterior(entidad.datosAuditoria());
    }

    @PostPersist
    public void alInsertar(EntidadAuditable entidad) {
        auditoriaService.registrar(TipoOperacion.INSERT, entidad, null, entidad.datosAuditoria());
        entidad.setEstadoAnterior(entidad.datosAuditoria());
    }

    @PostUpdate
    public void alActualizar(EntidadAuditable entidad) {
        auditoriaService.registrar(TipoOperacion.UPDATE, entidad,
                entidad.getEstadoAnterior(), entidad.datosAuditoria());
        //Lo nuevo pasa a ser lo "anterior" por si se vuelve a modificar
        entidad.setEstadoAnterior(entidad.datosAuditoria());
    }

    @PostRemove
    public void alEliminar(EntidadAuditable entidad) {
        auditoriaService.registrar(TipoOperacion.DELETE, entidad, entidad.datosAuditoria(), null);
    }
}
