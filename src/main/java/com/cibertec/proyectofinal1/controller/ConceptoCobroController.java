package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.request.ConceptoCobroRequest;
import com.cibertec.proyectofinal1.dto.response.ConceptoCobroResponse;
import com.cibertec.proyectofinal1.service.IConceptoCobroService;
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
@RequestMapping("/api/conceptos-cobro")
@RequiredArgsConstructor
public class ConceptoCobroController {

    private final IConceptoCobroService iConceptoCobroService;

    @GetMapping
    public ResponseEntity<List<ConceptoCobroResponse>> listarTodos() {
        return ResponseEntity.ok(iConceptoCobroService.listarTodos());
    }

    @GetMapping("/activos")
    public ResponseEntity<List<ConceptoCobroResponse>> listarActivos() {
        return ResponseEntity.ok(iConceptoCobroService.listarActivos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ConceptoCobroResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(iConceptoCobroService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ConceptoCobroResponse> crear(@Valid @RequestBody ConceptoCobroRequest request) {
        ConceptoCobroResponse creado = iConceptoCobroService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ConceptoCobroResponse> actualizar(@PathVariable Integer id,
                                                            @Valid @RequestBody ConceptoCobroRequest request) {
        return ResponseEntity.ok(iConceptoCobroService.actualizar(id, request));
    }

    @PatchMapping("/{id}/activar")
    public ResponseEntity<ConceptoCobroResponse> activar(@PathVariable Integer id) {
        return ResponseEntity.ok(iConceptoCobroService.activar(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        iConceptoCobroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<ConceptoCobroResponse>> listarPaginado(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(iConceptoCobroService.listarPaginado(pageable));
    }

}