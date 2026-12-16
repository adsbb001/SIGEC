package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Morosidad de los socios. Moroso = cargo PENDIENTE de un periodo anterior al mes actual.
 * Solo cuentan los cargos de puestos asignados a socios (los de la asociacion no se cobran a nadie).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MorosidadResponse {

    private String generadoEn;
    private String periodoActual;

    private BigDecimal deudaVencida;
    /** Pendiente del mes actual (o posterior): todavia no es mora. */
    private BigDecimal deudaVigente;
    private int cargosVencidos;
    private int sociosMorosos;
    private int sociosActivos;
    /** Deuda vencida sobre lo emitido en periodos vencidos, de 0 a 100. */
    private BigDecimal tasaMorosidad;

    private List<Fila> porAntiguedad;
    private List<Fila> porConcepto;
    private List<Fila> porSeccion;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Fila {
        private String etiqueta;
        private int cargos;
        private int socios;
        private BigDecimal monto;
        /** Participacion sobre la deuda vencida, de 0 a 100. */
        private BigDecimal porcentaje;
    }
}
