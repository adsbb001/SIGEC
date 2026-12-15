package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.UsuarioRequest;
import com.cibertec.proyectofinal1.dto.response.UsuarioResponse;
import com.cibertec.proyectofinal1.entity.UsuarioEntity;
import com.cibertec.proyectofinal1.repository.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.context.SecurityContextHolder;
import com.cibertec.proyectofinal1.enums.Rol;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService implements IUsuarioService {

    private final IUsuarioRepository iUsuarioRepository;
    private final PasswordEncoder passwordEncoder;


    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> listar() {
        return iUsuarioRepository.findAll().stream().map(this::aResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse buscarPorId(Integer id) {
        return aResponse(buscarEntidad(id));
    }

    @Override
    @Transactional
    public UsuarioResponse crear(UsuarioRequest request) {
        if (request.getPassword() == null || request.getPassword().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña es obligatoria al crear un usuario");
        }
        validarPassword(request.getPassword());
        if (iUsuarioRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe un usuario con ese username");
        }

        UsuarioEntity usuario = UsuarioEntity.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .nombreCompleto(request.getNombreCompleto())
                .rol(request.getRol())
                .activo(true)
                .createdAt(LocalDateTime.now())
                .build();

        return aResponse(iUsuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse actualizar(Integer id, UsuarioRequest request) {
        UsuarioEntity usuario = buscarEntidad(id);

        if (iUsuarioRepository.existsByUsernameAndIdNot(request.getUsername(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro usuario con ese username");
        }

        usuario.setUsername(request.getUsername());
        usuario.setNombreCompleto(request.getNombreCompleto());
        usuario.setRol(request.getRol());

        // Contraseña opcional: si viene vacía, se conserva la actual
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            validarPassword(request.getPassword());
            usuario.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        return aResponse(iUsuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public void desactivar(Integer id) {
        UsuarioEntity usuario = buscarEntidad(id);

        // 1) No puedes desactivarte a ti mismo
        String usernameActual = SecurityContextHolder.getContext().getAuthentication().getName();
        if (usuario.getUsername().equals(usernameActual)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No puedes desactivar tu propio usuario");
        }

        // 2) Debe quedar al menos un administrador activo
        if (usuario.getRol() == Rol.ADMIN
                && iUsuarioRepository.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe existir al menos un administrador activo");
        }

        usuario.setActivo(false);
        iUsuarioRepository.save(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponse activar(Integer id) {
        UsuarioEntity usuario = buscarEntidad(id);
        usuario.setActivo(true);
        return aResponse(iUsuarioRepository.save(usuario));
    }

    private void validarPassword(String password) {
        if (password.length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 6 caracteres");
        }
    }

    private UsuarioEntity buscarEntidad(Integer id) {
        return iUsuarioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado: " + id));
    }

    private UsuarioResponse aResponse(UsuarioEntity usuario) {
        return UsuarioResponse.builder()
                .id(usuario.getId())
                .username(usuario.getUsername())
                .nombreCompleto(usuario.getNombreCompleto())
                .rol(usuario.getRol())
                .activo(usuario.getActivo())
                .createdAt(usuario.getCreatedAt())
                .build();
    }
}