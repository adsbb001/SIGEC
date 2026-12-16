package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReporteServiceTest {

    @Mock private ISocioService iSocioService;
    @Mock private ICargoService iCargoService;
    @Mock private IPagoService iPagoService;

    private ReporteService servicio;

    @BeforeEach
    void setUp() {
        servicio = new ReporteService(iSocioService, iCargoService, iPagoService);
    }

    private static BigDecimal bd(String valor) {
        return new BigDecimal(valor);
    }

    private static PagoDetalleResponse detalle(int cargoId, Integer socioId, String socio, String doc,
                                               String concepto, String periodo, String monto) {
        return PagoDetalleResponse.builder()
                .cargoId(cargoId).puestoCodigo("P-" + cargoId)
                .socioId(socioId).socioNombre(socio).socioDocumento(doc)
                .conceptoNombre(concepto).periodo(periodo).monto(bd(monto)).build();
    }

    private static PagoResponse pago(int id, LocalDate fecha, MetodoPago metodo, EstadoPago estado,
                                     String total, PagoDetalleResponse... detalles) {
        return PagoResponse.builder()
                .id(id).numero(String.format("R-%06d", id)).fecha(fecha).metodo(metodo)
                .estado(estado).total(bd(total)).usuarioNombre("Tesorero")
                .createdAt(LocalDateTime.of(fecha, java.time.LocalTime.of(10, 30)))
                .detalles(List.of(detalles)).build();
    }

    private static CargoResponse cargo(int id, Integer socioId, String concepto, String seccion,
                                       String periodo, EstadoCargo estado, String monto) {
        return CargoResponse.builder()
                .id(id).puestoCodigo("P-" + id).puestoSeccion(seccion).socioId(socioId)
                .conceptoNombre(concepto).periodo(periodo).estado(estado).monto(bd(monto)).build();
    }

    private List<PagoResponse> pagosDemo() {
        return List.of(
                pago(1, LocalDate.of(2026, 10, 5), MetodoPago.EFECTIVO, EstadoPago.EMITIDO, "100.00",
                        detalle(1, 1, "Ana Torres", "11111111", "Agua", "2026-10", "40.00"),
                        detalle(2, 1, "Ana Torres", "11111111", "Mantenimiento", "2026-10", "60.00")),
                pago(2, LocalDate.of(2026, 11, 3), MetodoPago.YAPE, EstadoPago.EMITIDO, "50.00",
                        detalle(3, 2, "Beto Cruz", "22222222", "Agua", "2026-11", "50.00")),
                pago(3, LocalDate.of(2026, 11, 9), MetodoPago.EFECTIVO, EstadoPago.EMITIDO, "30.00",
                        detalle(4, 2, "Beto Cruz", "22222222", "Mantenimiento", "2026-11", "30.00")),
                pago(4, LocalDate.of(2026, 11, 10), MetodoPago.PLIN, EstadoPago.ANULADO, "70.00",
                        detalle(5, 1, "Ana Torres", "11111111", "Agua", "2026-11", "70.00")));
    }


    // ---- Estado de cuenta

    @Test
    void estadoCuenta_calculaGeneradoPagadoYPendiente() {
        when(iSocioService.buscarPorId(1)).thenReturn(SocioResponse.builder()
                .id(1).documento("11111111").nombres("Ana Torres").telefono("999").activo(true).build());
        when(iCargoService.listar(null, null, null, 1, null)).thenReturn(List.of(
                cargo(1, 1, "Agua", "Abarrotes", "2026-10", EstadoCargo.PAGADO, "40.00"),
                cargo(2, 1, "Mantenimiento", "Abarrotes", "2026-11", EstadoCargo.PENDIENTE, "60.00"),
                cargo(3, 1, "Agua", "Abarrotes", "2026-11", EstadoCargo.ANULADO, "25.00")));
        when(iPagoService.listarPorSocio(1)).thenReturn(List.of(pagosDemo().get(0)));

        EstadoCuentaResponse r = servicio.estadoCuenta(1);

        assertThat(r.getSocio().getNombres()).isEqualTo("Ana Torres");
        assertThat(r.getTotalPagado()).isEqualByComparingTo("40.00");
        assertThat(r.getTotalPendiente()).isEqualByComparingTo("60.00");
        assertThat(r.getTotalGenerado()).isEqualByComparingTo("100.00");
        assertThat(r.getTotalAnulado()).isEqualByComparingTo("25.00");
        // Los cargos salen del mas reciente al mas antiguo
        assertThat(r.getCargos()).extracting(EstadoCuentaResponse.CargoFila::getPeriodo)
                .containsExactly("2026-11", "2026-11", "2026-10");
        assertThat(r.getRecibos()).hasSize(1);
        assertThat(r.getRecibos().get(0).getNumero()).isEqualTo("R-000001");
        assertThat(r.getRecibos().get(0).getTotal()).isEqualByComparingTo("100.00");
    }


    // ---- Recibos

    @Test
    void listarRecibos_buscaPorSocioYFiltraPorEstado() {
        when(iPagoService.listarTodos()).thenReturn(pagosDemo());

        List<ReciboResumenResponse> porNombre = servicio.listarRecibos(null, null, null, null, "beto");
        List<ReciboResumenResponse> anulados = servicio.listarRecibos(null, null, null, EstadoPago.ANULADO, null);
        List<ReciboResumenResponse> porDocumento = servicio.listarRecibos(null, null, null, null, "11111111");

        assertThat(porNombre).extracting(ReciboResumenResponse::getNumero).containsExactly("R-000003", "R-000002");
        assertThat(anulados).extracting(ReciboResumenResponse::getNumero).containsExactly("R-000004");
        assertThat(porDocumento).hasSize(2);
        assertThat(porNombre.get(0).getSocio()).isEqualTo("Beto Cruz");
    }

    @Test
    void listarRecibos_filtraPorRangoYMetodo() {
        when(iPagoService.listarTodos()).thenReturn(pagosDemo());

        List<ReciboResumenResponse> r = servicio.listarRecibos(
                LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), MetodoPago.EFECTIVO, null, null);

        assertThat(r).extracting(ReciboResumenResponse::getNumero).containsExactly("R-000003");
    }

    @Test
    void listarRecibos_rechazaRangoInvertido() {
        assertThatThrownBy(() -> servicio.listarRecibos(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 11, 1), null, null, null))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void obtenerRecibo_armaElDocumentoConSocioYLineas() {
        when(iPagoService.buscarPorId(1)).thenReturn(pagosDemo().get(0));

        ReciboResponse r = servicio.obtenerRecibo(1);

        assertThat(r.getNumero()).isEqualTo("R-000001");
        assertThat(r.getTotal()).isEqualByComparingTo("100.00");
        assertThat(r.getEstado()).isEqualTo(EstadoPago.EMITIDO);
        assertThat(r.getCajero()).isEqualTo("Tesorero");
        assertThat(r.getSocios()).hasSize(1);            // el mismo socio en dos lineas cuenta una vez
        assertThat(r.getSocios().get(0).getDocumento()).isEqualTo("11111111");
        assertThat(r.getLineas()).extracting(ReciboResponse.Linea::getConcepto)
                .containsExactly("Agua", "Mantenimiento");
    }


    // ---- Recaudacion

    @Test
    void recaudacionPorMetodo_ignoraAnuladosYMuestraTodosLosMetodos() {
        when(iPagoService.listarTodos()).thenReturn(pagosDemo());

        RecaudacionResponse r = servicio.recaudacionPorMetodo(null, null);

        assertThat(r.getTotalRecaudado()).isEqualByComparingTo("180.00");
        assertThat(r.getRecibos()).isEqualTo(3);
        assertThat(r.getRecibosAnulados()).isEqualTo(1);
        assertThat(r.getPromedioPorRecibo()).isEqualByComparingTo("60.00");
        assertThat(r.getFilas()).hasSize(4);
        assertThat(r.getFilas().get(0).getClave()).isEqualTo("EFECTIVO");
        assertThat(r.getFilas().get(0).getMonto()).isEqualByComparingTo("130.00");
        assertThat(r.getFilas().get(0).getPorcentaje()).isEqualByComparingTo("72.2");
        assertThat(r.getFilas()).filteredOn(f -> f.getClave().equals("TRANSFERENCIA"))
                .singleElement().satisfies(f -> assertThat(f.getMonto()).isEqualByComparingTo("0"));
    }

    @Test
    void recaudacionPorPeriodo_agrupaPorMesEnOrdenCronologico() {
        when(iPagoService.listarTodos()).thenReturn(pagosDemo());

        RecaudacionResponse r = servicio.recaudacionPorPeriodo(null, null);

        assertThat(r.getFilas()).extracting(RecaudacionResponse.Fila::getClave)
                .containsExactly("2026-10", "2026-11");
        assertThat(r.getFilas().get(0).getMonto()).isEqualByComparingTo("100.00");
        assertThat(r.getFilas().get(1).getMonto()).isEqualByComparingTo("80.00");
        assertThat(r.getFilas().get(1).getCantidad()).isEqualTo(2);
    }

    @Test
    void recaudacionPorConcepto_sumaLasLineasDeLosRecibosEmitidos() {
        when(iPagoService.listarTodos()).thenReturn(pagosDemo());

        RecaudacionResponse r = servicio.recaudacionPorConcepto(LocalDate.of(2026, 11, 1), null);

        // En noviembre solo hay emitidos R-000002 (Agua 50) y R-000003 (Mantenimiento 30)
        assertThat(r.getFilas()).extracting(RecaudacionResponse.Fila::getEtiqueta)
                .containsExactly("Agua", "Mantenimiento");
        assertThat(r.getFilas().get(0).getMonto()).isEqualByComparingTo("50.00");
        assertThat(r.getItems()).isEqualTo(2);
    }

    @Test
    void recaudacion_sinRecibosDevuelveCeros() {
        when(iPagoService.listarTodos()).thenReturn(List.of());

        RecaudacionResponse r = servicio.recaudacionPorMetodo(null, null);

        assertThat(r.getTotalRecaudado()).isEqualByComparingTo("0");
        assertThat(r.getPromedioPorRecibo()).isEqualByComparingTo("0");
        assertThat(r.getFilas()).allSatisfy(f -> assertThat(f.getPorcentaje()).isEqualByComparingTo("0"));
    }


    // ---- Morosidad

    @Test
    void morosidad_separaVencidoDeVigenteYClasificaPorAntiguedad() {
        YearMonth actual = YearMonth.now(ZoneId.of("America/Lima"));
        String hace1 = actual.minusMonths(1).toString();
        String hace2 = actual.minusMonths(2).toString();
        String hace6 = actual.minusMonths(6).toString();

        when(iCargoService.listar(null, null, null, null, null)).thenReturn(List.of(
                cargo(1, 1, "Agua", "Abarrotes", hace1, EstadoCargo.PENDIENTE, "40.00"),
                cargo(2, 1, "Mantenimiento", "Abarrotes", hace2, EstadoCargo.PENDIENTE, "60.00"),
                cargo(3, 2, "Agua", "Carnes", hace6, EstadoCargo.PENDIENTE, "120.00"),
                cargo(4, 2, "Agua", "Carnes", hace1, EstadoCargo.PAGADO, "100.00"),
                cargo(5, 3, "Agua", "Carnes", actual.toString(), EstadoCargo.PENDIENTE, "20.00"),
                cargo(6, 3, "Agua", "Carnes", hace1, EstadoCargo.ANULADO, "999.00"),
                cargo(7, null, "Agua", "Carnes", hace1, EstadoCargo.PENDIENTE, "888.00")));
        when(iSocioService.listarTodos()).thenReturn(List.of(
                SocioResponse.builder().id(1).activo(true).build(),
                SocioResponse.builder().id(2).activo(true).build(),
                SocioResponse.builder().id(3).activo(true).build(),
                SocioResponse.builder().id(4).activo(false).build()));

        MorosidadResponse r = servicio.morosidad();

        assertThat(r.getDeudaVencida()).isEqualByComparingTo("220.00");
        assertThat(r.getDeudaVigente()).isEqualByComparingTo("20.00");
        assertThat(r.getCargosVencidos()).isEqualTo(3);
        assertThat(r.getSociosMorosos()).isEqualTo(2);
        assertThat(r.getSociosActivos()).isEqualTo(3);
        // vencido 220 sobre emitido vencido 320 (40 + 60 + 120 + 100 pagado) = 68,75 %
        assertThat(r.getTasaMorosidad()).isEqualByComparingTo("68.8");
        assertThat(r.getPorAntiguedad()).extracting(MorosidadResponse.Fila::getEtiqueta)
                .containsExactly("1 mes de atraso", "2 meses de atraso", "3 meses de atraso", "4 meses o más");
        assertThat(r.getPorAntiguedad().get(0).getMonto()).isEqualByComparingTo("40.00");
        assertThat(r.getPorAntiguedad().get(3).getMonto()).isEqualByComparingTo("120.00");
        assertThat(r.getPorConcepto().get(0).getEtiqueta()).isEqualTo("Agua");
        assertThat(r.getPorSeccion()).extracting(MorosidadResponse.Fila::getEtiqueta)
                .containsExactly("Carnes", "Abarrotes");
    }
}
