package com.logitrack.service;

import com.logitrack.dto.request.MovimientoRequestDto;
import com.logitrack.dto.response.MovimientoResponseDto;
import com.logitrack.model.enums.TipoMovimiento;

import java.time.LocalDate;
import java.util.List;

public interface MovimientoService {

    MovimientoResponseDto registrar(MovimientoRequestDto dto);

    List<MovimientoResponseDto> listar(TipoMovimiento tipo);

    MovimientoResponseDto buscarId(Long id);

    //Movimientos entre dos fechas (BETWEEN)
    List<MovimientoResponseDto> porRangoFechas(LocalDate inicio, LocalDate fin);
}
