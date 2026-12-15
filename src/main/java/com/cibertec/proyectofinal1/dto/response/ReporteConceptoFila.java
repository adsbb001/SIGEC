package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReporteConceptoFila {
    private String nombre;
    private String descripcion;
    private BigDecimal montoSugerido;
    private String estado;
    private Integer cargosEmitidos;
    private BigDecimal totalEmitido;
    private BigDecimal totalCobrado;
    private BigDecimal totalPendiente;
}
