package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import com.cibertec.proyectofinal1.service.IReportePdfService;
import com.cibertec.proyectofinal1.service.IReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private final IReporteService iReporteService;
    private final IReportePdfService iReportePdfService;


    // Consulta individual por socio
    @GetMapping("/estado-cuenta/{socioId}")
    public ResponseEntity<EstadoCuentaResponse> estadoCuenta(@PathVariable Integer socioId) {
        return ResponseEntity.ok(iReporteService.estadoCuenta(socioId));
    }


    // Recibo individual
    @GetMapping("/recibos")
    public ResponseEntity<List<ReciboResumenResponse>> recibos(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) MetodoPago metodo,
            @RequestParam(required = false) EstadoPago estado,
            @RequestParam(required = false) String busqueda) {
        return ResponseEntity.ok(iReporteService.listarRecibos(desde, hasta, metodo, estado, busqueda));
    }

    @GetMapping("/recibos/{id}")
    public ResponseEntity<ReciboResponse> recibo(@PathVariable Integer id) {
        return ResponseEntity.ok(iReporteService.obtenerRecibo(id));
    }

    @GetMapping("/recibos/{id}/pdf")
    public ResponseEntity<byte[]> reciboPdf(@PathVariable Integer id) {
        ReciboResponse recibo = iReporteService.obtenerRecibo(id);
        byte[] contenido = iReportePdfService.generarRecibo(recibo);
        String nombre = "recibo-" + recibo.getNumero() + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(nombre).build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }


    // Resumenes (datos agregados)
    @GetMapping("/recaudacion/periodo")
    public ResponseEntity<RecaudacionResponse> recaudacionPorPeriodo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(iReporteService.recaudacionPorPeriodo(desde, hasta));
    }

    @GetMapping("/recaudacion/metodo")
    public ResponseEntity<RecaudacionResponse> recaudacionPorMetodo(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(iReporteService.recaudacionPorMetodo(desde, hasta));
    }

    @GetMapping("/recaudacion/concepto")
    public ResponseEntity<RecaudacionResponse> recaudacionPorConcepto(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
        return ResponseEntity.ok(iReporteService.recaudacionPorConcepto(desde, hasta));
    }

    @GetMapping("/morosidad")
    public ResponseEntity<MorosidadResponse> morosidad() {
        return ResponseEntity.ok(iReporteService.morosidad());
    }
}
