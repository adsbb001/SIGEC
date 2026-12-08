package com.cibertec.proyectofinal1.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ConceptoCobroResponse {
    private Integer id;
    private String nombre;
    private String descripcion;
    private BigDecimal montoSugerido;
    private Boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}