package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.util.List;
import java.util.Map;


@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReporteResponse<T> {
    private String titulo;
    private String filtros;
    private String generadoEn;
    private Map<String, Object> resumen;
    private List<T> filas;
}
