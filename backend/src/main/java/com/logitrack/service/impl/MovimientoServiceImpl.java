package com.logitrack.service.impl;

import com.logitrack.dto.request.DetalleMovimientoRequestDto;
import com.logitrack.dto.request.MovimientoRequestDto;
import com.logitrack.dto.response.MovimientoResponseDto;
import com.logitrack.exception.ReglaNegocioException;
import com.logitrack.mapper.MovimientoMapper;
import com.logitrack.model.*;
import com.logitrack.model.enums.TipoMovimiento;
import com.logitrack.repository.*;
import com.logitrack.security.UsuarioActual;
import com.logitrack.service.MovimientoService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RequiredArgsConstructor
@Service
public class MovimientoServiceImpl implements MovimientoService {
    private final MovimientoRepository movimientoRepository;
    private final BodegaRepository bodegaRepository;
    private final ProductoRepository productoRepository;
    private final BodegaProductoRepository bodegaProductoRepository;
    private final UsuarioRepository usuarioRepository;
    private final MovimientoMapper movimientoMapper;

    /*
     * Registrar un movimiento.
     * @Transactional: si algo falla a mitad de camino (ej. no hay stock del tercer producto)
     * se deshace TODO, no queda medio movimiento guardado.
     */
    @Override
    @Transactional
    public MovimientoResponseDto registrar(MovimientoRequestDto dto) {
        //1. El responsable es el usuario del token
        Usuario usuario = usuarioRepository.findByUsername(UsuarioActual.username())
                .orElseThrow(() -> new EntityNotFoundException("El usuario del token no existe"));

        //2. Validar las bodegas segun el tipo de movimiento
        Bodega origen = null;
        Bodega destino = null;
        switch (dto.tipo()) {
            case ENTRADA -> {
                if (dto.bodegaDestinoId() == null || dto.bodegaOrigenId() != null)
                    throw new ReglaNegocioException("Una ENTRADA solo lleva bodegaDestinoId");
                destino = buscarBodega(dto.bodegaDestinoId());
            }
            case SALIDA -> {
                if (dto.bodegaOrigenId() == null || dto.bodegaDestinoId() != null)
                    throw new ReglaNegocioException("Una SALIDA solo lleva bodegaOrigenId");
                origen = buscarBodega(dto.bodegaOrigenId());
            }
            case TRANSFERENCIA -> {
                if (dto.bodegaOrigenId() == null || dto.bodegaDestinoId() == null)
                    throw new ReglaNegocioException("Una TRANSFERENCIA lleva bodegaOrigenId y bodegaDestinoId");
                if (dto.bodegaOrigenId().equals(dto.bodegaDestinoId()))
                    throw new ReglaNegocioException("La bodega origen y destino no pueden ser la misma");
                origen = buscarBodega(dto.bodegaOrigenId());
                destino = buscarBodega(dto.bodegaDestinoId());
            }
        }

        //3. No repetir productos en el mismo movimiento
        Set<Long> productosVistos = new HashSet<>();
        int totalUnidades = 0;
        for (DetalleMovimientoRequestDto d : dto.detalles()) {
            if (!productosVistos.add(d.productoId()))
                throw new ReglaNegocioException("El producto con id " + d.productoId() + " esta repetido");
            totalUnidades += d.cantidad();
        }

        //4. La bodega destino no se puede pasar de su capacidad
        if (destino != null) {
            long ocupadas = bodegaProductoRepository.sumarUnidadesPorBodega(destino.getId());
            if (ocupadas + totalUnidades > destino.getCapacidad())
                throw new ReglaNegocioException("La bodega '" + destino.getNombre() + "' no tiene espacio: capacidad "
                        + destino.getCapacidad() + ", ocupadas " + ocupadas + ", llegan " + totalUnidades);
        }

        //5. Armar el movimiento y mover el stock
        Movimiento movimiento = new Movimiento();
        movimiento.setFecha(LocalDateTime.now().withNano(0));
        movimiento.setTipo(dto.tipo());
        movimiento.setUsuario(usuario);
        movimiento.setBodegaOrigen(origen);
        movimiento.setBodegaDestino(destino);

        for (DetalleMovimientoRequestDto d : dto.detalles()) {
            Producto producto = productoRepository.findById(d.productoId())
                    .orElseThrow(() -> new EntityNotFoundException("Producto con id " + d.productoId() + " no encontrado"));

            if (origen != null) restarStock(origen, producto, d.cantidad());
            if (destino != null) sumarStock(destino, producto, d.cantidad());

            //El stock total del producto cambia en ENTRADA y SALIDA.
            //En una TRANSFERENCIA solo cambia de bodega, el total sigue igual.
            if (dto.tipo() == TipoMovimiento.ENTRADA) producto.setStock(producto.getStock() + d.cantidad());
            if (dto.tipo() == TipoMovimiento.SALIDA) producto.setStock(producto.getStock() - d.cantidad());

            DetalleMovimiento detalle = new DetalleMovimiento();
            detalle.setProducto(producto);
            detalle.setCantidad(d.cantidad());
            movimiento.agregarDetalle(detalle);
        }

        //cascade ALL: guarda el movimiento y sus detalles
        return movimientoMapper.entityToDto(movimientoRepository.save(movimiento));
    }

    private Bodega buscarBodega(Long id) {
        return bodegaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Bodega con id " + id + " no encontrada"));
    }

    //Quita unidades de una bodega. Si no hay suficientes, error.
    private void restarStock(Bodega bodega, Producto producto, int cantidad) {
        BodegaProducto bp = bodegaProductoRepository.findByBodegaIdAndProductoId(bodega.getId(), producto.getId())
                .orElse(null);
        int disponible = bp != null ? bp.getCantidad() : 0;
        if (disponible < cantidad)
            throw new ReglaNegocioException("Stock insuficiente de '" + producto.getNombre() + "' en la bodega '"
                    + bodega.getNombre() + "': disponible " + disponible + ", solicitado " + cantidad);
        bp.setCantidad(disponible - cantidad);
        bodegaProductoRepository.save(bp);
    }

    //Suma unidades a una bodega (si el producto no estaba en esa bodega, se crea la fila)
    private void sumarStock(Bodega bodega, Producto producto, int cantidad) {
        BodegaProducto bp = bodegaProductoRepository.findByBodegaIdAndProductoId(bodega.getId(), producto.getId())
                .orElseGet(() -> new BodegaProducto(null, bodega, producto, 0));
        bp.setCantidad(bp.getCantidad() + cantidad);
        bodegaProductoRepository.save(bp);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDto> listar(TipoMovimiento tipo) {
        List<Movimiento> movimientos = tipo == null
                ? movimientoRepository.findAllByOrderByFechaDesc()
                : movimientoRepository.findByTipoOrderByFechaDesc(tipo);
        return movimientos.stream().map(movimientoMapper::entityToDto).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public MovimientoResponseDto buscarId(Long id) {
        return movimientoMapper.entityToDto(movimientoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Movimiento con id " + id + " no encontrado")));
    }

    @Override
    @Transactional(readOnly = true)
    public List<MovimientoResponseDto> porRangoFechas(LocalDate inicio, LocalDate fin) {
        if (inicio.isAfter(fin))
            throw new ReglaNegocioException("La fecha de inicio no puede ser posterior a la fecha fin");
        //Desde las 00:00:00 del dia inicio hasta las 23:59:59 del dia fin
        return movimientoRepository.findByFechaBetweenOrderByFechaAsc(inicio.atStartOfDay(), fin.atTime(LocalTime.MAX))
                .stream().map(movimientoMapper::entityToDto).toList();
    }
}
