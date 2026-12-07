package com.logitrack.service.impl;

import com.logitrack.audit.EntidadAuditable;
import com.logitrack.dto.response.AuditoriaResponseDto;
import com.logitrack.mapper.AuditoriaMapper;
import com.logitrack.model.Auditoria;
import com.logitrack.model.enums.TipoOperacion;
import com.logitrack.repository.AuditoriaRepository;
import com.logitrack.security.UsuarioActual;
import com.logitrack.service.AuditoriaService;
import lombok.RequiredArgsConstructor;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class AuditoriaServiceImpl implements AuditoriaService {
    private final AuditoriaRepository auditoriaRepository;
    private final AuditoriaMapper auditoriaMapper;
    //Convierte los valores (Map) a texto JSON
    private final JsonMapper jsonMapper;

    /*
     * REQUIRES_NEW: la auditoria se guarda en su propia transaccion.
     * El listener se ejecuta MIENTRAS JPA esta guardando la otra entidad,
     * asi que la auditoria necesita una transaccion aparte para poder guardarse.
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(TipoOperacion operacion, EntidadAuditable entidad,
                          Map<String, Object> valoresAnteriores, Map<String, Object> valoresNuevos) {
        String usuario = UsuarioActual.username();

        Auditoria auditoria = new Auditoria();
        auditoria.setOperacion(operacion);
        auditoria.setFecha(LocalDateTime.now());
        auditoria.setUsuario(usuario != null ? usuario : "sistema");
        auditoria.setEntidad(Hibernate.getClass(entidad).getSimpleName());
        auditoria.setEntidadId(entidad.getId());
        auditoria.setValoresAnteriores(aJson(valoresAnteriores));
        auditoria.setValoresNuevos(aJson(valoresNuevos));
        auditoriaRepository.save(auditoria);
    }

    private String aJson(Map<String, Object> valores) {
        return valores == null ? null : jsonMapper.writeValueAsString(valores);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditoriaResponseDto> listar(String usuario, TipoOperacion operacion, String entidad) {
        boolean hayUsuario = usuario != null && !usuario.isBlank();
        List<Auditoria> resultado;
        if (hayUsuario && operacion != null)
            resultado = auditoriaRepository.findByUsuarioAndOperacionOrderByFechaDesc(usuario, operacion);
        else if (hayUsuario)
            resultado = auditoriaRepository.findByUsuarioOrderByFechaDesc(usuario);
        else if (operacion != null)
            resultado = auditoriaRepository.findByOperacionOrderByFechaDesc(operacion);
        else if (entidad != null && !entidad.isBlank())
            resultado = auditoriaRepository.findByEntidadIgnoreCaseOrderByFechaDesc(entidad);
        else
            resultado = auditoriaRepository.findAllByOrderByFechaDesc();
        return resultado.stream().map(auditoriaMapper::entityToDto).toList();
    }
}
