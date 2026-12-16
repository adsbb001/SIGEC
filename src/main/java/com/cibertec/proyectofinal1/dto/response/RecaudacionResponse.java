package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Resumen de recaudacion (solo recibos EMITIDOS). Sirve para las tres vistas:
 * por periodo, por metodo de pago y por concepto. Es informacion agregada, sin listado de recibos.
 */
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
        /** Periodo (AAAA-MM), codigo del metodo o nombre del concepto. */
        private String clave;
        private String etiqueta;
        /** Recibos (periodo y metodo) o items cobrados (concepto). */
        private int cantidad;
        private BigDecimal monto;
        /** Participacion sobre el total recaudado, de 0 a 100. */
        private BigDecimal porcentaje;
    }
}
