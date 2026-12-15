package com.cibertec.proyectofinal1.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoReporte {
    SOCIOS("reportes/socios.jrxml", "socios"),
    PUESTOS("reportes/puestos.jrxml", "puestos"),
    CONCEPTOS("reportes/conceptos.jrxml", "conceptos"),
    CARGOS("reportes/cargos.jrxml", "cargos"),
    LOTES("reportes/lotes.jrxml", "lotes"),
    CAJA("reportes/caja.jrxml", "caja");

    private final String plantilla;
    private final String archivo;
}
