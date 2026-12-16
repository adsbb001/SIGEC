package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.ReciboResponse;

public interface IReportePdfService {

    /** PDF del recibo interno de pago (no es un comprobante SUNAT). */
    byte[] generarRecibo(ReciboResponse recibo);
}
