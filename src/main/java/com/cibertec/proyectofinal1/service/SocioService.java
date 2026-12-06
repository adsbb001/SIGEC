package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.SocioRequest;
import com.cibertec.proyectofinal1.dto.response.SocioResponse;
import com.cibertec.proyectofinal1.entity.SocioEntity;
import com.cibertec.proyectofinal1.repository.ISocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SocioService implements ISocioService {

    private final ISocioRepository iSocioRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SocioResponse> listarTodos() {
        return iSocioRepository.findAll()
                .stream()
                .map(s -> objectMapper.convertValue(s, SocioResponse.class))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SocioResponse buscarPorId(Integer id) {
        SocioEntity socio = iSocioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Socio no encontrado: " + id));
        return objectMapper.convertValue(socio, SocioResponse.class);
    }

    @Override
    @Transactional
    public SocioResponse crear(SocioRequest request) {
        if (iSocioRepository.existsByDocumento(request.getDocumento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un socio con el documento: " + request.getDocumento());
        }

        SocioEntity socio = SocioEntity.builder()
                .documento(request.getDocumento())
                .nombres(request.getNombres())
                .telefono(request.getTelefono())
                .activo(true)
                .createdAt(LocalDateTime.now())
                .build();

        SocioEntity guardado = iSocioRepository.save(socio);
        return objectMapper.convertValue(guardado, SocioResponse.class);
    }

    @Override
    @Transactional
    public SocioResponse actualizar(Integer id, SocioRequest request) {
        SocioEntity existente = iSocioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el socio con id: " + id));

        if (iSocioRepository.existsByDocumentoAndIdNot(request.getDocumento(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otro socio con el documento: " + request.getDocumento());
        }

        SocioEntity socioActualizado = existente.toBuilder()
                .documento(request.getDocumento())
                .nombres(request.getNombres())
                .telefono(request.getTelefono())
                .updatedAt(LocalDateTime.now())
                .build();

        SocioEntity guardado = iSocioRepository.save(socioActualizado);
        return objectMapper.convertValue(guardado, SocioResponse.class);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        SocioEntity existente = iSocioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontro el socio con id: " + id));

        SocioEntity desactivado = existente.toBuilder()
                .activo(false)
                .updatedAt(LocalDateTime.now())
                .build();

        iSocioRepository.save(desactivado);
    }
}