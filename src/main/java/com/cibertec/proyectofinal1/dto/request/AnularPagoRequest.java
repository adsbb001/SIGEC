package com.cibertec.proyectofinal1.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AnularPagoRequest {

    @NotBlank(message = "El motivo es obligatorio")
    @Size(max = 200, message = "El motivo no puede exceder 200 caracteres")
    private String motivo;

    // TEMPORAL: igual que en PagoRequest
    @NotNull(message = "El usuario es obligatorio")
    private Integer usuarioId;
}