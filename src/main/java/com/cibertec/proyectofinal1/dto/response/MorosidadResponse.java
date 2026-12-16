package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class MorosidadResponse {

    private String generadoEn;
    private String periodoActual;

    private BigDecimal deudaVencida;
    private BigDecimal deudaVigente;
    private int cargosVencidos;
    private int sociosMorosos;
    private int sociosActivos;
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
        private BigDecimal porcentaje;
    }
}
