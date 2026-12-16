package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.AnularPagoRequest;
import com.cibertec.proyectofinal1.dto.request.PagoRequest;
import com.cibertec.proyectofinal1.dto.response.PagoDetalleResponse;
import com.cibertec.proyectofinal1.dto.response.PagoResponse;
import com.cibertec.proyectofinal1.entity.CargoEntity;
import com.cibertec.proyectofinal1.entity.PagoDetalleEntity;
import com.cibertec.proyectofinal1.entity.PagoEntity;
import com.cibertec.proyectofinal1.entity.UsuarioEntity;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class PagoService implements IPagoService {

    private static final ZoneId ZONA_PERU = ZoneId.of("America/Lima");

    private final IPagoRepository iPagoRepository;
    private final IPagoDetalleRepository iPagoDetalleRepository;
    private final ICargoRepository iCargoRepository;
    private final IUsuarioRepository iUsuarioRepository;
    private final ISecuenciaRepository iSecuenciaRepository;

    @Override
    @Transactional(readOnly = true)
    public List<PagoResponse> listarTodos() {
        return iPagoRepository.findAll().stream().map(this::aResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PagoResponse buscarPorId(Integer id) {
        return aResponse(obtener(id));
    }

    @Override
    @Transactional
    public PagoResponse crear(PagoRequest request) {
        // 1. El usuario que emite el recibo
        UsuarioEntity usuario = iUsuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Usuario no encontrado: " + request.getUsuarioId()));

        // 2. Sin cargos repetidos en la solicitud
        Set<Integer> unicos = new HashSet<>(request.getCargoIds());
        if (unicos.size() != request.getCargoIds().size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Hay cargos repetidos en la solicitud");
        }

        // 3. Todos los cargos deben existir
        List<CargoEntity> cargos = iCargoRepository.findAllById(request.getCargoIds());
        if (cargos.size() != unicos.size()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Uno o mas cargos no existen");
        }

        // 4. Todos deben estar PENDIENTE
        for (CargoEntity cargo : cargos) {
            if (cargo.getEstado() != EstadoCargo.PENDIENTE) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "El cargo " + cargo.getId() + " no esta pendiente (estado: " + cargo.getEstado() + ")");
            }
        }

        // 5. El total es la suma exacta de los items
        BigDecimal total = cargos.stream()
                .map(CargoEntity::getMonto)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 6. Numero de recibo correlativo (seguro con varios usuarios)
        iSecuenciaRepository.incrementar("RECIBO");
        Long numeroSec = iSecuenciaRepository.ultimoValor();

        // 7. Cabecera del pago
        PagoEntity pago = PagoEntity.builder()
                .numeroSec(numeroSec)
                .fecha(LocalDate.now(ZONA_PERU))
                .metodo(request.getMetodo())
                .total(total)
                .estado(EstadoPago.EMITIDO)
                .usuario(usuario)
                .createdAt(LocalDateTime.now())
                .build();
        PagoEntity guardado = iPagoRepository.save(pago);

        // 8. Un detalle por cargo + cargo a PAGADO (misma transaccion)
        for (CargoEntity cargo : cargos) {
            CargoEntity pagado = iCargoRepository.save(
                    cargo.toBuilder().estado(EstadoCargo.PAGADO).build());

            PagoDetalleEntity detalle = PagoDetalleEntity.builder()
                    .pago(guardado)
                    .cargo(pagado)
                    .monto(pagado.getMonto())
                    .vigente(true)
                    .build();
            iPagoDetalleRepository.save(detalle);
        }

        return aResponse(guardado);
    }

    @Override
    @Transactional
    public PagoResponse anular(Integer id, AnularPagoRequest request) {
        PagoEntity pago = obtener(id);

        // Solo se anula un recibo EMITIDO
        if (pago.getEstado() == EstadoPago.ANULADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El recibo ya esta anulado");
        }

        UsuarioEntity usuario = iUsuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Usuario no encontrado: " + request.getUsuarioId()));

        // toBuilder copia TODO el pago y solo cambia estos campos
        PagoEntity anulado = iPagoRepository.save(pago.toBuilder()
                .estado(EstadoPago.ANULADO)
                .anuladoAt(LocalDateTime.now())
                .anuladoPor(usuario)
                .motivoAnulacion(request.getMotivo())
                .build());

        // Los items vuelven a PENDIENTE y el detalle deja de estar vigente
        List<PagoDetalleEntity> detalles = iPagoDetalleRepository.findByPagoId(id);
        for (PagoDetalleEntity detalle : detalles) {
            iPagoDetalleRepository.save(detalle.toBuilder().vigente(false).build());

            CargoEntity cargo = detalle.getCargo();
            iCargoRepository.save(cargo.toBuilder().estado(EstadoCargo.PENDIENTE).build());
        }

        return aResponse(anulado);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoResponse> listarPorFecha(LocalDate fecha) {
        return iPagoRepository.findByFecha(fecha).stream().map(this::aResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<PagoResponse> listarPorSocio(Integer socioId) {
        // Los recibos de un socio son los que tienen al menos un cargo suyo (incluye los anulados)
        return iPagoDetalleRepository.findByCargo_Socio_Id(socioId).stream()
                .map(PagoDetalleEntity::getPago)
                .distinct()
                .sorted(Comparator.comparing(PagoEntity::getId).reversed())
                .map(this::aResponse)
                .toList();
    }

    private PagoEntity obtener(Integer id) {
        return iPagoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Pago no encontrado: " + id));
    }

    // El numero se calcula en Java porque la columna 'numero' es generada por MySQL
    private PagoResponse aResponse(PagoEntity pago) {
        return PagoResponse.builder()
                .id(pago.getId())
                .numero(String.format("R-%06d", pago.getNumeroSec()))
                .fecha(pago.getFecha())
                .metodo(pago.getMetodo())
                .total(pago.getTotal())
                .estado(pago.getEstado())
                .usuarioNombre(pago.getUsuario() != null ? pago.getUsuario().getNombreCompleto() : null)
                .createdAt(pago.getCreatedAt())
                .anuladoAt(pago.getAnuladoAt())
                .motivoAnulacion(pago.getMotivoAnulacion())
                .detalles(iPagoDetalleRepository.findByPagoId(pago.getId()).stream()
                        .map(this::aDetalleResponse)
                        .toList())
                .build();
    }

    private PagoDetalleResponse aDetalleResponse(PagoDetalleEntity detalle) {
        CargoEntity cargo = detalle.getCargo();
        return PagoDetalleResponse.builder()
                .cargoId(cargo.getId())
                .puestoCodigo(cargo.getPuesto() != null ? cargo.getPuesto().getCodigo() : null)
                .socioId(cargo.getSocio() != null ? cargo.getSocio().getId() : null)
                .socioDocumento(cargo.getSocio() != null ? cargo.getSocio().getDocumento() : null)
                .socioNombre(cargo.getSocio() != null ? cargo.getSocio().getNombres() : null)
                .conceptoNombre(cargo.getConcepto() != null ? cargo.getConcepto().getNombre() : null)
                .periodo(cargo.getPeriodo())
                .monto(detalle.getMonto())
                .build();
    }
}