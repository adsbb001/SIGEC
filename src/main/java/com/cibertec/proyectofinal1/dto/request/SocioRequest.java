package com.cibertec.proyectofinal1.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocioRequest {

    @NotBlank(message = "El documento es obligatorio")
    @Size(min = 8, max = 15, message = "El documento debe tener entre 8 y 15 caracteres")
    private String documento;

    @NotBlank(message = "Los nombres son obligatorios")
    @Size(max = 120, message = "Los nombres no pueden exceder 120 caracteres")
    private String nombres;

    @Size(max = 20, message = "El teléfono no puede exceder 20 caracteres")
    private String telefono;   // opcional, por eso no lleva @NotBlank
}