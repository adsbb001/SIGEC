package com.cibertec.proyectofinal1.dto.request;

import com.cibertec.proyectofinal1.enums.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UsuarioRequest {

    @NotBlank(message = "El username es obligatorio")
    @Size(max = 40, message = "El username no puede exceder 40 caracteres")
    private String username;

    // Sin anotación: se valida en el service.
    // Obligatoria al crear; opcional al editar (vacía = conservar la actual).
    private String password;

    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(max = 120, message = "El nombre no puede exceder 120 caracteres")
    private String nombreCompleto;

    @NotNull(message = "El rol es obligatorio")
    private Rol rol;
}