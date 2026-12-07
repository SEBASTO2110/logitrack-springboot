package com.logitrack.service;

import com.logitrack.auth.LoginRequest;
import com.logitrack.auth.LoginResponse;
import com.logitrack.auth.RegisterRequest;
import com.logitrack.dto.response.UsuarioResponseDto;

public interface UsuarioService {

    UsuarioResponseDto registrar(RegisterRequest request);

    LoginResponse login(LoginRequest request);
}
