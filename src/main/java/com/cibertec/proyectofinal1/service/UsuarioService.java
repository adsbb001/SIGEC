package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.UsuarioRequest;
import com.cibertec.proyectofinal1.dto.response.UsuarioResponse;
import com.cibertec.proyectofinal1.entity.UsuarioEntity;
import com.cibertec.proyectofinal1.enums.Rol;
import com.cibertec.proyectofinal1.repository.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
        UsuarioEntity actual = buscarEntidad(id);

        if (iUsuarioRepository.existsByUsernameAndIdNot(request.getUsername(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe otro usuario con ese username");
        }

        // Regla: el sistema no puede quedarse sin un ADMIN activo.
        // Se evalúa con el estado ACTUAL, antes de aplicar los cambios.
        boolean eraAdminActivo = actual.getRol() == Rol.ADMIN && actual.getActivo();
        boolean leQuitaElRolAdmin = request.getRol() != Rol.ADMIN;

        if (eraAdminActivo && leQuitaElRolAdmin
                && iUsuarioRepository.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Debe existir al menos un administrador activo");
        }

        // Contraseña opcional: vacía = conservar la actual
        String passwordHash = actual.getPasswordHash();
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            validarPassword(request.getPassword());
            passwordHash = passwordEncoder.encode(request.getPassword());
        }

        UsuarioEntity actualizado = UsuarioEntity.builder()
                .id(actual.getId())                    // mismo id → UPDATE, no INSERT
                .username(request.getUsername())
                .passwordHash(passwordHash)
                .nombreCompleto(request.getNombreCompleto())
                .rol(request.getRol())
                .activo(actual.getActivo())
                .createdAt(actual.getCreatedAt())
                .build();

        return aResponse(iUsuarioRepository.save(actualizado));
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

        // 2) Red de seguridad: debe quedar al menos un ADMIN activo.
        //    Solo aplica si el objetivo es un ADMIN que hoy está activo.
        if (usuario.getRol() == Rol.ADMIN
                && usuario.getActivo()
                && iUsuarioRepository.countByRolAndActivoTrue(Rol.ADMIN) <= 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Debe existir al menos un administrador activo");
        }

        iUsuarioRepository.save(conActivo(usuario, false));
    }

    @Override
    @Transactional
    public UsuarioResponse activar(Integer id) {
        UsuarioEntity usuario = buscarEntidad(id);
        return aResponse(iUsuarioRepository.save(conActivo(usuario, true)));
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

    // Copia el usuario cambiando solo 'activo'. Con builder hay que arrastrar
    // los campos que se conservan; este helper evita repetir esa copia.
    private UsuarioEntity conActivo(UsuarioEntity u, boolean activo) {
        return UsuarioEntity.builder()
                .id(u.getId())
                .username(u.getUsername())
                .passwordHash(u.getPasswordHash())
                .nombreCompleto(u.getNombreCompleto())
                .rol(u.getRol())
                .activo(activo)
                .createdAt(u.getCreatedAt())
                .build();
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