package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.enums.EstadoLote;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import com.cibertec.proyectofinal1.enums.TipoDueno;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteService implements IReporteService {

    private static final ZoneId ZONA_PERU = ZoneId.of("America/Lima");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String PERIODO_REGEX = "^[0-9]{4}-(0[1-9]|1[0-2])$";
    private static final String DUENO_ASOCIACION = "Asociación";

    private final ISocioService iSocioService;
    private final IPuestoService iPuestoService;
    private final IConceptoCobroService iConceptoCobroService;
    private final ICargoService iCargoService;
    private final ILoteEmisionService iLoteEmisionService;
    private final IPagoService iPagoService;


    @Override
    public ReporteResponse<ReporteSocioFila> reporteSocios(Boolean activo, Boolean soloConDeuda) {
        boolean conDeuda = Boolean.TRUE.equals(soloConDeuda);

        List<ReporteSocioFila> filas = iSocioService.listarTodos().stream()
                .filter(s -> activo == null || Objects.equals(s.getActivo(), activo))
                .filter(s -> !conDeuda || nz(s.getDeudaPendiente()).signum() > 0)
                .sorted(Comparator.comparing((SocioResponse s) -> nz(s.getDeudaPendiente())).reversed()
                        .thenComparing(SocioResponse::getNombres, String.CASE_INSENSITIVE_ORDER))
                .map(s -> ReporteSocioFila.builder()
                        .documento(s.getDocumento())
                        .nombres(s.getNombres())
                        .telefono(s.getTelefono())
                        .estado(Boolean.TRUE.equals(s.getActivo()) ? "Activo" : "Inactivo")
                        .totalPuestos(s.getTotalPuestos() == null ? 0 : s.getTotalPuestos().intValue())
                        .deudaPendiente(nz(s.getDeudaPendiente()))
                        .build())
                .toList();

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("totalSocios", filas.size());
        resumen.put("sociosActivos", contar(filas, f -> "Activo".equals(f.getEstado())));
        resumen.put("totalPuestos", filas.stream().mapToInt(ReporteSocioFila::getTotalPuestos).sum());
        resumen.put("deudaTotal", sumar(filas, ReporteSocioFila::getDeudaPendiente));

        List<String> filtros = new ArrayList<>();
        if (activo != null) filtros.add("Estado: " + (activo ? "Activos" : "Inactivos"));
        if (conDeuda) filtros.add("Solo con deuda pendiente");

        return armar("Reporte de socios", filtros, filas, resumen);
    }


    @Override
    public ReporteResponse<ReportePuestoFila> reportePuestos(String seccion, TipoDueno tipoDueno, Boolean activo) {
        String textoSeccion = seccion == null ? "" : seccion.trim();
        String buscada = textoSeccion.toLowerCase();

        List<PuestoResponse> origen = iPuestoService.listarTodos().stream()
                .filter(p -> buscada.isEmpty() || p.getSeccion().toLowerCase().contains(buscada))
                .filter(p -> tipoDueno == null || p.getTipoDueno() == tipoDueno)
                .filter(p -> activo == null || Objects.equals(p.getActivo(), activo))
                .sorted(Comparator.comparing((PuestoResponse p) -> p.getSeccion(), String.CASE_INSENSITIVE_ORDER)
                        .thenComparing(PuestoResponse::getCodigo))
                .toList();

        List<ReportePuestoFila> filas = origen.stream()
                .map(p -> ReportePuestoFila.builder()
                        .seccion(p.getSeccion())
                        .codigo(p.getCodigo())
                        .tipoDueno(p.getTipoDueno() == TipoDueno.SOCIO ? "Socio" : DUENO_ASOCIACION)
                        .dueno(p.getSocioNombre() != null ? p.getSocioNombre() : DUENO_ASOCIACION)
                        .estado(Boolean.TRUE.equals(p.getActivo()) ? "Activo" : "Inactivo")
                        .deudaPendiente(nz(p.getDeudaPendiente()))
                        .build())
                .toList();

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("totalPuestos", filas.size());
        resumen.put("puestosActivos", contar(origen, p -> Boolean.TRUE.equals(p.getActivo())));
        resumen.put("puestosAsociacion", contar(origen, p -> p.getTipoDueno() == TipoDueno.ASOCIACION));
        resumen.put("deudaTotal", sumar(filas, ReportePuestoFila::getDeudaPendiente));

        List<String> filtros = new ArrayList<>();
        if (!textoSeccion.isEmpty()) filtros.add("Sección: " + textoSeccion);
        if (tipoDueno != null) filtros.add("Tipo de dueño: " + (tipoDueno == TipoDueno.SOCIO ? "Socio" : DUENO_ASOCIACION));
        if (activo != null) filtros.add("Estado: " + (activo ? "Activos" : "Inactivos"));

        return armar("Reporte de puestos", filtros, filas, resumen);
    }


    @Override
    public ReporteResponse<ReporteConceptoFila> reporteConceptos(Boolean activo) {
        // "Emitido" = todo cargo que no esta anulado
        Map<Integer, List<CargoResponse>> cargosPorConcepto = iCargoService.listar(null, null, null, null, null).stream()
                .filter(c -> c.getEstado() != EstadoCargo.ANULADO)
                .collect(Collectors.groupingBy(CargoResponse::getConceptoId));

        List<ReporteConceptoFila> filas = iConceptoCobroService.listarTodos().stream()
                .filter(c -> activo == null || Objects.equals(c.getActivo(), activo))
                .sorted(Comparator.comparing(ConceptoCobroResponse::getNombre, String.CASE_INSENSITIVE_ORDER))
                .map(c -> {
                    List<CargoResponse> cargos = cargosPorConcepto.getOrDefault(c.getId(), List.of());
                    return ReporteConceptoFila.builder()
                            .nombre(c.getNombre())
                            .descripcion(c.getDescripcion())
                            .montoSugerido(nz(c.getMontoSugerido()))
                            .estado(Boolean.TRUE.equals(c.getActivo()) ? "Activo" : "Inactivo")
                            .cargosEmitidos(cargos.size())
                            .totalEmitido(sumar(cargos, CargoResponse::getMonto))
                            .totalCobrado(sumarPorEstado(cargos, EstadoCargo.PAGADO))
                            .totalPendiente(sumarPorEstado(cargos, EstadoCargo.PENDIENTE))
                            .build();
                })
                .toList();

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("totalConceptos", filas.size());
        resumen.put("conceptosActivos", contar(filas, f -> "Activo".equals(f.getEstado())));
        resumen.put("totalEmitido", sumar(filas, ReporteConceptoFila::getTotalEmitido));
        resumen.put("totalCobrado", sumar(filas, ReporteConceptoFila::getTotalCobrado));
        resumen.put("totalPendiente", sumar(filas, ReporteConceptoFila::getTotalPendiente));

        List<String> filtros = new ArrayList<>();
        if (activo != null) filtros.add("Estado: " + (activo ? "Activos" : "Inactivos"));

        return armar("Reporte de conceptos de cobro", filtros, filas, resumen);
    }


    @Override
    public ReporteResponse<ReporteCargoFila> reporteCargos(EstadoCargo estado, String periodo, Integer conceptoId) {
        String per = normalizarPeriodo(periodo);

        // Si piden un concepto que no existe, buscarPorId responde 404
        String nombreConcepto = conceptoId == null ? null : iConceptoCobroService.buscarPorId(conceptoId).getNombre();

        List<CargoResponse> origen = iCargoService.listar(estado, per, null, null, conceptoId).stream()
                .sorted(Comparator.comparing(CargoResponse::getPeriodo, Comparator.<String>reverseOrder())
                        .thenComparing(CargoResponse::getPuestoCodigo)
                        .thenComparing(CargoResponse::getConceptoNombre))
                .toList();

        List<ReporteCargoFila> filas = origen.stream()
                .map(c -> ReporteCargoFila.builder()
                        .id(c.getId())
                        .puesto(c.getPuestoCodigo())
                        .dueno(c.getDuenoNombre())
                        .concepto(c.getConceptoNombre())
                        .periodo(c.getPeriodo())
                        .fechaEmision(c.getFechaEmision() == null ? "" : c.getFechaEmision().format(FORMATO_FECHA))
                        .estado(capitalizar(c.getEstado()))
                        .monto(nz(c.getMonto()))
                        .build())
                .toList();

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("totalCargos", filas.size());
        resumen.put("montoPendiente", sumarPorEstado(origen, EstadoCargo.PENDIENTE));
        resumen.put("montoPagado", sumarPorEstado(origen, EstadoCargo.PAGADO));
        resumen.put("montoAnulado", sumarPorEstado(origen, EstadoCargo.ANULADO));
        resumen.put("itemsPendientes", contar(origen, c -> c.getEstado() == EstadoCargo.PENDIENTE));
        resumen.put("itemsPagados", contar(origen, c -> c.getEstado() == EstadoCargo.PAGADO));
        resumen.put("itemsAnulados", contar(origen, c -> c.getEstado() == EstadoCargo.ANULADO));

        List<String> filtros = new ArrayList<>();
        if (estado != null) filtros.add("Estado: " + capitalizar(estado));
        if (per != null) filtros.add("Periodo: " + per);
        if (nombreConcepto != null) filtros.add("Concepto: " + nombreConcepto);

        return armar("Reporte de cargos", filtros, filas, resumen);
    }


    @Override
    public ReporteResponse<ReporteLoteFila> reporteLotes(String periodo, EstadoLote estado) {
        String per = normalizarPeriodo(periodo);

        List<LoteEmisionResponse> origen = iLoteEmisionService.listarTodos().stream()
                .filter(l -> per == null || per.equals(l.getPeriodo()))
                .filter(l -> estado == null || l.getEstado() == estado)
                .sorted(Comparator.comparing(LoteEmisionResponse::getId).reversed())
                .toList();

        List<ReporteLoteFila> filas = origen.stream()
                .map(l -> ReporteLoteFila.builder()
                        .id(l.getId())
                        .concepto(l.getConceptoNombre())
                        .periodo(l.getPeriodo())
                        .alcance(describirAlcance(l))
                        .monto(nz(l.getMonto()))
                        .creados(l.getCreados())
                        .omitidos(l.getOmitidos())
                        .montoTotal(nz(l.getMontoTotal()))
                        .estado(capitalizar(l.getEstado()))
                        .usuario(l.getUsuarioNombre())
                        .fecha(l.getCreatedAt() == null ? "" : l.getCreatedAt().format(FORMATO_FECHA))
                        .build())
                .toList();

        List<LoteEmisionResponse> activos = origen.stream()
                .filter(l -> l.getEstado() == EstadoLote.ACTIVO)
                .toList();

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("totalLotes", filas.size());
        resumen.put("lotesActivos", activos.size());
        resumen.put("lotesAnulados", filas.size() - activos.size());
        resumen.put("cargosCreados", activos.stream().mapToInt(LoteEmisionResponse::getCreados).sum());
        resumen.put("montoEmitido", sumar(activos, LoteEmisionResponse::getMontoTotal));

        List<String> filtros = new ArrayList<>();
        if (per != null) filtros.add("Periodo: " + per);
        if (estado != null) filtros.add("Estado: " + capitalizar(estado));

        return armar("Reporte de lotes de emisión", filtros, filas, resumen);
    }


    @Override
    public ReporteResponse<ReporteCajaFila> reporteCaja(LocalDate desde, LocalDate hasta, MetodoPago metodo) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }

        List<PagoResponse> origen = iPagoService.listarTodos().stream()
                .filter(p -> desde == null || !p.getFecha().isBefore(desde))
                .filter(p -> hasta == null || !p.getFecha().isAfter(hasta))
                .filter(p -> metodo == null || p.getMetodo() == metodo)
                .sorted(Comparator.comparing(PagoResponse::getFecha)
                        .thenComparing(PagoResponse::getNumero,
                                Comparator.nullsLast(Comparator.<String>naturalOrder())))
                .toList();

        List<ReporteCajaFila> filas = origen.stream()
                .map(p -> ReporteCajaFila.builder()
                        .numero(p.getNumero())
                        .fecha(p.getFecha().format(FORMATO_FECHA))
                        .metodo(capitalizar(p.getMetodo()))
                        .items(p.getDetalles() == null ? 0 : p.getDetalles().size())
                        .usuario(p.getUsuarioNombre())
                        .estado(capitalizar(p.getEstado()))
                        .total(nz(p.getTotal()))
                        .build())
                .toList();

        List<PagoResponse> emitidos = origen.stream()
                .filter(p -> p.getEstado() == EstadoPago.EMITIDO)
                .toList();

        Map<String, Object> resumen = new LinkedHashMap<>();
        resumen.put("recibosEmitidos", emitidos.size());
        resumen.put("recibosAnulados", origen.size() - emitidos.size());
        resumen.put("totalCobrado", sumar(emitidos, PagoResponse::getTotal));
        resumen.put("totalAnulado", sumar(
                origen.stream().filter(p -> p.getEstado() == EstadoPago.ANULADO).toList(),
                PagoResponse::getTotal));
        resumen.put("efectivo", totalPorMetodo(emitidos, MetodoPago.EFECTIVO));
        resumen.put("yape", totalPorMetodo(emitidos, MetodoPago.YAPE));
        resumen.put("plin", totalPorMetodo(emitidos, MetodoPago.PLIN));
        resumen.put("transferencia", totalPorMetodo(emitidos, MetodoPago.TRANSFERENCIA));

        List<String> filtros = new ArrayList<>();
        if (desde != null) filtros.add("Desde: " + desde.format(FORMATO_FECHA));
        if (hasta != null) filtros.add("Hasta: " + hasta.format(FORMATO_FECHA));
        if (metodo != null) filtros.add("Método: " + capitalizar(metodo));

        return armar("Reporte de caja", filtros, filas, resumen);
    }


    private <T> ReporteResponse<T> armar(String titulo, List<String> filtros, List<T> filas,
                                         Map<String, Object> resumen) {
        return ReporteResponse.<T>builder()
                .titulo(titulo)
                .filtros(filtros.isEmpty() ? "ninguno (todos los registros)" : String.join(" · ", filtros))
                .generadoEn(LocalDateTime.now(ZONA_PERU).format(FORMATO_FECHA_HORA))
                .resumen(resumen)
                .filas(filas)
                .build();
    }

    private String normalizarPeriodo(String periodo) {
        if (periodo == null || periodo.isBlank()) {
            return null;
        }
        String limpio = periodo.trim();
        if (!limpio.matches(PERIODO_REGEX)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El periodo debe tener el formato AAAA-MM (ejemplo: 2026-11)");
        }
        return limpio;
    }

    private String describirAlcance(LoteEmisionResponse lote) {
        String alcance = lote.getAlcance() == null ? "" : lote.getAlcance();
        return switch (alcance) {
            case "SECCION" -> "Sección: " + lote.getSeccion();
            case "SOCIO" -> "Socio: " + lote.getSocioNombre();
            default -> "Todos los puestos";
        };
    }

    private BigDecimal totalPorMetodo(List<PagoResponse> pagos, MetodoPago metodo) {
        return pagos.stream()
                .filter(p -> p.getMetodo() == metodo)
                .map(p -> nz(p.getTotal()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal sumarPorEstado(List<CargoResponse> cargos, EstadoCargo estado) {
        return cargos.stream()
                .filter(c -> c.getEstado() == estado)
                .map(c -> nz(c.getMonto()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private <T> BigDecimal sumar(List<T> lista, Function<T, BigDecimal> monto) {
        return lista.stream()
                .map(item -> nz(monto.apply(item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private <T> int contar(List<T> lista, Predicate<T> condicion) {
        return (int) lista.stream().filter(condicion).count();
    }

    private BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private String capitalizar(Enum<?> valor) {
        String nombre = valor.name();
        return nombre.charAt(0) + nombre.substring(1).toLowerCase();
    }
}
