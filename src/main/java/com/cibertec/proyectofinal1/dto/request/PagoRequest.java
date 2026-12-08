package com.cibertec.proyectofinal1.dto.request;

import com.cibertec.proyectofinal1.enums.MetodoPago;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PagoRequest {

    @NotEmpty(message = "Debe seleccionar al menos un cargo")
    private List<Integer> cargoIds;

    @NotNull(message = "El metodo de pago es obligatorio")
    private MetodoPago metodo;

    // TEMPORAL: hasta que este security, el usuario viene en el request.
    // Cuando D implemente JWT, se reemplaza por el usuario autenticado.
    @NotNull(message = "El usuario es obligatorio")
    private Integer usuarioId;
}