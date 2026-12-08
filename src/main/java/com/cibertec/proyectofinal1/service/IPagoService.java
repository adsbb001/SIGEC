package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.AnularPagoRequest;
import com.cibertec.proyectofinal1.dto.request.PagoRequest;
import com.cibertec.proyectofinal1.dto.response.PagoResponse;

import java.util.List;

public interface IPagoService {

    List<PagoResponse> listarTodos();
    PagoResponse buscarPorId(Integer id);
    PagoResponse crear(PagoRequest request);
    PagoResponse anular(Integer id, AnularPagoRequest request);
}