package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.EstadoCargo;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CargoResponse {
    private Integer id;
    private Integer puestoId;
    private String puestoCodigo;
    private String puestoSeccion;
    private Integer socioId;
    private String duenoNombre;
    private Integer conceptoId;
    private String conceptoNombre;
    private Integer loteId;
    private String periodo;
    private BigDecimal monto;
    private EstadoCargo estado;
    private LocalDate fechaEmision;
    private LocalDateTime createdAt;
    private LocalDateTime anuladoAt;
    private String motivoAnulacion;
}