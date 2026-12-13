package com.cibertec.proyectofinal1.service;


import com.cibertec.proyectofinal1.dto.request.SocioRequest;
import com.cibertec.proyectofinal1.dto.response.SocioResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ISocioService {

    List<SocioResponse> listarTodos();
    SocioResponse buscarPorId(Integer id);
    SocioResponse crear(SocioRequest request);
    SocioResponse actualizar(Integer id,SocioRequest request);
    void eliminar(Integer id);
    SocioResponse activar(Integer id);
    Page<SocioResponse> listarPaginado(String busqueda, Pageable pageable);
}
