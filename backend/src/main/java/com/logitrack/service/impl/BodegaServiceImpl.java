package com.logitrack.service.impl;

import com.logitrack.dto.request.BodegaRequestDto;
import com.logitrack.dto.response.BodegaResponseDto;
import com.logitrack.dto.response.InventarioBodegaResponseDto;
import com.logitrack.exception.ReglaNegocioException;
import com.logitrack.mapper.BodegaMapper;
import com.logitrack.model.Bodega;
import com.logitrack.repository.BodegaProductoRepository;
import com.logitrack.repository.BodegaRepository;
import com.logitrack.repository.MovimientoRepository;
import com.logitrack.service.BodegaService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class BodegaServiceImpl implements BodegaService {
    private final BodegaRepository bodegaRepository;
    private final BodegaProductoRepository bodegaProductoRepository;
    private final MovimientoRepository movimientoRepository;
    private final BodegaMapper bodegaMapper;

    private Bodega buscarEntidad(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Bodega con id " + id + " no encontrada"));
    }

    @Override
    @Transactional
    public BodegaResponseDto guardar(BodegaRequestDto dto) {
        return bodegaMapper.entityToDto(bodegaRepository.save(bodegaMapper.dtoToEntity(dto)));
    }

    @Override
    @Transactional
    public BodegaResponseDto actualizar(BodegaRequestDto dto, Long id) {
        Bodega bodega = buscarEntidad(id);
        //No se puede bajar la capacidad por debajo de lo que ya esta guardado
        long unidadesActuales = bodegaProductoRepository.sumarUnidadesPorBodega(id);
        if (dto.capacidad() < unidadesActuales)
            throw new ReglaNegocioException("La bodega ya tiene " + unidadesActuales
                    + " unidades; la capacidad no puede ser menor");
        bodegaMapper.updateEntityFromDto(dto, bodega);
        return bodegaMapper.entityToDto(bodegaRepository.save(bodega));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BodegaResponseDto> listar() {
        return bodegaRepository.findAll().stream().map(bodegaMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BodegaResponseDto buscarId(Long id) {
        return bodegaMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Bodega bodega = buscarEntidad(id);
        //Igual que en clase con producto/detalle: no se borra algo que ya tiene historial
        if (movimientoRepository.existsByBodegaOrigenIdOrBodegaDestinoId(id, id))
            throw new ReglaNegocioException("No se puede eliminar la bodega: tiene movimientos registrados");
        bodegaRepository.delete(bodega);
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventarioBodegaResponseDto> inventario(Long id) {
        buscarEntidad(id);
        return bodegaProductoRepository.findByBodegaIdOrderByProductoNombreAsc(id).stream()
                .map(bp -> new InventarioBodegaResponseDto(bp.getProducto().getId(), bp.getProducto().getNombre(),
                        bp.getProducto().getCategoria(), bp.getCantidad()))
                .toList();
    }
}
