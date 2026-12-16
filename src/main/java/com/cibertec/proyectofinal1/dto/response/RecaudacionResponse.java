package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RecaudacionResponse {

    private String filtros;
    private String generadoEn;

    private BigDecimal totalRecaudado;
    private int recibos;
    private int items;
    private BigDecimal promedioPorRecibo;
    private int recibosAnulados;

    private List<Fila> filas;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Fila {
        private String clave;
        private String etiqueta;
        private int cantidad;
        private BigDecimal monto;
        private BigDecimal porcentaje;
    }
}
