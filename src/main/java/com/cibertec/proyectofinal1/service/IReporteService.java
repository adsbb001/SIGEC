package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;

import java.time.LocalDate;
import java.util.List;

public interface IReporteService {

    EstadoCuentaResponse estadoCuenta(Integer socioId);

    List<ReciboResumenResponse> listarRecibos(LocalDate desde, LocalDate hasta, MetodoPago metodo,
                                              EstadoPago estado, String busqueda);

    ReciboResponse obtenerRecibo(Integer pagoId);

    RecaudacionResponse recaudacionPorPeriodo(LocalDate desde, LocalDate hasta);

    RecaudacionResponse recaudacionPorMetodo(LocalDate desde, LocalDate hasta);

    RecaudacionResponse recaudacionPorConcepto(LocalDate desde, LocalDate hasta);

    MorosidadResponse morosidad();
}
