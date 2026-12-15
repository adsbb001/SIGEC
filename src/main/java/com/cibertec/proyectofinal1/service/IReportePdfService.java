package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.ReporteResponse;
import com.cibertec.proyectofinal1.enums.TipoReporte;

public interface IReportePdfService {

    byte[] generar(TipoReporte tipo, ReporteResponse<?> reporte);
}
