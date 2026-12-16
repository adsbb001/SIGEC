package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Fila de la lista de recibos: solo lo necesario para ubicar el recibo. */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReciboResumenResponse {
    private Integer id;
    private String numero;
    private LocalDate fecha;
    private String socio;
    private MetodoPago metodo;
    private EstadoPago estado;
    private BigDecimal total;
}
