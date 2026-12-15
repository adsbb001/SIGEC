package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.request.AnulacionRequest;
import com.cibertec.proyectofinal1.dto.request.EmisionMasivaRequest;
import com.cibertec.proyectofinal1.dto.response.LoteEmisionResponse;
import com.cibertec.proyectofinal1.dto.response.PrevisualizacionEmisionResponse;
import com.cibertec.proyectofinal1.service.ILoteEmisionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/lotes-emision")
@RequiredArgsConstructor
public class LoteEmisionController {

    private final ILoteEmisionService iLoteEmisionService;

    @GetMapping
    public ResponseEntity<List<LoteEmisionResponse>> listarTodos() {
        return ResponseEntity.ok(iLoteEmisionService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<LoteEmisionResponse> buscarPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(iLoteEmisionService.buscarPorId(id));
    }

    @PostMapping("/previsualizar")
    public ResponseEntity<PrevisualizacionEmisionResponse> previsualizar(
            @Valid @RequestBody EmisionMasivaRequest request) {
        return ResponseEntity.ok(iLoteEmisionService.previsualizar(request));
    }

    @PostMapping
    public ResponseEntity<LoteEmisionResponse> emitir(@Valid @RequestBody EmisionMasivaRequest request) {
        LoteEmisionResponse creado = iLoteEmisionService.emitir(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PatchMapping("/{id}/anular")
    public ResponseEntity<LoteEmisionResponse> anular(@PathVariable Integer id,
                                                      @Valid @RequestBody AnulacionRequest request) {
        return ResponseEntity.ok(iLoteEmisionService.anular(id, request));
    }
}