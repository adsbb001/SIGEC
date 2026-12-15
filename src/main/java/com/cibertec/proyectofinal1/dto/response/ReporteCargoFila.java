package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReporteCargoFila {
    private Integer id;
    private String puesto;
    private String dueno;
    private String concepto;
    private String periodo;
    private String fechaEmision;
    private String estado;
    private BigDecimal monto;
}
