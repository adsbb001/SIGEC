package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.AnulacionRequest;
import com.cibertec.proyectofinal1.dto.request.CargoRequest;
import com.cibertec.proyectofinal1.dto.response.CargoResponse;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ICargoService {

    List<CargoResponse> listar(EstadoCargo estado, String periodo, Integer puestoId,
                               Integer socioId, Integer conceptoId);
    CargoResponse buscarPorId(Integer id);
    CargoResponse crear(CargoRequest request);
    CargoResponse anular(Integer id, AnulacionRequest request);
    Page<CargoResponse> listarPaginado(EstadoCargo estado, String periodo, Integer puestoId,
                                       Integer socioId, Integer conceptoId, Pageable pageable);
}