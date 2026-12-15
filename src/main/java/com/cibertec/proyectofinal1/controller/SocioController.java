package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.request.SocioRequest;
import com.cibertec.proyectofinal1.dto.response.SocioResponse;
import com.cibertec.proyectofinal1.service.ISocioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

@RestController
@RequestMapping("/api/socios")
@RequiredArgsConstructor
public class SocioController {

    private final ISocioService iSocioService;

    // GET /api/socios/1
    @GetMapping("/{id}")
    public ResponseEntity<SocioResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(iSocioService.buscarPorId(id));
    }

    // POST /api/socios
    @PostMapping
    public ResponseEntity<SocioResponse> crear(@Valid @RequestBody SocioRequest request) {
        SocioResponse creado = iSocioService.crear(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    // PUT /api/socios/1
    @PutMapping("/{id}")
    public ResponseEntity<SocioResponse> actualizar(@PathVariable Integer id,
                                                    @Valid @RequestBody SocioRequest request) {
        return ResponseEntity.ok(iSocioService.actualizar(id, request));
    }

    // DELETE /api/socios/1
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Integer id) {
        iSocioService.eliminar(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<SocioResponse>> listar() {
        return ResponseEntity.ok(iSocioService.listarTodos());
    }

    @PutMapping("/{id}/activar")
    public ResponseEntity<SocioResponse> activar(@PathVariable Integer id) {
        return ResponseEntity.ok(iSocioService.activar(id));
    }

    @GetMapping("/paginado")
    public ResponseEntity<Page<SocioResponse>> listarPaginado(
            @RequestParam(required = false) String busqueda,
            Pageable pageable) {
        return ResponseEntity.ok(iSocioService.listarPaginado(busqueda, pageable));
    }
}