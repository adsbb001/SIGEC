package com.cibertec.proyectofinal1.dto.request;

import com.cibertec.proyectofinal1.enums.AlcanceEmision;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmisionMasivaRequest {

    @NotNull(message = "El concepto es obligatorio")
    private Integer conceptoId;

    @NotBlank(message = "El periodo es obligatorio")
    @Pattern(regexp = "^[0-9]{4}-(0[1-9]|1[0-2])$",
            message = "El periodo debe tener formato AAAA-MM (ej. 2026-12)")
    private String periodo;

    @NotNull(message = "El monto es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto debe ser mayor a 0")
    @Digits(integer = 10, fraction = 2, message = "El monto admite hasta 10 enteros y 2 decimales")
    private BigDecimal monto;

    @NotNull(message = "El alcance es obligatorio")
    private AlcanceEmision alcance;

    @Size(max = 60, message = "La seccion no puede exceder 60 caracteres")
    private String seccion;

    private Integer socioId;

    @NotNull(message = "El usuario es obligatorio")
    private Integer usuarioId;
}