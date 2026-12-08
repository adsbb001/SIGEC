package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PrevisualizacionEmisionResponse {
    private Integer puestosObjetivo;
    private Integer cargosACrear;
    private Integer omitidos;
    private BigDecimal montoTotal;
}