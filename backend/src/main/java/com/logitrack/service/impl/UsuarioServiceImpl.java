package com.logitrack.service.impl;

import com.logitrack.auth.LoginRequest;
import com.logitrack.auth.LoginResponse;
import com.logitrack.auth.RegisterRequest;
import com.logitrack.dto.response.UsuarioResponseDto;
import com.logitrack.exception.ReglaNegocioException;
import com.logitrack.model.Usuario;
import com.logitrack.model.enums.Rol;
import com.logitrack.repository.UsuarioRepository;
import com.logitrack.security.JwtService;
import com.logitrack.security.UsuarioActual;
import com.logitrack.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@RequiredArgsConstructor
@Service
public class UsuarioServiceImpl implements UsuarioService {
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public UsuarioResponseDto registrar(RegisterRequest request) {
        if (usuarioRepository.existsByUsername(request.username()))
            throw new ReglaNegocioException("El username '" + request.username() + "' ya esta registrado");

        //Si no se envia rol queda EMPLEADO
        Rol rol = request.rol() != null ? request.rol() : Rol.EMPLEADO;

        //Cualquiera se puede registrar como EMPLEADO, pero solo un ADMIN logueado puede crear otro ADMIN
        if (rol == Rol.ADMIN && !UsuarioActual.esAdmin())
            throw new AccessDeniedException("Solo un ADMIN puede registrar usuarios con rol ADMIN");

        Usuario usuario = new Usuario();
        usuario.setUsername(request.username());
        //Ciframos la contraseña antes de guardarla: "1234" -> "$2a$10$Xk3..."
        usuario.setPassword(passwordEncoder.encode(request.password()));
        usuario.setRol(rol);

        Usuario guardado = usuarioRepository.save(usuario);
        return new UsuarioResponseDto(guardado.getId(), guardado.getUsername(), guardado.getRol());
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        /*
         * 1. Buscamos el usuario.
         * 2. Comparamos la contraseña escrita con la cifrada (matches).
         * 3. Si todo esta bien generamos el token con el username y el rol.
         * El mensaje es el mismo en ambos casos para no darle pistas a un atacante.
         */
        Usuario usuario = usuarioRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Credenciales invalidas"));

        if (!passwordEncoder.matches(request.password(), usuario.getPassword()))
            throw new BadCredentialsException("Credenciales invalidas");

        String token = jwtService.generateToken(usuario.getUsername(), usuario.getRol().name());
        return new LoginResponse(token, "Bearer", usuario.getUsername(), usuario.getRol().name(),
                jwtService.getExpirationMinutes());
    }
}
