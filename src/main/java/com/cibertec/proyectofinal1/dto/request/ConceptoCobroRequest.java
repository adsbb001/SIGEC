package com.cibertec.proyectofinal1.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConceptoCobroRequest {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 60, message = "El nombre no puede exceder 60 caracteres")
    private String nombre;

    @Size(max = 200, message = "La descripcion no puede exceder 200 caracteres")
    private String descripcion;

    @DecimalMin(value = "0.00", message = "El monto sugerido no puede ser negativo")
    @Digits(integer = 10, fraction = 2, message = "El monto sugerido admite hasta 10 enteros y 2 decimales")
    private BigDecimal montoSugerido;
}