package com.cibertec.proyectofinal1.dto.response;

import lombok.*;
import java.math.BigDecimal;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PagoDetalleResponse {
    private Integer cargoId;
    private String puestoCodigo;
    private Integer socioId;
    private String socioDocumento;
    private String socioNombre;
    private String conceptoNombre;
    private String periodo;
    private BigDecimal monto;
}