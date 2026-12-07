package com.logitrack.service;

import com.logitrack.dto.response.ReporteResumenDto;

public interface ReporteService {

    //Resumen general: stock total por bodega y productos mas movidos
    ReporteResumenDto resumen(int top);
}
