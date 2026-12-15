package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.PuestoRequest;
import com.cibertec.proyectofinal1.dto.response.PuestoResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface IPuestoService {

    List<PuestoResponse> listarTodos();
    PuestoResponse buscarPorId(Integer id);
    PuestoResponse crear(PuestoRequest request);
    PuestoResponse actualizar(Integer id, PuestoRequest request);
    void eliminar(Integer id);
    Page<PuestoResponse> listarPaginado(String busqueda, Pageable pageable);
}