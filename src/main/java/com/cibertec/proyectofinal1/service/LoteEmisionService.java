package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.AnulacionRequest;
import com.cibertec.proyectofinal1.dto.request.EmisionMasivaRequest;
import com.cibertec.proyectofinal1.dto.response.LoteEmisionResponse;
import com.cibertec.proyectofinal1.dto.response.PrevisualizacionEmisionResponse;
import com.cibertec.proyectofinal1.entity.CargoEntity;
import com.cibertec.proyectofinal1.entity.ConceptoCobroEntity;
import com.cibertec.proyectofinal1.entity.LoteEmisionEntity;
import com.cibertec.proyectofinal1.entity.PuestoEntity;
import com.cibertec.proyectofinal1.entity.SocioEntity;
import com.cibertec.proyectofinal1.entity.UsuarioEntity;
import com.cibertec.proyectofinal1.enums.AlcanceEmision;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.enums.EstadoLote;
import com.cibertec.proyectofinal1.repository.ICargoRepository;
import com.cibertec.proyectofinal1.repository.IConceptoCobroRepository;
import com.cibertec.proyectofinal1.repository.ILoteEmisionRepository;
import com.cibertec.proyectofinal1.repository.IPuestoRepository;
import com.cibertec.proyectofinal1.repository.ISocioRepository;
import com.cibertec.proyectofinal1.repository.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LoteEmisionService implements ILoteEmisionService {

    private final ILoteEmisionRepository iLoteEmisionRepository;
    private final ICargoRepository iCargoRepository;
    private final IConceptoCobroRepository iConceptoCobroRepository;
    private final IPuestoRepository iPuestoRepository;
    private final ISocioRepository iSocioRepository;
    private final IUsuarioRepository iUsuarioRepository;

    private record PlanEmision(List<PuestoEntity> objetivo, List<PuestoEntity> nuevos) {
        int omitidos() {
            return objetivo.size() - nuevos.size();
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<LoteEmisionResponse> listarTodos() {
        return iLoteEmisionRepository.listarConDetalle()
                .stream()
                .map(this::aResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LoteEmisionResponse buscarPorId(Integer id) {
        return aResponse(obtener(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PrevisualizacionEmisionResponse previsualizar(EmisionMasivaRequest request) {
        resolverConcepto(request.getConceptoId());
        PlanEmision plan = planificar(request, resolverSeccion(request), resolverSocio(request));

        return PrevisualizacionEmisionResponse.builder()
                .puestosObjetivo(plan.objetivo().size())
                .cargosACrear(plan.nuevos().size())
                .omitidos(plan.omitidos())
                .montoTotal(request.getMonto().multiply(BigDecimal.valueOf(plan.nuevos().size())))
                .build();
    }

    @Override
    @Transactional
    public LoteEmisionResponse emitir(EmisionMasivaRequest request) {
        ConceptoCobroEntity concepto = resolverConcepto(request.getConceptoId());
        UsuarioEntity usuario = resolverUsuario(request.getUsuarioId());
        String seccion = resolverSeccion(request);
        SocioEntity socio = resolverSocio(request);

        PlanEmision plan = planificar(request, seccion, socio);
        if (plan.nuevos().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No hay cargos por generar: los " + plan.omitidos() + " puestos del alcance ya tienen "
                            + concepto.getNombre() + " en el periodo " + request.getPeriodo());
        }

        LoteEmisionEntity lote = iLoteEmisionRepository.save(LoteEmisionEntity.builder()
                .concepto(concepto)
                .periodo(request.getPeriodo())
                .monto(request.getMonto())
                .alcance(request.getAlcance().name())
                .seccion(seccion)
                .socio(socio)
                .creados(plan.nuevos().size())
                .omitidos(plan.omitidos())
                .estado(EstadoLote.ACTIVO)
                .usuario(usuario)
                .createdAt(LocalDateTime.now())
                .build());

        LocalDate hoy = LocalDate.now();
        LocalDateTime ahora = LocalDateTime.now();

        // Un item (cargo) por cada puesto
        List<CargoEntity> cargos = plan.nuevos().stream()
                .map(puesto -> CargoEntity.builder()
                        .puesto(puesto)
                        .socio(puesto.getSocio())
                        .concepto(concepto)
                        .lote(lote)
                        .periodo(request.getPeriodo())
                        .monto(request.getMonto())
                        .estado(EstadoCargo.PENDIENTE)
                        .fechaEmision(hoy)
                        .createdAt(ahora)
                        .build())
                .toList();

        try {
            iCargoRepository.saveAll(cargos);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Otro usuario genero cargos de este concepto y periodo al mismo tiempo. Revise y vuelva a intentar");
        }

        return aResponse(lote);
    }

    @Override
    @Transactional
    public LoteEmisionResponse anular(Integer id, AnulacionRequest request) {
        LoteEmisionEntity lote = obtener(id);
        if (lote.getEstado() == EstadoLote.ANULADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El lote ya esta anulado");
        }
        UsuarioEntity usuario = resolverUsuario(request.getUsuarioId());

        long pagados = iCargoRepository.countByLote_IdAndEstado(id, EstadoCargo.PAGADO);
        if (pagados > 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "No se puede anular el lote: " + pagados
                            + " de sus cargos ya fueron pagados. Anule primero esos recibos");
        }

        LocalDateTime ahora = LocalDateTime.now();
        lote.setEstado(EstadoLote.ANULADO);
        lote.setAnuladoAt(ahora);
        lote.setAnuladoPor(usuario);
        iLoteEmisionRepository.save(lote);

        iCargoRepository.anularPendientesDelLote(id, EstadoCargo.PENDIENTE, EstadoCargo.ANULADO,
                ahora, usuario, request.getMotivo().trim());

        return aResponse(lote);
    }

    private LoteEmisionEntity obtener(Integer id) {
        return iLoteEmisionRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Lote de emision no encontrado: " + id));
    }

    private ConceptoCobroEntity resolverConcepto(Integer conceptoId) {
        ConceptoCobroEntity concepto = iConceptoCobroRepository.findById(conceptoId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Concepto de cobro no encontrado: " + conceptoId));
        if (!concepto.getActivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El concepto de cobro esta inactivo: " + concepto.getNombre());
        }
        return concepto;
    }

    private UsuarioEntity resolverUsuario(Integer usuarioId) {
        return iUsuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado: " + usuarioId));
    }

    private String resolverSeccion(EmisionMasivaRequest request) {
        if (request.getAlcance() != AlcanceEmision.SECCION) {
            return null;
        }
        if (request.getSeccion() == null || request.getSeccion().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El alcance SECCION requiere indicar la seccion");
        }
        return request.getSeccion().trim();
    }

    private SocioEntity resolverSocio(EmisionMasivaRequest request) {
        if (request.getAlcance() != AlcanceEmision.SOCIO) {
            return null;
        }
        if (request.getSocioId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El alcance SOCIO requiere indicar el socioId");
        }
        return iSocioRepository.findById(request.getSocioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Socio no encontrado: " + request.getSocioId()));
    }
    
    private PlanEmision planificar(EmisionMasivaRequest request, String seccion, SocioEntity socio) {
        List<PuestoEntity> objetivo = switch (request.getAlcance()) {
            case TODOS -> iPuestoRepository.findByActivoTrue();
            case SECCION -> iPuestoRepository.findBySeccionAndActivoTrue(seccion);
            case SOCIO -> iPuestoRepository.findBySocio_IdAndActivoTrue(socio.getId());
        };
        if (objetivo.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "No hay puestos activos para el alcance indicado");
        }

        Set<Integer> conCargo = new HashSet<>(iCargoRepository.idsPuestoConCargoVigente(
                request.getConceptoId(), request.getPeriodo(), EstadoCargo.ANULADO));

        List<PuestoEntity> nuevos = objetivo.stream()
                .filter(puesto -> !conCargo.contains(puesto.getId()))
                .toList();

        return new PlanEmision(objetivo, nuevos);
    }

    private LoteEmisionResponse aResponse(LoteEmisionEntity lote) {
        SocioEntity socio = lote.getSocio();
        return LoteEmisionResponse.builder()
                .id(lote.getId())
                .conceptoId(lote.getConcepto().getId())
                .conceptoNombre(lote.getConcepto().getNombre())
                .periodo(lote.getPeriodo())
                .monto(lote.getMonto())
                .montoTotal(lote.getMonto().multiply(BigDecimal.valueOf(lote.getCreados())))
                .alcance(lote.getAlcance())
                .seccion(lote.getSeccion())
                .socioId(socio != null ? socio.getId() : null)
                .socioNombre(socio != null ? socio.getNombres() : null)
                .creados(lote.getCreados())
                .omitidos(lote.getOmitidos())
                .estado(lote.getEstado())
                .usuarioId(lote.getUsuario().getId())
                .usuarioNombre(lote.getUsuario().getNombreCompleto())
                .createdAt(lote.getCreatedAt())
                .anuladoAt(lote.getAnuladoAt())
                .build();
    }
}