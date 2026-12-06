package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.PuestoRequest;
import com.cibertec.proyectofinal1.dto.response.PuestoResponse;
import com.cibertec.proyectofinal1.entity.PuestoEntity;
import com.cibertec.proyectofinal1.entity.SocioEntity;
import com.cibertec.proyectofinal1.enums.TipoDueno;
import com.cibertec.proyectofinal1.repository.IPuestoRepository;
import com.cibertec.proyectofinal1.repository.ISocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PuestoService implements IPuestoService {

    private final IPuestoRepository iPuestoRepository;
    private final ISocioRepository iSocioRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PuestoResponse> listarTodos() {
        return iPuestoRepository.findAll()
                .stream()
                .map(this::aResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PuestoResponse buscarPorId(Integer id) {
        return aResponse(obtener(id));
    }

    @Override
    @Transactional
    public PuestoResponse crear(PuestoRequest request) {
        String codigo = request.getCodigo().toUpperCase();
        if (iPuestoRepository.existsByCodigo(codigo)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un puesto con el codigo: " + codigo);
        }

        PuestoEntity puesto = PuestoEntity.builder()
                .codigo(codigo)
                .seccion(request.getSeccion())
                .tipoDueno(request.getTipoDueno())
                .socio(resolverSocio(request))
                .activo(true)
                .createdAt(LocalDateTime.now())
                .build();

        return aResponse(iPuestoRepository.save(puesto));
    }

    @Override
    @Transactional
    public PuestoResponse actualizar(Integer id, PuestoRequest request) {
        String codigo = request.getCodigo().toUpperCase();
        PuestoEntity existente = obtener(id);

        if (iPuestoRepository.existsByCodigoAndIdNot(codigo, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otro puesto con el codigo: " + codigo);
        }

        PuestoEntity actualizado = existente.toBuilder()
                .codigo(codigo)
                .seccion(request.getSeccion())
                .tipoDueno(request.getTipoDueno())
                .socio(resolverSocio(request))
                .updatedAt(LocalDateTime.now())
                .build();

        return aResponse(iPuestoRepository.save(actualizado));
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        PuestoEntity existente = obtener(id);

        PuestoEntity desactivado = existente.toBuilder()
                .activo(false)
                .updatedAt(LocalDateTime.now())
                .build();

        iPuestoRepository.save(desactivado);
    }

    private PuestoEntity obtener(Integer id) {
        return iPuestoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Puesto no encontrado: " + id));
    }

    // Regla del enunciado: todo puesto tiene dueno, socio o asociacion
    private SocioEntity resolverSocio(PuestoRequest request) {
        if (request.getTipoDueno() == TipoDueno.ASOCIACION) {
            return null;
        }
        if (request.getSocioId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Un puesto de tipo SOCIO requiere un socioId");
        }
        return iSocioRepository.findById(request.getSocioId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Socio no encontrado: " + request.getSocioId()));
    }

    // ObjectMapper para los campos simples + los dos de la relacion a mano
    private PuestoResponse aResponse(PuestoEntity puesto) {
        PuestoResponse response = objectMapper.convertValue(puesto, PuestoResponse.class);
        SocioEntity socio = puesto.getSocio();
        if (socio != null) {
            response.setSocioId(socio.getId());
            response.setSocioNombre(socio.getNombres());
        }
        return response;
    }
}