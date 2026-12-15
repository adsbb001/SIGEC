package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.UsuarioRequest;
import com.cibertec.proyectofinal1.dto.response.UsuarioResponse;

import java.util.List;

public interface IUsuarioService {

    List<UsuarioResponse> listar();

    UsuarioResponse buscarPorId(Integer id);

    UsuarioResponse crear(UsuarioRequest request);

    UsuarioResponse actualizar(Integer id, UsuarioRequest request);

    void desactivar(Integer id);

    UsuarioResponse activar(Integer id);
}