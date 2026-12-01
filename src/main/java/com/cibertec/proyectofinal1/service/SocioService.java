package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.SocioRequest;
import com.cibertec.proyectofinal1.dto.response.SocioResponse;
import com.cibertec.proyectofinal1.entity.SocioEntity;
import com.cibertec.proyectofinal1.exception.RecursoNoEncontradoException;
import com.cibertec.proyectofinal1.repository.ISocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SocioService implements ISocioService{

    private final ISocioRepository iSocioRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SocioResponse> listarTodos() {
        return iSocioRepository.findAll()
                .stream()
                .map(s-> objectMapper.convertValue(s,SocioResponse.class))
                .toList();
    }
    @Override
    @Transactional(readOnly = true)
    public SocioResponse buscarPorId(Integer id) {
        Optional<SocioEntity> response=iSocioRepository.findById(id);
        if(response.isPresent()){
            return objectMapper.convertValue(response.get(),SocioResponse.class);
        }
        throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Socio no encontrado: "+id);
    }
    @Override
    @Transactional
    public SocioResponse crear(SocioRequest request) {
        SocioEntity socio= SocioEntity.builder()
                .documento(request.getDocumento())
                .nombres(request.getNombres())
                .telefono(request.getTelefono())
                .activo(true)
                .createdAt(LocalDateTime.now())
                .build();

        SocioEntity guardado= iSocioRepository.save(socio);
        return objectMapper.convertValue(guardado,SocioResponse.class);
    }

    @Override
    @Transactional
    public SocioResponse actualizar(Integer id, SocioRequest request) {
        SocioEntity existente = iSocioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "No se encontró el socio con id: " + id));

        SocioEntity socioActualizado = existente.toBuilder()
                .documento(request.getDocumento())
                .nombres(request.getNombres())
                .telefono(request.getTelefono())
                .updatedAt(LocalDateTime.now())
                .build();

        SocioEntity guardado = iSocioRepository.save(socioActualizado);

        return SocioResponse.builder()
                .id(guardado.getId())
                .documento(guardado.getDocumento())
                .nombres(guardado.getNombres())
                .telefono(guardado.getTelefono())
                .activo(guardado.getActivo())
                .createdAt(guardado.getCreatedAt())
                .updatedAt(guardado.getUpdatedAt())
                .build();
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        SocioEntity existente=iSocioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException((HttpStatus.NOT_FOUND),"No se encontro el socio con id: "+id));

        SocioEntity desactivado=existente.toBuilder()
                .activo(false)
                .updatedAt(LocalDateTime.now())
                .build();
        iSocioRepository.save(desactivado);
    }
}