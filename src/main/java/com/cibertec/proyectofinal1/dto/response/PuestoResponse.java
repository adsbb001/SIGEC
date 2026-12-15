package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.TipoDueno;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PuestoResponse {
    private Integer id;
    private String codigo;
    private String seccion;
    private TipoDueno tipoDueno;
    private Integer socioId;
    private String socioNombre;
    private Boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private BigDecimal deudaPendiente;
}