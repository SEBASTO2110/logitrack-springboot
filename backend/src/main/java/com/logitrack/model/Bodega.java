package com.logitrack.model;

import com.logitrack.audit.AuditoriaListener;
import com.logitrack.audit.EntidadAuditable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "bodega")
//Cada INSERT, UPDATE o DELETE de una bodega queda registrado en la tabla auditoria.
@EntityListeners(AuditoriaListener.class)
@Setter @Getter
@NoArgsConstructor @AllArgsConstructor
public class Bodega extends EntidadAuditable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String nombre;
    @Column(nullable = false, length = 120)
    private String ubicacion;
    //Capacidad maxima de unidades que puede guardar la bodega
    @Column(nullable = false)
    private Integer capacidad;
    @Column(nullable = false, length = 80)
    private String encargado;

    //Valores que se guardan en la auditoria (anteriores / nuevos)
    @Override
    public Map<String, Object> datosAuditoria() {
        Map<String, Object> datos = new LinkedHashMap<>();
        datos.put("id", id);
        datos.put("nombre", nombre);
        datos.put("ubicacion", ubicacion);
        datos.put("capacidad", capacidad);
        datos.put("encargado", encargado);
        return datos;
    }
}
