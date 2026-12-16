package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.ReciboResponse;

public interface IReportePdfService {

    byte[] generarRecibo(ReciboResponse recibo);
}
