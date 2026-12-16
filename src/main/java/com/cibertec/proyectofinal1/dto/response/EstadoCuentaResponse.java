package com.cibertec.proyectofinal1.dto.response;

import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Estado de cuenta de un socio: sus cargos, sus recibos y los totales.
 * Generado = pendiente + pagado (los cargos anulados no cuentan como deuda ni como cobro).
 */
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class EstadoCuentaResponse {

    private SocioDatos socio;
    private String generadoEn;

    private BigDecimal totalGenerado;
    private BigDecimal totalPagado;
    private BigDecimal totalPendiente;
    private BigDecimal totalAnulado;

    private List<CargoFila> cargos;
    private List<ReciboFila> recibos;

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class SocioDatos {
        private Integer id;
        private String documento;
        private String nombres;
        private String telefono;
        private Boolean activo;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class CargoFila {
        private String periodo;
        private String concepto;
        private String puesto;
        private EstadoCargo estado;
        private BigDecimal monto;
    }

    @Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReciboFila {
        private Integer id;
        private String numero;
        private LocalDate fecha;
        private MetodoPago metodo;
        private EstadoPago estado;
        private BigDecimal total;
    }
}
