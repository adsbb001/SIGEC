package com.cibertec.proyectofinal1.service;


import com.cibertec.proyectofinal1.dto.request.SocioRequest;
import com.cibertec.proyectofinal1.dto.response.SocioResponse;


import java.util.List;

public interface ISocioService {

    List<SocioResponse> listarTodos();
    SocioResponse buscarPorId(Integer id);
    SocioResponse crear(SocioRequest request);
    SocioResponse actualizar(Integer id,SocioRequest request);
    void eliminar(Integer id);
    List<SocioResponse> buscar(String texto);
    SocioResponse activar(Integer id);
}
