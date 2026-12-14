package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.LoginRequest;
import com.cibertec.proyectofinal1.dto.response.LoginResponse;
import com.cibertec.proyectofinal1.entity.UsuarioEntity;
import com.cibertec.proyectofinal1.repository.IUsuarioRepository;
import com.cibertec.proyectofinal1.security.IJwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService implements IAuthService {

    private final IUsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final IJwtService jwtService;

    public AuthService(IUsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       IJwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        UsuarioEntity usuario = usuarioRepository.findByUsername(request.getUsername())
                .filter(u -> Boolean.TRUE.equals(u.getActivo()))
                .filter(u -> passwordEncoder.matches(request.getPassword(), u.getPasswordHash()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Credenciales inválidas"));

        LoginResponse response = new LoginResponse();
        response.setId(usuario.getId());
        response.setToken(jwtService.generarToken(
                usuario.getId(),
                usuario.getUsername(),
                usuario.getRol().name(),
                usuario.getNombreCompleto()));
        response.setUsername(usuario.getUsername());
        response.setRol(usuario.getRol());
        response.setNombre(usuario.getNombreCompleto());
        return response;
    }
}
