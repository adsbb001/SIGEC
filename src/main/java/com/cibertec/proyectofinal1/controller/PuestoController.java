package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.request.PuestoRequest;
import com.cibertec.proyectofinal1.dto.response.PuestoResponse;
import com.cibertec.proyectofinal1.service.PuestoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RestController
@RequestMapping("/api/puestos")
@RequiredArgsConstructor
public class PuestoController {

    private final PuestoService puestoService;

    @GetMapping
    public ResponseEntity<List<PuestoResponse>> listar() {
        return ResponseEntity.ok(puestoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PuestoResponse> buscar(@PathVariable Integer id) {
        return ResponseEntity.ok(puestoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<PuestoResponse> crear(@Valid @RequestBody PuestoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(puestoService.crear(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PuestoResponse> actualizar(@PathVariable Integer id,
                                                     @Valid @RequestBody PuestoRequest request) {
        return ResponseEntity.ok(puestoService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        puestoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<PuestoResponse>> listarPaginado(
            @RequestParam(required = false) String busqueda,
            Pageable pageable) {
        return ResponseEntity.ok(puestoService.listarPaginado(busqueda, pageable));
    }
}