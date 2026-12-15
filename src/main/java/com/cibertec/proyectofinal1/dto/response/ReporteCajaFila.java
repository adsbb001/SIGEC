package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReporteCajaFila {
    private String numero;
    private String fecha;
    private String metodo;
    private Integer items;
    private String usuario;
    private String estado;
    private BigDecimal total;
}
