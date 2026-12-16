package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.AnulacionRequest;
import com.cibertec.proyectofinal1.dto.request.CargoRequest;
import com.cibertec.proyectofinal1.dto.response.CargoResponse;
import com.cibertec.proyectofinal1.entity.CargoEntity;
import com.cibertec.proyectofinal1.entity.ConceptoCobroEntity;
import com.cibertec.proyectofinal1.entity.PuestoEntity;
import com.cibertec.proyectofinal1.entity.SocioEntity;
import com.cibertec.proyectofinal1.entity.UsuarioEntity;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.repository.ICargoRepository;
import com.cibertec.proyectofinal1.repository.IConceptoCobroRepository;
import com.cibertec.proyectofinal1.repository.IPuestoRepository;
import com.cibertec.proyectofinal1.repository.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CargoService implements ICargoService {

    private static final String DUENO_ASOCIACION = "Asociación";

    private final ICargoRepository iCargoRepository;
    private final IPuestoRepository iPuestoRepository;
    private final IConceptoCobroRepository iConceptoCobroRepository;
    private final IUsuarioRepository iUsuarioRepository;

    @Override
    @Transactional(readOnly = true)
    public List<CargoResponse> listar(EstadoCargo estado, String periodo, Integer puestoId,
                                      Integer socioId, Integer conceptoId) {
        return iCargoRepository.buscar(estado, periodo, puestoId, socioId, conceptoId)
                .stream()
                .map(this::aResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CargoResponse buscarPorId(Integer id) {
        return aResponse(obtener(id));
    }

    @Override
    @Transactional
    public CargoResponse crear(CargoRequest request) {
        PuestoEntity puesto = iPuestoRepository.findById(request.getPuestoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Puesto no encontrado: " + request.getPuestoId()));
        if (!puesto.getActivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El puesto " + puesto.getCodigo() + " esta inactivo");
        }

        ConceptoCobroEntity concepto = iConceptoCobroRepository.findById(request.getConceptoId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Concepto de cobro no encontrado: " + request.getConceptoId()));
        if (!concepto.getActivo()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El concepto de cobro esta inactivo: " + concepto.getNombre());
        }

        if (iCargoRepository.existsByPuesto_IdAndConcepto_IdAndPeriodoAndEstadoNot(
                puesto.getId(), concepto.getId(), request.getPeriodo(), EstadoCargo.ANULADO)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un cargo de " + concepto.getNombre() + " para el puesto "
                            + puesto.getCodigo() + " en el periodo " + request.getPeriodo());
        }

        CargoEntity cargo = CargoEntity.builder()
                .puesto(puesto)
                .socio(puesto.getSocio())
                .concepto(concepto)
                .periodo(request.getPeriodo())
                .monto(request.getMonto())
                .estado(EstadoCargo.PENDIENTE)
                .fechaEmision(LocalDate.now())
                .createdAt(LocalDateTime.now())
                .build();

        CargoEntity guardado;
        try {
            guardado = iCargoRepository.save(cargo);
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Otro usuario genero ese cargo al mismo tiempo. Revise y vuelva a intentar");
        }
        return aResponse(guardado);
    }

    @Override
    @Transactional
    public CargoResponse anular(Integer id, AnulacionRequest request) {
        CargoEntity cargo = obtener(id);

        if (cargo.getEstado() == EstadoCargo.ANULADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El cargo ya esta anulado");
        }
        if (cargo.getEstado() == EstadoCargo.PAGADO) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "El cargo ya fue pagado. Anule primero el recibo que lo incluye");
        }

        UsuarioEntity usuario = iUsuarioRepository.findById(request.getUsuarioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Usuario no encontrado: " + request.getUsuarioId()));

        cargo.setEstado(EstadoCargo.ANULADO);
        cargo.setAnuladoAt(LocalDateTime.now());
        cargo.setAnuladoPor(usuario);
        cargo.setMotivoAnulacion(request.getMotivo().trim());

        return aResponse(iCargoRepository.save(cargo));
    }

    private CargoEntity obtener(Integer id) {
        return iCargoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Cargo no encontrado: " + id));
    }

    private CargoResponse aResponse(CargoEntity cargo) {
        SocioEntity socio = cargo.getSocio();
        return CargoResponse.builder()
                .id(cargo.getId())
                .puestoId(cargo.getPuesto().getId())
                .puestoCodigo(cargo.getPuesto().getCodigo())
                .puestoSeccion(cargo.getPuesto().getSeccion())
                .socioId(socio != null ? socio.getId() : null)
                .duenoNombre(socio != null ? socio.getNombres() : DUENO_ASOCIACION)
                .conceptoId(cargo.getConcepto().getId())
                .conceptoNombre(cargo.getConcepto().getNombre())
                .loteId(cargo.getLote() != null ? cargo.getLote().getId() : null)
                .periodo(cargo.getPeriodo())
                .monto(cargo.getMonto())
                .estado(cargo.getEstado())
                .fechaEmision(cargo.getFechaEmision())
                .createdAt(cargo.getCreatedAt())
                .anuladoAt(cargo.getAnuladoAt())
                .motivoAnulacion(cargo.getMotivoAnulacion())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CargoResponse> listarPaginado(EstadoCargo estado, String periodo, Integer puestoId,
                                              Integer socioId, Integer conceptoId, Pageable pageable) {
        return iCargoRepository.buscarPaginado(estado, periodo, puestoId, socioId, conceptoId, pageable)
                .map(this::aResponse);
    }

}