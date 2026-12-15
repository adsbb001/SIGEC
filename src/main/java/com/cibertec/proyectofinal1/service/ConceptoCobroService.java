package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.ConceptoCobroRequest;
import com.cibertec.proyectofinal1.dto.response.ConceptoCobroResponse;
import com.cibertec.proyectofinal1.entity.ConceptoCobroEntity;
import com.cibertec.proyectofinal1.repository.IConceptoCobroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ConceptoCobroService implements IConceptoCobroService {

    private final IConceptoCobroRepository iConceptoCobroRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public List<ConceptoCobroResponse> listarTodos() {
        return iConceptoCobroRepository.findAll()
                .stream()
                .map(this::aResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConceptoCobroResponse> listarActivos() {
        return iConceptoCobroRepository.findByActivoTrue()
                .stream()
                .map(this::aResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ConceptoCobroResponse buscarPorId(Integer id) {
        return aResponse(obtener(id));
    }

    @Override
    @Transactional
    public ConceptoCobroResponse crear(ConceptoCobroRequest request) {
        String nombre = request.getNombre().trim();
        if (iConceptoCobroRepository.existsByNombre(nombre)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un concepto de cobro con el nombre: " + nombre);
        }

        ConceptoCobroEntity concepto = ConceptoCobroEntity.builder()
                .nombre(nombre)
                .descripcion(request.getDescripcion())
                .montoSugerido(montoOCero(request))
                .activo(true)
                .createdAt(LocalDateTime.now())
                .build();

        return aResponse(iConceptoCobroRepository.save(concepto));
    }

    @Override
    @Transactional
    public ConceptoCobroResponse actualizar(Integer id, ConceptoCobroRequest request) {
        String nombre = request.getNombre().trim();
        ConceptoCobroEntity existente = obtener(id);

        if (iConceptoCobroRepository.existsByNombreAndIdNot(nombre, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otro concepto de cobro con el nombre: " + nombre);
        }

        existente.setNombre(nombre);
        existente.setDescripcion(request.getDescripcion());
        existente.setMontoSugerido(montoOCero(request));
        existente.setUpdatedAt(LocalDateTime.now());

        return aResponse(iConceptoCobroRepository.save(existente));
    }

    @Override
    @Transactional
    public ConceptoCobroResponse activar(Integer id) {
        ConceptoCobroEntity existente = obtener(id);
        existente.setActivo(true);
        existente.setUpdatedAt(LocalDateTime.now());
        return aResponse(iConceptoCobroRepository.save(existente));
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        ConceptoCobroEntity existente = obtener(id);
        existente.setActivo(false);
        existente.setUpdatedAt(LocalDateTime.now());
        iConceptoCobroRepository.save(existente);
    }

    private ConceptoCobroEntity obtener(Integer id) {
        return iConceptoCobroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Concepto de cobro no encontrado: " + id));
    }

    private BigDecimal montoOCero(ConceptoCobroRequest request) {
        return request.getMontoSugerido() != null ? request.getMontoSugerido() : BigDecimal.ZERO;
    }

    private ConceptoCobroResponse aResponse(ConceptoCobroEntity concepto) {
        return objectMapper.convertValue(concepto, ConceptoCobroResponse.class);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ConceptoCobroResponse> listarPaginado(Pageable pageable) {
        return iConceptoCobroRepository.findAll(pageable).map(this::aResponse);
    }

}