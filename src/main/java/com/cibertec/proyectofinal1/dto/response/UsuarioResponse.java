package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.Rol;
import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class UsuarioResponse {
    private Integer id;
    private String username;
    private String nombreCompleto;
    private Rol rol;
    private Boolean activo;
    private LocalDateTime createdAt;
    // Nunca se expone el passwordHash
}