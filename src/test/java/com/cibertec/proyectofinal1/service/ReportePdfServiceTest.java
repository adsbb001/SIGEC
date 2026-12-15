package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.TipoReporte;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;


class ReportePdfServiceTest {

    private static final Path SALIDA = Path.of("target", "reportes-prueba");

    private final ReportePdfService servicio = new ReportePdfService();

    @ParameterizedTest
    @EnumSource(TipoReporte.class)
    void generaPdfConDatos(TipoReporte tipo) throws IOException {
        ReporteResponse<?> reporte = conDatos(tipo);

        byte[] pdf = servicio.generar(tipo, reporte);

        verificarPdf(pdf);
        guardar(tipo.getArchivo() + "-con-datos.pdf", pdf);
    }

    @ParameterizedTest
    @EnumSource(TipoReporte.class)
    void generaPdfSinDatos(TipoReporte tipo) throws IOException {
        ReporteResponse<?> reporte = sinDatos(tipo);

        byte[] pdf = servicio.generar(tipo, reporte);

        verificarPdf(pdf);
        guardar(tipo.getArchivo() + "-sin-datos.pdf", pdf);
    }

    @Test
    void reutilizaLaPlantillaCompilada() {
        byte[] primero = servicio.generar(TipoReporte.SOCIOS, conDatos(TipoReporte.SOCIOS));
        byte[] segundo = servicio.generar(TipoReporte.SOCIOS, conDatos(TipoReporte.SOCIOS));

        verificarPdf(primero);
        verificarPdf(segundo);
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

    private ReporteResponse<?> conDatos(TipoReporte tipo) {
        // 45 filas: fuerza mas de una pagina para comprobar pie de pagina y numeracion
        return switch (tipo) {
            case SOCIOS -> reporte("Reporte de socios", filasSocios(45), resumenSocios());
            case PUESTOS -> reporte("Reporte de puestos", filasPuestos(45), resumenPuestos());
            case CONCEPTOS -> reporte("Reporte de conceptos de cobro", filasConceptos(8), resumenConceptos());
            case CARGOS -> reporte("Reporte de cargos", filasCargos(45), resumenCargos());
            case LOTES -> reporte("Reporte de lotes de emisión", filasLotes(12), resumenLotes());
            case CAJA -> reporte("Reporte de caja", filasCaja(45), resumenCaja());
        };
    }

    private ReporteResponse<?> sinDatos(TipoReporte tipo) {
        return switch (tipo) {
            case SOCIOS -> reporte("Reporte de socios", List.<ReporteSocioFila>of(), resumenSocios());
            case PUESTOS -> reporte("Reporte de puestos", List.<ReportePuestoFila>of(), resumenPuestos());
            case CONCEPTOS -> reporte("Reporte de conceptos de cobro", List.<ReporteConceptoFila>of(), resumenConceptos());
            case CARGOS -> reporte("Reporte de cargos", List.<ReporteCargoFila>of(), resumenCargos());
            case LOTES -> reporte("Reporte de lotes de emisión", List.<ReporteLoteFila>of(), resumenLotes());
            case CAJA -> reporte("Reporte de caja", List.<ReporteCajaFila>of(), resumenCaja());
        };
    }

    private <T> ReporteResponse<T> reporte(String titulo, List<T> filas, Map<String, Object> resumen) {
        return ReporteResponse.<T>builder()
                .titulo(titulo)
                .filtros("Estado: Activos · Periodo: 2026-11")
                .generadoEn("14/12/2026 10:35")
                .resumen(resumen)
                .filas(filas)
                .build();
    }

    private static BigDecimal monto(int n) {
        return BigDecimal.valueOf(n * 12L + 1234L, 2).add(BigDecimal.valueOf(n * 37L));
    }

    private List<ReporteSocioFila> filasSocios(int n) {
        List<ReporteSocioFila> filas = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            filas.add(ReporteSocioFila.builder()
                    .documento(String.format("%08d", 40000000 + i))
                    .nombres("Socio de prueba número " + i + " Ñandú Peña")
                    .telefono(i % 5 == 0 ? null : "9" + String.format("%08d", i))
                    .estado(i % 7 == 0 ? "Inactivo" : "Activo")
                    .totalPuestos(i % 4)
                    .deudaPendiente(monto(i))
                    .build());
        }
        return filas;
    }

    private List<ReportePuestoFila> filasPuestos(int n) {
        String[] secciones = {"Abarrotes", "Bazar", "Carnes", "Frutas y verduras"};
        List<ReportePuestoFila> filas = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            filas.add(ReportePuestoFila.builder()
                    .seccion(secciones[i * secciones.length / n])   // ya viene ordenado por seccion
                    .codigo("P-" + String.format("%03d", i + 1))
                    .tipoDueno(i % 6 == 0 ? "Asociación" : "Socio")
                    .dueno(i % 6 == 0 ? "Asociación" : "Socio de prueba " + (i + 1))
                    .estado(i % 9 == 0 ? "Inactivo" : "Activo")
                    .deudaPendiente(monto(i))
                    .build());
        }
        return filas;
    }

    private List<ReporteConceptoFila> filasConceptos(int n) {
        List<ReporteConceptoFila> filas = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            filas.add(ReporteConceptoFila.builder()
                    .nombre("Concepto " + i)
                    .descripcion("Descripción larga de ejemplo para comprobar que el texto se ajusta en varias líneas "
                            + "dentro de la celda sin romper el diseño de la tabla del reporte. Concepto " + i)
                    .montoSugerido(monto(i))
                    .estado(i % 3 == 0 ? "Inactivo" : "Activo")
                    .cargosEmitidos(i * 3)
                    .totalEmitido(monto(i * 3))
                    .totalCobrado(monto(i))
                    .totalPendiente(monto(i * 2))
                    .build());
        }
        return filas;
    }

    private List<ReporteCargoFila> filasCargos(int n) {
        String[] estados = {"Pendiente", "Pagado", "Anulado"};
        List<ReporteCargoFila> filas = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            filas.add(ReporteCargoFila.builder()
                    .id(i)
                    .puesto("P-" + String.format("%03d", i))
                    .dueno(i % 5 == 0 ? "Asociación" : "Socio de prueba número " + i)
                    .concepto(i % 2 == 0 ? "Mantenimiento" : "Agua")
                    .periodo("2026-1" + (i % 3))
                    .fechaEmision("01/11/2026")
                    .estado(estados[i % 3])
                    .monto(monto(i))
                    .build());
        }
        return filas;
    }

    private List<ReporteLoteFila> filasLotes(int n) {
        List<ReporteLoteFila> filas = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            filas.add(ReporteLoteFila.builder()
                    .id(i)
                    .concepto("Mantenimiento")
                    .periodo("2026-11")
                    .alcance(i % 3 == 0 ? "Sección: Frutas y verduras" : i % 3 == 1 ? "Todos los puestos" : "Socio: Ana Torres")
                    .monto(monto(i))
                    .creados(i * 4)
                    .omitidos(i % 2)
                    .montoTotal(monto(i * 4))
                    .estado(i % 4 == 0 ? "Anulado" : "Activo")
                    .usuario("Tesorero")
                    .fecha("01/11/2026")
                    .build());
        }
        return filas;
    }

    private List<ReporteCajaFila> filasCaja(int n) {
        String[] metodos = {"Efectivo", "Yape", "Plin", "Transferencia"};
        List<ReporteCajaFila> filas = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            filas.add(ReporteCajaFila.builder()
                    .numero("R-" + String.format("%06d", i))
                    .fecha("02/11/2026")
                    .metodo(metodos[i % 4])
                    .items(i % 3 + 1)
                    .usuario("Tesorero")
                    .estado(i % 8 == 0 ? "Anulado" : "Emitido")
                    .total(monto(i))
                    .build());
        }
        return filas;
    }

    private Map<String, Object> resumenSocios() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("totalSocios", 45); r.put("sociosActivos", 40); r.put("totalPuestos", 60);
        r.put("deudaTotal", new BigDecimal("12345.60"));
        return r;
    }

    private Map<String, Object> resumenPuestos() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("totalPuestos", 45); r.put("puestosActivos", 40); r.put("puestosAsociacion", 8);
        r.put("deudaTotal", new BigDecimal("9876.50"));
        return r;
    }

    private Map<String, Object> resumenConceptos() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("totalConceptos", 8); r.put("conceptosActivos", 6);
        r.put("totalEmitido", new BigDecimal("5000.00"));
        r.put("totalCobrado", new BigDecimal("3200.00"));
        r.put("totalPendiente", new BigDecimal("1800.00"));
        return r;
    }

    private Map<String, Object> resumenCargos() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("totalCargos", 45);
        r.put("montoPendiente", new BigDecimal("1500.00"));
        r.put("montoPagado", new BigDecimal("2500.00"));
        r.put("montoAnulado", new BigDecimal("300.00"));
        r.put("itemsPendientes", 15); r.put("itemsPagados", 15); r.put("itemsAnulados", 15);
        return r;
    }

    private Map<String, Object> resumenLotes() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("totalLotes", 12); r.put("lotesActivos", 9); r.put("lotesAnulados", 3);
        r.put("cargosCreados", 180);
        r.put("montoEmitido", new BigDecimal("7200.00"));
        return r;
    }

    private Map<String, Object> resumenCaja() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("recibosEmitidos", 40); r.put("recibosAnulados", 5);
        r.put("totalCobrado", new BigDecimal("4100.00"));
        r.put("totalAnulado", new BigDecimal("350.00"));
        r.put("efectivo", new BigDecimal("2000.00"));
        r.put("yape", new BigDecimal("1000.00"));
        r.put("plin", new BigDecimal("600.00"));
        r.put("transferencia", new BigDecimal("500.00"));
        return r;
    }
}
