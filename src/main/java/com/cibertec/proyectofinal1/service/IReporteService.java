package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;

import java.time.LocalDate;
import java.util.List;

public interface IReporteService {

    /** Cargos, recibos y totales de un socio. */
    EstadoCuentaResponse estadoCuenta(Integer socioId);

    /** Lista de recibos con busqueda (numero, socio o documento) y filtros. */
    List<ReciboResumenResponse> listarRecibos(LocalDate desde, LocalDate hasta, MetodoPago metodo,
                                              EstadoPago estado, String busqueda);

    /** Documento de un recibo interno. */
    ReciboResponse obtenerRecibo(Integer pagoId);

    RecaudacionResponse recaudacionPorPeriodo(LocalDate desde, LocalDate hasta);

    RecaudacionResponse recaudacionPorMetodo(LocalDate desde, LocalDate hasta);

    RecaudacionResponse recaudacionPorConcepto(LocalDate desde, LocalDate hasta);

    MorosidadResponse morosidad();
}
