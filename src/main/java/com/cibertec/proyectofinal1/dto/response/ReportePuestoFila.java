package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReportePuestoFila {
    private String seccion;
    private String codigo;
    private String tipoDueno;
    private String dueno;
    private String estado;
    private BigDecimal deudaPendiente;
}
