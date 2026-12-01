package com.cibertec.proyectofinal1.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SocioResponse {

    private Integer id;
    private String documento;
    private String nombres;
    private String telefono;
    private Boolean activo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}