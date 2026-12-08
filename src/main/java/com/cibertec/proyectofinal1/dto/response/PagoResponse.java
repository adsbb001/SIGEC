package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PagoResponse {
    private Integer id;
    private String numero;
    private LocalDate fecha;
    private MetodoPago metodo;
    private BigDecimal total;
    private EstadoPago estado;
    private String usuarioNombre;
    private LocalDateTime createdAt;
    private LocalDateTime anuladoAt;
    private String motivoAnulacion;
    private List<PagoDetalleResponse> detalles;
}