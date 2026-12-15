package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.EstadoLote;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class LoteEmisionResponse {
    private Integer id;
    private Integer conceptoId;
    private String conceptoNombre;
    private String periodo;
    private BigDecimal monto;
    private BigDecimal montoTotal;
    private String alcance;
    private String seccion;
    private Integer socioId;
    private String socioNombre;
    private Integer creados;
    private Integer omitidos;
    private EstadoLote estado;
    private Integer usuarioId;
    private String usuarioNombre;
    private LocalDateTime createdAt;
    private LocalDateTime anuladoAt;
}