package com.logitrack.repository;

import com.logitrack.model.Auditoria;
import com.logitrack.model.enums.TipoOperacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {

    List<Auditoria> findAllByOrderByFechaDesc();

    List<Auditoria> findByUsuarioOrderByFechaDesc(String usuario);

    List<Auditoria> findByOperacionOrderByFechaDesc(TipoOperacion operacion);

    List<Auditoria> findByUsuarioAndOperacionOrderByFechaDesc(String usuario, TipoOperacion operacion);

    List<Auditoria> findByEntidadIgnoreCaseOrderByFechaDesc(String entidad);
}
