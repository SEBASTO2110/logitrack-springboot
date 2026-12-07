package com.logitrack.service;

import com.logitrack.audit.EntidadAuditable;
import com.logitrack.dto.response.AuditoriaResponseDto;
import com.logitrack.model.enums.TipoOperacion;

import java.util.List;
import java.util.Map;

public interface AuditoriaService {

    //Lo llama el AuditoriaListener (no los controladores)
    void registrar(TipoOperacion operacion, EntidadAuditable entidad,
                   Map<String, Object> valoresAnteriores, Map<String, Object> valoresNuevos);

    //Filtros opcionales: por usuario, por tipo de operacion o por entidad
    List<AuditoriaResponseDto> listar(String usuario, TipoOperacion operacion, String entidad);
}
