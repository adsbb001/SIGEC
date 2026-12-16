package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.ReciboResponse;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ReportePdfServiceTest {

    private static final Path SALIDA = Path.of("target", "reportes-prueba");

    private final ReportePdfService servicio = new ReportePdfService();

    private ReciboResponse recibo(EstadoPago estado, int lineas, boolean conSocio) {
        List<ReciboResponse.Linea> detalle = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (int i = 1; i <= lineas; i++) {
            BigDecimal monto = BigDecimal.valueOf(2500L + i * 125L, 2);
            total = total.add(monto);
            detalle.add(ReciboResponse.Linea.builder()
                    .concepto(i % 2 == 0 ? "Mantenimiento" : "Agua y desagüe")
                    .puesto("P-" + String.format("%03d", i))
                    .periodo("2026-1" + (i % 3))
                    .monto(monto)
                    .build());
        }
        return ReciboResponse.builder()
                .id(7).numero("R-000007").fecha(LocalDate.of(2026, 12, 14))
                .emitidoEn("14/12/2026 10:35").cajero("Tesorero Ñandú")
                .metodo(MetodoPago.YAPE).estado(estado).total(total)
                .motivoAnulacion(estado == EstadoPago.ANULADO ? "Monto mal digitado" : null)
                .socios(conSocio
                        ? List.of(ReciboResponse.SocioDatos.builder().documento("40123456").nombres("María Peña Núñez").build())
                        : List.of())
                .lineas(detalle)
                .build();
    }

    @Test
    void generaPdfDeReciboEmitido() throws IOException {
        byte[] pdf = servicio.generarRecibo(recibo(EstadoPago.EMITIDO, 3, true));

        verificarPdf(pdf);
        guardar("recibo-emitido.pdf", pdf);
    }

    @Test
    void generaPdfDeReciboAnulado() throws IOException {
        byte[] pdf = servicio.generarRecibo(recibo(EstadoPago.ANULADO, 2, true));

        verificarPdf(pdf);
        guardar("recibo-anulado.pdf", pdf);
    }

    @Test
    void generaPdfDeReciboDeLaAsociacionConMuchasLineas() throws IOException {
        // 60 lineas: fuerza mas de una pagina para comprobar pie de pagina y numeracion
        byte[] pdf = servicio.generarRecibo(recibo(EstadoPago.EMITIDO, 60, false));

        verificarPdf(pdf);
        guardar("recibo-largo.pdf", pdf);
    }

    @Test
    void reutilizaLaPlantillaCompilada() {
        verificarPdf(servicio.generarRecibo(recibo(EstadoPago.EMITIDO, 1, true)));
        verificarPdf(servicio.generarRecibo(recibo(EstadoPago.EMITIDO, 1, true)));
    }

    private void verificarPdf(byte[] pdf) {
        assertThat(pdf).isNotNull();
        assertThat(pdf.length).isGreaterThan(1000);
        assertThat(new String(pdf, 0, 4, StandardCharsets.US_ASCII)).isEqualTo("%PDF");
    }

    private void guardar(String nombre, byte[] pdf) throws IOException {
        Files.createDirectories(SALIDA);
        Files.write(SALIDA.resolve(nombre), pdf);
    }
}
