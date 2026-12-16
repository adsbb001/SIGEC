package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Recibo de pago INTERNO de la asociacion. No es una boleta ni una factura SUNAT.
 * Solo trae lo esencial: numero, fecha, socio, lineas, total, metodo y estado.
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ReciboResponse {

    private Integer id;
    private String numero;
    private LocalDate fecha;
    private String emitidoEn;
    private String cajero;
    private MetodoPago metodo;
    private EstadoPago estado;
    private BigDecimal total;
    private String anuladoEn;
    private String motivoAnulacion;

    /** Vacio cuando todos los cargos son de puestos de la asociacion. */
    private List<SocioDatos> socios;
    private List<Linea> lineas;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SocioDatos {
        private String documento;
        private String nombres;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class Linea {
        private String concepto;
        private String puesto;
        private String periodo;
        private BigDecimal monto;
    }
}
