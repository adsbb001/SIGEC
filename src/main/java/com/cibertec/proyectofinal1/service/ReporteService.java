package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Reportes de SIGEC. No repite lo que ya muestran Lotes, Caja y Cargos:
 * aqui solo hay consulta por socio, recibo individual y resumenes agregados.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReporteService implements IReporteService {

    private static final ZoneId ZONA_PERU = ZoneId.of("America/Lima");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);
    private static final String SIN_SECCION = "Sin sección";

    private final ISocioService iSocioService;
    private final ICargoService iCargoService;
    private final IPagoService iPagoService;


    // ---------------------------------------------------------------- Estado de cuenta

    @Override
    public EstadoCuentaResponse estadoCuenta(Integer socioId) {
        // Si el socio no existe, buscarPorId responde 404
        SocioResponse socio = iSocioService.buscarPorId(socioId);

        List<CargoResponse> origen = iCargoService.listar(null, null, null, socioId, null).stream()
                .sorted(Comparator.comparing(CargoResponse::getPeriodo, Comparator.<String>reverseOrder())
                        .thenComparing(CargoResponse::getConceptoNombre))
                .toList();

        List<EstadoCuentaResponse.CargoFila> cargos = origen.stream()
                .map(c -> EstadoCuentaResponse.CargoFila.builder()
                        .periodo(c.getPeriodo())
                        .concepto(c.getConceptoNombre())
                        .puesto(c.getPuestoCodigo())
                        .estado(c.getEstado())
                        .monto(nz(c.getMonto()))
                        .build())
                .toList();

        // Del recibo solo cuenta lo que corresponde a este socio (casi siempre es el total completo)
        List<EstadoCuentaResponse.ReciboFila> recibos = iPagoService.listarPorSocio(socioId).stream()
                .map(p -> EstadoCuentaResponse.ReciboFila.builder()
                        .id(p.getId())
                        .numero(p.getNumero())
                        .fecha(p.getFecha())
                        .metodo(p.getMetodo())
                        .estado(p.getEstado())
                        .total(sumar(detallesDelSocio(p, socioId), PagoDetalleResponse::getMonto))
                        .build())
                .sorted(Comparator.comparing(EstadoCuentaResponse.ReciboFila::getFecha).reversed()
                        .thenComparing(EstadoCuentaResponse.ReciboFila::getId, Comparator.reverseOrder()))
                .toList();

        BigDecimal pendiente = sumarPorEstado(origen, EstadoCargo.PENDIENTE);
        BigDecimal pagado = sumarPorEstado(origen, EstadoCargo.PAGADO);

        return EstadoCuentaResponse.builder()
                .socio(EstadoCuentaResponse.SocioDatos.builder()
                        .id(socio.getId())
                        .documento(socio.getDocumento())
                        .nombres(socio.getNombres())
                        .telefono(socio.getTelefono())
                        .activo(socio.getActivo())
                        .build())
                .generadoEn(ahora())
                .totalGenerado(pendiente.add(pagado))
                .totalPagado(pagado)
                .totalPendiente(pendiente)
                .totalAnulado(sumarPorEstado(origen, EstadoCargo.ANULADO))
                .cargos(cargos)
                .recibos(recibos)
                .build();
    }

    private List<PagoDetalleResponse> detallesDelSocio(PagoResponse pago, Integer socioId) {
        return pago.getDetalles().stream()
                .filter(d -> Objects.equals(d.getSocioId(), socioId))
                .toList();
    }


    // ---------------------------------------------------------------- Recibos

    @Override
    public List<ReciboResumenResponse> listarRecibos(LocalDate desde, LocalDate hasta, MetodoPago metodo,
                                                     EstadoPago estado, String busqueda) {
        validarRango(desde, hasta);
        String texto = busqueda == null ? "" : busqueda.trim().toLowerCase();

        return iPagoService.listarTodos().stream()
                .filter(p -> desde == null || !p.getFecha().isBefore(desde))
                .filter(p -> hasta == null || !p.getFecha().isAfter(hasta))
                .filter(p -> metodo == null || p.getMetodo() == metodo)
                .filter(p -> estado == null || p.getEstado() == estado)
                .filter(p -> texto.isEmpty() || coincide(p, texto))
                .sorted(Comparator.comparing(PagoResponse::getFecha).reversed()
                        .thenComparing(PagoResponse::getId, Comparator.reverseOrder()))
                .map(p -> ReciboResumenResponse.builder()
                        .id(p.getId())
                        .numero(p.getNumero())
                        .fecha(p.getFecha())
                        .socio(nombresDeSocios(p))
                        .metodo(p.getMetodo())
                        .estado(p.getEstado())
                        .total(nz(p.getTotal()))
                        .build())
                .toList();
    }

    @Override
    public ReciboResponse obtenerRecibo(Integer pagoId) {
        // Si el recibo no existe, buscarPorId responde 404
        PagoResponse pago = iPagoService.buscarPorId(pagoId);

        Map<Integer, ReciboResponse.SocioDatos> socios = new LinkedHashMap<>();
        for (PagoDetalleResponse d : pago.getDetalles()) {
            if (d.getSocioId() != null) {
                socios.putIfAbsent(d.getSocioId(), ReciboResponse.SocioDatos.builder()
                        .documento(d.getSocioDocumento())
                        .nombres(d.getSocioNombre())
                        .build());
            }
        }

        List<ReciboResponse.Linea> lineas = pago.getDetalles().stream()
                .map(d -> ReciboResponse.Linea.builder()
                        .concepto(d.getConceptoNombre())
                        .puesto(d.getPuestoCodigo())
                        .periodo(d.getPeriodo())
                        .monto(nz(d.getMonto()))
                        .build())
                .toList();

        return ReciboResponse.builder()
                .id(pago.getId())
                .numero(pago.getNumero())
                .fecha(pago.getFecha())
                .emitidoEn(pago.getCreatedAt() == null ? null : pago.getCreatedAt().format(FORMATO_FECHA_HORA))
                .cajero(pago.getUsuarioNombre())
                .metodo(pago.getMetodo())
                .estado(pago.getEstado())
                .total(nz(pago.getTotal()))
                .anuladoEn(pago.getAnuladoAt() == null ? null : pago.getAnuladoAt().format(FORMATO_FECHA_HORA))
                .motivoAnulacion(pago.getMotivoAnulacion())
                .socios(new ArrayList<>(socios.values()))
                .lineas(lineas)
                .build();
    }

    private boolean coincide(PagoResponse pago, String texto) {
        if (pago.getNumero() != null && pago.getNumero().toLowerCase().contains(texto)) {
            return true;
        }
        return pago.getDetalles().stream().anyMatch(d ->
                (d.getSocioNombre() != null && d.getSocioNombre().toLowerCase().contains(texto))
                        || (d.getSocioDocumento() != null && d.getSocioDocumento().contains(texto)));
    }

    private String nombresDeSocios(PagoResponse pago) {
        List<String> nombres = pago.getDetalles().stream()
                .map(PagoDetalleResponse::getSocioNombre)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        return nombres.isEmpty() ? "Asociación" : String.join(", ", nombres);
    }


    // ---------------------------------------------------------------- Recaudacion

    @Override
    public RecaudacionResponse recaudacionPorPeriodo(LocalDate desde, LocalDate hasta) {
        List<PagoResponse> emitidos = pagosEmitidos(desde, hasta);

        Map<String, List<PagoResponse>> porMes = emitidos.stream()
                .collect(Collectors.groupingBy(p -> YearMonth.from(p.getFecha()).toString()));

        BigDecimal total = sumar(emitidos, PagoResponse::getTotal);
        List<RecaudacionResponse.Fila> filas = porMes.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> fila(e.getKey(), e.getKey(), e.getValue().size(),
                        sumar(e.getValue(), PagoResponse::getTotal), total))
                .toList();

        return armarRecaudacion(desde, hasta, emitidos, filas);
    }

    @Override
    public RecaudacionResponse recaudacionPorMetodo(LocalDate desde, LocalDate hasta) {
        List<PagoResponse> emitidos = pagosEmitidos(desde, hasta);

        BigDecimal total = sumar(emitidos, PagoResponse::getTotal);
        List<RecaudacionResponse.Fila> filas = new ArrayList<>();
        for (MetodoPago metodo : MetodoPago.values()) {
            List<PagoResponse> delMetodo = emitidos.stream().filter(p -> p.getMetodo() == metodo).toList();
            filas.add(fila(metodo.name(), capitalizar(metodo), delMetodo.size(),
                    sumar(delMetodo, PagoResponse::getTotal), total));
        }
        // El metodo que mas recauda va primero
        filas.sort(Comparator.comparing(RecaudacionResponse.Fila::getMonto).reversed());

        return armarRecaudacion(desde, hasta, emitidos, filas);
    }

    @Override
    public RecaudacionResponse recaudacionPorConcepto(LocalDate desde, LocalDate hasta) {
        List<PagoResponse> emitidos = pagosEmitidos(desde, hasta);

        Map<String, List<PagoDetalleResponse>> porConcepto = emitidos.stream()
                .flatMap(p -> p.getDetalles().stream())
                .collect(Collectors.groupingBy(PagoDetalleResponse::getConceptoNombre));

        BigDecimal total = sumar(emitidos, PagoResponse::getTotal);
        List<RecaudacionResponse.Fila> filas = porConcepto.entrySet().stream()
                .map(e -> fila(e.getKey(), e.getKey(), e.getValue().size(),
                        sumar(e.getValue(), PagoDetalleResponse::getMonto), total))
                .sorted(Comparator.comparing(RecaudacionResponse.Fila::getMonto).reversed()
                        .thenComparing(RecaudacionResponse.Fila::getEtiqueta, String.CASE_INSENSITIVE_ORDER))
                .toList();

        return armarRecaudacion(desde, hasta, emitidos, filas);
    }

    private List<PagoResponse> pagosEmitidos(LocalDate desde, LocalDate hasta) {
        validarRango(desde, hasta);
        return iPagoService.listarTodos().stream()
                .filter(p -> p.getEstado() == EstadoPago.EMITIDO)
                .filter(p -> desde == null || !p.getFecha().isBefore(desde))
                .filter(p -> hasta == null || !p.getFecha().isAfter(hasta))
                .toList();
    }

    private RecaudacionResponse armarRecaudacion(LocalDate desde, LocalDate hasta, List<PagoResponse> emitidos,
                                                 List<RecaudacionResponse.Fila> filas) {
        BigDecimal total = sumar(emitidos, PagoResponse::getTotal);
        BigDecimal promedio = emitidos.isEmpty()
                ? BigDecimal.ZERO
                : total.divide(BigDecimal.valueOf(emitidos.size()), 2, RoundingMode.HALF_UP);

        // Anulados del mismo rango, solo como dato de contexto
        int anulados = (int) iPagoService.listarTodos().stream()
                .filter(p -> p.getEstado() == EstadoPago.ANULADO)
                .filter(p -> desde == null || !p.getFecha().isBefore(desde))
                .filter(p -> hasta == null || !p.getFecha().isAfter(hasta))
                .count();

        List<String> filtros = new ArrayList<>();
        if (desde != null) filtros.add("Desde: " + desde.format(FORMATO_FECHA));
        if (hasta != null) filtros.add("Hasta: " + hasta.format(FORMATO_FECHA));

        return RecaudacionResponse.builder()
                .filtros(filtros.isEmpty() ? "ninguno (todos los recibos)" : String.join(" · ", filtros))
                .generadoEn(ahora())
                .totalRecaudado(total)
                .recibos(emitidos.size())
                .items(emitidos.stream().mapToInt(p -> p.getDetalles().size()).sum())
                .promedioPorRecibo(promedio)
                .recibosAnulados(anulados)
                .filas(filas)
                .build();
    }

    private RecaudacionResponse.Fila fila(String clave, String etiqueta, int cantidad,
                                          BigDecimal monto, BigDecimal total) {
        return RecaudacionResponse.Fila.builder()
                .clave(clave)
                .etiqueta(etiqueta)
                .cantidad(cantidad)
                .monto(monto)
                .porcentaje(porcentaje(monto, total))
                .build();
    }


    // ---------------------------------------------------------------- Morosidad

    @Override
    public MorosidadResponse morosidad() {
        YearMonth actual = YearMonth.now(ZONA_PERU);

        // Solo cargos de puestos de socios, sin anulados
        List<CargoResponse> cargos = iCargoService.listar(null, null, null, null, null).stream()
                .filter(c -> c.getSocioId() != null)
                .filter(c -> c.getEstado() != EstadoCargo.ANULADO)
                .toList();

        List<CargoResponse> vencidos = cargos.stream()
                .filter(c -> c.getEstado() == EstadoCargo.PENDIENTE)
                .filter(c -> YearMonth.parse(c.getPeriodo()).isBefore(actual))
                .toList();
        BigDecimal deudaVencida = sumar(vencidos, CargoResponse::getMonto);

        BigDecimal deudaVigente = sumar(cargos.stream()
                .filter(c -> c.getEstado() == EstadoCargo.PENDIENTE)
                .filter(c -> !YearMonth.parse(c.getPeriodo()).isBefore(actual))
                .toList(), CargoResponse::getMonto);

        // Tasa = lo vencido sobre todo lo emitido en periodos vencidos (pendiente + pagado)
        BigDecimal emitidoVencido = sumar(cargos.stream()
                .filter(c -> YearMonth.parse(c.getPeriodo()).isBefore(actual))
                .toList(), CargoResponse::getMonto);

        int sociosActivos = (int) iSocioService.listarTodos().stream()
                .filter(s -> Boolean.TRUE.equals(s.getActivo()))
                .count();

        // Antiguedad: 1, 2, 3 y 4 o mas meses de atraso
        Map<Integer, List<CargoResponse>> porAtraso = vencidos.stream()
                .collect(Collectors.groupingBy(c ->
                        (int) Math.min(4, ChronoUnit.MONTHS.between(YearMonth.parse(c.getPeriodo()), actual))));
        String[] etiquetasAtraso = {"1 mes de atraso", "2 meses de atraso", "3 meses de atraso", "4 meses o más"};
        List<MorosidadResponse.Fila> porAntiguedad = new ArrayList<>();
        for (int meses = 1; meses <= 4; meses++) {
            porAntiguedad.add(filaMorosidad(etiquetasAtraso[meses - 1],
                    porAtraso.getOrDefault(meses, List.of()), deudaVencida));
        }

        return MorosidadResponse.builder()
                .generadoEn(ahora())
                .periodoActual(actual.toString())
                .deudaVencida(deudaVencida)
                .deudaVigente(deudaVigente)
                .cargosVencidos(vencidos.size())
                .sociosMorosos(contarSocios(vencidos))
                .sociosActivos(sociosActivos)
                .tasaMorosidad(porcentaje(deudaVencida, emitidoVencido))
                .porAntiguedad(porAntiguedad)
                .porConcepto(agruparMorosidad(vencidos, CargoResponse::getConceptoNombre, deudaVencida))
                .porSeccion(agruparMorosidad(vencidos,
                        c -> c.getPuestoSeccion() == null ? SIN_SECCION : c.getPuestoSeccion(), deudaVencida))
                .build();
    }

    private List<MorosidadResponse.Fila> agruparMorosidad(List<CargoResponse> vencidos,
                                                          Function<CargoResponse, String> criterio,
                                                          BigDecimal deudaVencida) {
        return vencidos.stream()
                .collect(Collectors.groupingBy(criterio))
                .entrySet().stream()
                .map(e -> filaMorosidad(e.getKey(), e.getValue(), deudaVencida))
                .sorted(Comparator.comparing(MorosidadResponse.Fila::getMonto).reversed()
                        .thenComparing(MorosidadResponse.Fila::getEtiqueta, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    private MorosidadResponse.Fila filaMorosidad(String etiqueta, List<CargoResponse> cargos,
                                                 BigDecimal deudaVencida) {
        BigDecimal monto = sumar(cargos, CargoResponse::getMonto);
        return MorosidadResponse.Fila.builder()
                .etiqueta(etiqueta)
                .cargos(cargos.size())
                .socios(contarSocios(cargos))
                .monto(monto)
                .porcentaje(porcentaje(monto, deudaVencida))
                .build();
    }

    private int contarSocios(List<CargoResponse> cargos) {
        Set<Integer> socios = cargos.stream().map(CargoResponse::getSocioId).collect(Collectors.toSet());
        return socios.size();
    }


    // ---------------------------------------------------------------- Utilidades

    private void validarRango(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La fecha 'desde' no puede ser posterior a la fecha 'hasta'");
        }
    }

    private String ahora() {
        return LocalDateTime.now(ZONA_PERU).format(FORMATO_FECHA_HORA);
    }

    private BigDecimal porcentaje(BigDecimal parte, BigDecimal total) {
        if (total == null || total.signum() == 0) {
            return BigDecimal.ZERO;
        }
        return parte.multiply(CIEN).divide(total, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal sumarPorEstado(List<CargoResponse> cargos, EstadoCargo estado) {
        return sumar(cargos.stream().filter(c -> c.getEstado() == estado).toList(), CargoResponse::getMonto);
    }

    private <T> BigDecimal sumar(List<T> lista, Function<T, BigDecimal> monto) {
        return lista.stream()
                .map(item -> nz(monto.apply(item)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal nz(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }

    private String capitalizar(Enum<?> valor) {
        String nombre = valor.name();
        return nombre.charAt(0) + nombre.substring(1).toLowerCase();
    }
}
