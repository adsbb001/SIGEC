package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReporteLoteFila {
    private Integer id;
    private String concepto;
    private String periodo;
    private String alcance;
    private BigDecimal monto;
    private Integer creados;
    private Integer omitidos;
    private BigDecimal montoTotal;
    private String estado;
    private String usuario;
    private String fecha;
}
