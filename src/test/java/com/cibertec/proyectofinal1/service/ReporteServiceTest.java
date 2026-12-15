package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock private ISocioService iSocioService;
    @Mock private IPuestoService iPuestoService;
    @Mock private IConceptoCobroService iConceptoCobroService;
    @Mock private ICargoService iCargoService;
    @Mock private ILoteEmisionService iLoteEmisionService;
    @Mock private IPagoService iPagoService;

    private ReporteService servicio;

    @BeforeEach
    void setUp() {
        servicio = new ReporteService(iSocioService, iPuestoService, iConceptoCobroService,
                iCargoService, iLoteEmisionService, iPagoService);
    }

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }


    private List<SocioResponse> socios() {
        return List.of(
                SocioResponse.builder().id(1).documento("11111111").nombres("Zoila Rios").telefono("999")
                        .activo(true).totalPuestos(2L).deudaPendiente(bd("100.50")).build(),
                SocioResponse.builder().id(2).documento("22222222").nombres("Ana Torres")
                        .activo(true).totalPuestos(1L).deudaPendiente(bd("0")).build(),
                SocioResponse.builder().id(3).documento("33333333").nombres("Beto Cruz").telefono("888")
                        .activo(false).totalPuestos(0L).deudaPendiente(bd("250")).build());
    }

    @Test
    void socios_ordenaPorDeudaYCalculaResumen() {
        when(iSocioService.listarTodos()).thenReturn(socios());

        ReporteResponse<ReporteSocioFila> reporte = servicio.reporteSocios(null, null);

        assertThat(reporte.getFilas()).extracting(ReporteSocioFila::getNombres)
                .containsExactly("Beto Cruz", "Zoila Rios", "Ana Torres");
        assertThat(reporte.getResumen().get("totalSocios")).isEqualTo(3);
        assertThat(reporte.getResumen().get("sociosActivos")).isEqualTo(2);
        assertThat(reporte.getResumen().get("totalPuestos")).isEqualTo(3);
        assertThat(reporte.getResumen().get("deudaTotal")).isEqualTo(bd("350.50"));
        assertThat(reporte.getFiltros()).startsWith("ninguno");
    }

    @Test
    void socios_filtraActivosConDeuda() {
        when(iSocioService.listarTodos()).thenReturn(socios());

        ReporteResponse<ReporteSocioFila> reporte = servicio.reporteSocios(true, true);

        assertThat(reporte.getFilas()).extracting(ReporteSocioFila::getNombres).containsExactly("Zoila Rios");
        assertThat(reporte.getFiltros()).isEqualTo("Estado: Activos · Solo con deuda pendiente");
    }


    @Test
    void puestos_ordenaPorSeccionYCuentaLosDeLaAsociacion() {
        when(iPuestoService.listarTodos()).thenReturn(List.of(
                PuestoResponse.builder().id(1).codigo("B-02").seccion("Bazar").tipoDueno(TipoDueno.SOCIO)
                        .socioNombre("Zoila Rios").activo(true).deudaPendiente(bd("40")).build(),
                PuestoResponse.builder().id(2).codigo("A-01").seccion("Abarrotes").tipoDueno(TipoDueno.SOCIO)
                        .socioNombre("Ana Torres").activo(true).deudaPendiente(bd("0")).build(),
                PuestoResponse.builder().id(3).codigo("B-01").seccion("Bazar").tipoDueno(TipoDueno.ASOCIACION)
                        .activo(false).deudaPendiente(bd("60.25")).build()));

        ReporteResponse<ReportePuestoFila> reporte = servicio.reportePuestos(null, null, null);

        assertThat(reporte.getFilas()).extracting(ReportePuestoFila::getCodigo)
                .containsExactly("A-01", "B-01", "B-02");
        assertThat(reporte.getFilas().get(1).getDueno()).isEqualTo("Asociación");
        assertThat(reporte.getResumen().get("puestosAsociacion")).isEqualTo(1);
        assertThat(reporte.getResumen().get("puestosActivos")).isEqualTo(2);
        assertThat(reporte.getResumen().get("deudaTotal")).isEqualTo(bd("100.25"));
    }


    @Test
    void conceptos_ignoraCargosAnuladosEnLosTotales() {
        when(iConceptoCobroService.listarTodos()).thenReturn(List.of(
                ConceptoCobroResponse.builder().id(10).nombre("Mantenimiento").montoSugerido(bd("30")).activo(true).build()));
        when(iCargoService.listar(null, null, null, null, null)).thenReturn(List.of(
                cargo(1, EstadoCargo.PENDIENTE, "2026-11", "30"),
                cargo(2, EstadoCargo.PAGADO, "2026-11", "30"),
                cargo(3, EstadoCargo.ANULADO, "2026-10", "30")));

        ReporteResponse<ReporteConceptoFila> reporte = servicio.reporteConceptos(null);

        ReporteConceptoFila fila = reporte.getFilas().get(0);
        assertThat(fila.getCargosEmitidos()).isEqualTo(2);
        assertThat(fila.getTotalEmitido()).isEqualTo(bd("60"));
        assertThat(fila.getTotalCobrado()).isEqualTo(bd("30"));
        assertThat(fila.getTotalPendiente()).isEqualTo(bd("30"));
    }


    private CargoResponse cargo(int id, EstadoCargo estado, String periodo, String monto) {
        return CargoResponse.builder().id(id).puestoCodigo("A-0" + id).duenoNombre("Ana Torres")
                .conceptoId(10).conceptoNombre("Mantenimiento").periodo(periodo).monto(bd(monto))
                .estado(estado).fechaEmision(LocalDate.of(2026, 11, 1)).build();
    }

    @Test
    void cargos_resumenPorEstado() {
        when(iCargoService.listar(null, null, null, null, null)).thenReturn(List.of(
                cargo(1, EstadoCargo.PENDIENTE, "2026-11", "30"),
                cargo(2, EstadoCargo.PAGADO, "2026-11", "30"),
                cargo(3, EstadoCargo.ANULADO, "2026-10", "15")));

        ReporteResponse<ReporteCargoFila> reporte = servicio.reporteCargos(null, null, null);

        assertThat(reporte.getFilas()).hasSize(3);
        assertThat(reporte.getFilas().get(2).getPeriodo()).isEqualTo("2026-10");   // periodo mas reciente primero
        assertThat(reporte.getResumen().get("montoPendiente")).isEqualTo(bd("30"));
        assertThat(reporte.getResumen().get("montoPagado")).isEqualTo(bd("30"));
        assertThat(reporte.getResumen().get("montoAnulado")).isEqualTo(bd("15"));
        assertThat(reporte.getResumen().get("itemsAnulados")).isEqualTo(1);
    }

    @Test
    void cargos_rechazaPeriodoInvalido() {
        assertThatThrownBy(() -> servicio.reporteCargos(null, "2026-13", null))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("AAAA-MM");
    }


    @Test
    void lotes_describeElAlcanceYSumaSoloLosActivos() {
        when(iLoteEmisionService.listarTodos()).thenReturn(List.of(
                lote(1, "TODOS", null, null, EstadoLote.ACTIVO, 3, "90"),
                lote(2, "SECCION", "Bazar", null, EstadoLote.ANULADO, 2, "30"),
                lote(3, "SOCIO", null, "Ana Torres", EstadoLote.ACTIVO, 1, "10")));

        ReporteResponse<ReporteLoteFila> reporte = servicio.reporteLotes(null, null);

        assertThat(reporte.getFilas()).extracting(ReporteLoteFila::getAlcance)
                .containsExactly("Socio: Ana Torres", "Sección: Bazar", "Todos los puestos");
        assertThat(reporte.getResumen().get("lotesActivos")).isEqualTo(2);
        assertThat(reporte.getResumen().get("lotesAnulados")).isEqualTo(1);
        assertThat(reporte.getResumen().get("cargosCreados")).isEqualTo(4);
        assertThat(reporte.getResumen().get("montoEmitido")).isEqualTo(bd("100"));
    }

    private LoteEmisionResponse lote(int id, String alcance, String seccion, String socio,
                                     EstadoLote estado, int creados, String total) {
        return LoteEmisionResponse.builder().id(id).conceptoNombre("Mantenimiento").periodo("2026-11")
                .monto(bd("10")).montoTotal(bd(total)).alcance(alcance).seccion(seccion).socioNombre(socio)
                .creados(creados).omitidos(0).estado(estado).usuarioNombre("Tesorero")
                .createdAt(LocalDateTime.of(2026, 11, 1, 9, 0)).build();
    }


    private PagoResponse pago(int id, String numero, LocalDate fecha, MetodoPago metodo, EstadoPago estado, String total) {
        return PagoResponse.builder().id(id).numero(numero).fecha(fecha).metodo(metodo).estado(estado)
                .total(bd(total)).usuarioNombre("Tesorero").detalles(List.of(PagoDetalleResponse.builder().build()))
                .build();
    }

    @Test
    void caja_noCuentaLosRecibosAnuladosComoCobrado() {
        LocalDate dia = LocalDate.of(2026, 11, 2);
        when(iPagoService.listarTodos()).thenReturn(List.of(
                pago(1, "R-000002", dia, MetodoPago.YAPE, EstadoPago.EMITIDO, "45"),
                pago(2, "R-000001", dia, MetodoPago.EFECTIVO, EstadoPago.EMITIDO, "30"),
                pago(3, "R-000003", dia, MetodoPago.EFECTIVO, EstadoPago.ANULADO, "99")));

        ReporteResponse<ReporteCajaFila> reporte = servicio.reporteCaja(null, null, null);

        assertThat(reporte.getFilas()).extracting(ReporteCajaFila::getNumero)
                .containsExactly("R-000001", "R-000002", "R-000003");
        assertThat(reporte.getResumen().get("recibosEmitidos")).isEqualTo(2);
        assertThat(reporte.getResumen().get("recibosAnulados")).isEqualTo(1);
        assertThat(reporte.getResumen().get("totalCobrado")).isEqualTo(bd("75"));
        assertThat(reporte.getResumen().get("totalAnulado")).isEqualTo(bd("99"));
        assertThat(reporte.getResumen().get("efectivo")).isEqualTo(bd("30"));
        assertThat(reporte.getResumen().get("yape")).isEqualTo(bd("45"));
        assertThat(reporte.getResumen().get("plin")).isEqualTo(BigDecimal.ZERO);
    }

    @Test
    void caja_filtraPorRangoDeFechasInclusivo() {
        when(iPagoService.listarTodos()).thenReturn(List.of(
                pago(1, "R-000001", LocalDate.of(2026, 11, 1), MetodoPago.EFECTIVO, EstadoPago.EMITIDO, "10"),
                pago(2, "R-000002", LocalDate.of(2026, 11, 2), MetodoPago.EFECTIVO, EstadoPago.EMITIDO, "20"),
                pago(3, "R-000003", LocalDate.of(2026, 11, 3), MetodoPago.EFECTIVO, EstadoPago.EMITIDO, "30"),
                pago(4, "R-000004", LocalDate.of(2026, 11, 4), MetodoPago.EFECTIVO, EstadoPago.EMITIDO, "40")));

        ReporteResponse<ReporteCajaFila> reporte =
                servicio.reporteCaja(LocalDate.of(2026, 11, 2), LocalDate.of(2026, 11, 3), null);

        assertThat(reporte.getFilas()).hasSize(2);
        assertThat(reporte.getFiltros()).isEqualTo("Desde: 02/11/2026 · Hasta: 03/11/2026");
    }

    @Test
    void caja_rechazaRangoInvertido() {
        assertThatThrownBy(() -> servicio.reporteCaja(LocalDate.of(2026, 11, 5), LocalDate.of(2026, 11, 1), null))
                .isInstanceOf(ResponseStatusException.class);
    }
}
