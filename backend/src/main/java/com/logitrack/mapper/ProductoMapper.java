package com.logitrack.mapper;

import com.logitrack.dto.request.ProductoRequestDto;
import com.logitrack.dto.response.ProductoResponseDto;
import com.logitrack.model.Producto;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    // DTO A ENTIDAD (un producto nuevo empieza con stock 0)
    public Producto dtoToEntity(ProductoRequestDto dto) {
        if (dto == null) return null;
        Producto p = new Producto();
        updateEntityFromDto(dto, p);
        p.setStock(0);
        return p;
    }

    // ENTIDAD A DTO
    public ProductoResponseDto entityToDto(Producto p) {
        if (p == null) return null;
        return new ProductoResponseDto(p.getId(), p.getNombre(), p.getCategoria(), p.getStock(), p.getPrecio());
    }

    //No toca el stock: el stock solo cambia con movimientos
    public void updateEntityFromDto(ProductoRequestDto dto, Producto p) {
        if (dto == null || p == null) return;
        p.setNombre(dto.nombre());
        p.setCategoria(dto.categoria());
        p.setPrecio(dto.precio());
    }
}
