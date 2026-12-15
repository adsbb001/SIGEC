package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReporteSocioFila {
    private String documento;
    private String nombres;
    private String telefono;
    private String estado;
    private Integer totalPuestos;
    private BigDecimal deudaPendiente;
}
