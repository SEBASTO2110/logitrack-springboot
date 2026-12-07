package com.logitrack.service.impl;

import com.logitrack.dto.request.ProductoRequestDto;
import com.logitrack.dto.response.ProductoResponseDto;
import com.logitrack.exception.ReglaNegocioException;
import com.logitrack.mapper.ProductoMapper;
import com.logitrack.model.Producto;
import com.logitrack.repository.DetalleMovimientoRepository;
import com.logitrack.repository.ProductoRepository;
import com.logitrack.service.ProductoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@RequiredArgsConstructor
@Service
public class ProductoServiceImpl implements ProductoService {
    private final ProductoRepository productoRepository;
    private final DetalleMovimientoRepository detalleMovimientoRepository;
    private final ProductoMapper productoMapper;

    private Producto buscarEntidad(Long id) {
        return productoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Producto con id " + id + " no encontrado"));
    }

    @Override
    @Transactional
    public ProductoResponseDto guardar(ProductoRequestDto dto) {
        return productoMapper.entityToDto(productoRepository.save(productoMapper.dtoToEntity(dto)));
    }

    @Override
    @Transactional
    public ProductoResponseDto actualizar(ProductoRequestDto dto, Long id) {
        Producto producto = buscarEntidad(id);
        productoMapper.updateEntityFromDto(dto, producto);
        return productoMapper.entityToDto(productoRepository.save(producto));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDto> listar(String categoria) {
        List<Producto> productos = (categoria == null || categoria.isBlank())
                ? productoRepository.findAll()
                : productoRepository.findByCategoriaIgnoreCase(categoria);
        return productos.stream().map(productoMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponseDto buscarId(Long id) {
        return productoMapper.entityToDto(buscarEntidad(id));
    }

    @Override
    @Transactional
    public void eliminar(Long id) {
        Producto producto = buscarEntidad(id);
        if (detalleMovimientoRepository.existsByProductoId(id))
            throw new ReglaNegocioException("No se puede eliminar el producto: ya aparece en movimientos");
        productoRepository.delete(producto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponseDto> stockBajo(Integer limite) {
        if (limite == null || limite < 1)
            throw new ReglaNegocioException("El limite debe ser mayor o igual a 1");
        return productoRepository.findByStockLessThanOrderByStockAsc(limite).stream()
                .map(productoMapper::entityToDto).toList();
    }
}
