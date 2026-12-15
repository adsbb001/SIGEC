package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.ConceptoCobroRequest;
import com.cibertec.proyectofinal1.dto.response.ConceptoCobroResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface IConceptoCobroService {

    List<ConceptoCobroResponse> listarTodos();
    List<ConceptoCobroResponse> listarActivos();
    ConceptoCobroResponse buscarPorId(Integer id);
    ConceptoCobroResponse crear(ConceptoCobroRequest request);
    ConceptoCobroResponse actualizar(Integer id, ConceptoCobroRequest request);
    ConceptoCobroResponse activar(Integer id);
    void eliminar(Integer id);
    Page<ConceptoCobroResponse> listarPaginado(Pageable pageable);
}