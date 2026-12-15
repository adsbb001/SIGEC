package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.request.SocioRequest;
import com.cibertec.proyectofinal1.dto.response.SocioResponse;
import com.cibertec.proyectofinal1.entity.SocioEntity;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.repository.ICargoRepository;
import com.cibertec.proyectofinal1.repository.IPuestoRepository;
import com.cibertec.proyectofinal1.repository.ISocioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SocioService implements ISocioService {

    private final ISocioRepository iSocioRepository;
    private final IPuestoRepository iPuestoRepository;
    private final ICargoRepository iCargoRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(readOnly = true)
    public List<SocioResponse> listarTodos() {
        return iSocioRepository.findAll().stream()
                .map(this::aResponse)
                .toList();
    }

    @Override
    @Transactional
    public SocioResponse activar(Integer id) {
        SocioEntity socio = obtener(id);

        SocioEntity activado = socio.toBuilder()
                .activo(true)
                .updatedAt(LocalDateTime.now())
                .build();

        return aResponse(iSocioRepository.save(activado));
    }


    @Override
    @Transactional(readOnly = true)
    public SocioResponse buscarPorId(Integer id) {
        return aResponse(obtener(id));
    }

    @Override
    @Transactional
    public SocioResponse crear(SocioRequest request) {
        if (iSocioRepository.existsByDocumento(request.getDocumento())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe un socio con el documento: " + request.getDocumento());
        }

        SocioEntity socio = SocioEntity.builder()
                .documento(request.getDocumento())
                .nombres(request.getNombres())
                .telefono(request.getTelefono())
                .activo(true)
                .createdAt(LocalDateTime.now())
                .build();

        return aResponse(iSocioRepository.save(socio));
    }

    @Override
    @Transactional
    public SocioResponse actualizar(Integer id, SocioRequest request) {
        SocioEntity existente = obtener(id);

        if (iSocioRepository.existsByDocumentoAndIdNot(request.getDocumento(), id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ya existe otro socio con el documento: " + request.getDocumento());
        }

        SocioEntity actualizado = existente.toBuilder()
                .documento(request.getDocumento())
                .nombres(request.getNombres())
                .telefono(request.getTelefono())
                .updatedAt(LocalDateTime.now())
                .build();

        return aResponse(iSocioRepository.save(actualizado));
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {
        SocioEntity socio = obtener(id);

        SocioEntity desactivado = socio.toBuilder()
                .activo(false)
                .updatedAt(LocalDateTime.now())
                .build();

        iSocioRepository.save(desactivado);
    }

    private SocioEntity obtener(Integer id) {
        return iSocioRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Socio no encontrado: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SocioResponse> listarPaginado(String busqueda, Pageable pageable) {
        Page<SocioEntity> pagina;

        if (busqueda != null && !busqueda.isBlank()) {
            pagina = iSocioRepository.findByNombresContainingIgnoreCaseOrDocumentoContainingIgnoreCase(
                    busqueda, busqueda, pageable);
        } else {
            pagina = iSocioRepository.findAll(pageable);
        }

        return pagina.map(this::aResponse);
    }

    private SocioResponse aResponse(SocioEntity socio) {
        SocioResponse response = objectMapper.convertValue(socio, SocioResponse.class);
        response.setTotalPuestos(iPuestoRepository.countBySocioId(socio.getId()));
        response.setDeudaPendiente(
                iCargoRepository.sumMontoBySocioIdAndEstado(socio.getId(), EstadoCargo.PENDIENTE));
        return response;
    }


}