package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.enums.EstadoLote;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import com.cibertec.proyectofinal1.enums.TipoDueno;

import java.time.LocalDate;

public interface IReporteService {

    ReporteResponse<ReporteSocioFila> reporteSocios(Boolean activo, Boolean soloConDeuda);

    ReporteResponse<ReportePuestoFila> reportePuestos(String seccion, TipoDueno tipoDueno, Boolean activo);

    ReporteResponse<ReporteConceptoFila> reporteConceptos(Boolean activo);

    ReporteResponse<?> reporteCargos(EstadoCargo estado, String periodo, Integer conceptoId);

    ReporteResponse<ReporteLoteFila> reporteLotes(String periodo, EstadoLote estado);

    ReporteResponse<ReporteCajaFila> reporteCaja(LocalDate desde, LocalDate hasta, MetodoPago metodo);
}
