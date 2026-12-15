package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.request.AnulacionRequest;
import com.cibertec.proyectofinal1.dto.request.CargoRequest;
import com.cibertec.proyectofinal1.dto.response.CargoResponse;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.service.ICargoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;

import java.util.List;

@RestController
@RequestMapping("/api/cargos")
@RequiredArgsConstructor
public class CargoController {

    private final ICargoService iCargoService;

    @GetMapping
    public ResponseEntity<List<CargoResponse>> listar(
            @RequestParam(required = false) EstadoCargo estado,
            @RequestParam(required = false) String periodo,
            @RequestParam(required = false) Integer puestoId,
            @RequestParam(required = false) Integer socioId,
            @RequestParam(required = false) Integer conceptoId) {
        return ResponseEntity.ok(iCargoService.listar(estado, periodo, puestoId, socioId, conceptoId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CargoResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(iCargoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<CargoResponse> crear(@Valid @RequestBody CargoRequest request) {
        CargoResponse creado = iCargoService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PatchMapping("/{id}/anular")
    public ResponseEntity<CargoResponse> anular(@PathVariable Integer id,
                                                @Valid @RequestBody AnulacionRequest request) {
        return ResponseEntity.ok(iCargoService.anular(id, request));
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<CargoResponse>> listarPaginado(
            @RequestParam(required = false) EstadoCargo estado,
            @RequestParam(required = false) String periodo,
            @RequestParam(required = false) Integer puestoId,
            @RequestParam(required = false) Integer socioId,
            @RequestParam(required = false) Integer conceptoId,
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(iCargoService.listarPaginado(
                estado, periodo, puestoId, socioId, conceptoId, pageable));
    }

}