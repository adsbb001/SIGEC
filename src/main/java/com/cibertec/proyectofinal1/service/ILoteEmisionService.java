package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.AnulacionRequest;
import com.cibertec.proyectofinal1.dto.request.EmisionMasivaRequest;
import com.cibertec.proyectofinal1.dto.response.LoteEmisionResponse;
import com.cibertec.proyectofinal1.dto.response.PrevisualizacionEmisionResponse;

import java.util.List;

public interface ILoteEmisionService {

    List<LoteEmisionResponse> listarTodos();
    LoteEmisionResponse buscarPorId(Integer id);
    PrevisualizacionEmisionResponse previsualizar(EmisionMasivaRequest request);
    LoteEmisionResponse emitir(EmisionMasivaRequest request);
    LoteEmisionResponse anular(Integer id, AnulacionRequest request);
}