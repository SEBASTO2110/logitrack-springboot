package com.logitrack.dto.response;

import com.logitrack.model.enums.Rol;

public record UsuarioResponseDto(Long id, String username, Rol rol) {
}
