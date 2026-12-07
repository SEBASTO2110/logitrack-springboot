package com.logitrack.dto.response;

import java.math.BigDecimal;

public record ProductoResponseDto(Long id, String nombre, String categoria, Integer stock, BigDecimal precio) {
}
