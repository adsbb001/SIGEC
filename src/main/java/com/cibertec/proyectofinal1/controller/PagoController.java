package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.request.AnularPagoRequest;
import com.cibertec.proyectofinal1.dto.request.PagoRequest;
import com.cibertec.proyectofinal1.dto.response.PagoResponse;
import com.cibertec.proyectofinal1.service.IPagoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/pagos")
@RequiredArgsConstructor
public class PagoController {

    private final IPagoService iPagoService;

    @GetMapping
    public ResponseEntity<List<PagoResponse>> listar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha) {
        if (fecha != null) {
            return ResponseEntity.ok(iPagoService.listarPorFecha(fecha));
        }
        return ResponseEntity.ok(iPagoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagoResponse> buscar(@PathVariable Integer id) {
        return ResponseEntity.ok(iPagoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<PagoResponse> crear(@Valid @RequestBody PagoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(iPagoService.crear(request));
    }

    @PostMapping("/{id}/anular")
    public ResponseEntity<PagoResponse> anular(@PathVariable Integer id,
                                               @Valid @RequestBody AnularPagoRequest request) {
        return ResponseEntity.ok(iPagoService.anular(id, request));
    }
}