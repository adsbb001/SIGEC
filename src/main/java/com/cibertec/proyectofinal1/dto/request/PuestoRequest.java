package com.cibertec.proyectofinal1.dto.request;

import com.cibertec.proyectofinal1.enums.TipoDueno;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PuestoRequest {

    @NotBlank(message = "El codigo es obligatorio")
    @Size(max = 10, message = "El codigo no puede exceder 10 caracteres")
    @Pattern(regexp = "^[A-Za-z0-9]+(-[A-Za-z0-9]+)*$",
            message = "El codigo solo admite letras, numeros y guiones simples, sin guiones dobles ni espacios")
    private String codigo;

    @NotBlank(message = "La seccion es obligatoria")
    @Size(max = 60, message = "La seccion no puede exceder 60 caracteres")
    private String seccion;

    @NotNull(message = "El tipo de dueno es obligatorio")
    private TipoDueno tipoDueno;

    private Integer socioId;
}