package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.response.*;
import com.cibertec.proyectofinal1.enums.EstadoCargo;
import com.cibertec.proyectofinal1.enums.EstadoLote;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import com.cibertec.proyectofinal1.enums.TipoDueno;
import com.cibertec.proyectofinal1.enums.TipoReporte;
import com.cibertec.proyectofinal1.service.IReportePdfService;
import com.cibertec.proyectofinal1.service.IReporteService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.ZoneId;


@RestController
@RequestMapping("/api/reportes")
@RequiredArgsConstructor
public class ReporteController {

    private static final ZoneId ZONA_PERU = ZoneId.of("America/Lima");

    private final IReporteService iReporteService;
    private final IReportePdfService iReportePdfService;


    @GetMapping("/socios")
    public ResponseEntity<ReporteResponse<ReporteSocioFila>> socios(
            @RequestParam(required = false) Boolean activo,
            @RequestParam(required = false) Boolean conDeuda) {
        return ResponseEntity.ok(iReporteService.reporteSocios(activo, conDeuda));
    }

    @GetMapping("/socios/pdf")
    public ResponseEntity<byte[]> sociosPdf(
            @RequestParam(required = false) Boolean activo,
            @RequestParam(required = false) Boolean conDeuda) {
        return pdf(TipoReporte.SOCIOS, iReporteService.reporteSocios(activo, conDeuda));
    }


    @GetMapping("/puestos")
    public ResponseEntity<ReporteResponse<ReportePuestoFila>> puestos(
            @RequestParam(required = false) String seccion,
            @RequestParam(required = false) TipoDueno tipoDueno,
            @RequestParam(required = false) Boolean activo) {
        return ResponseEntity.ok(iReporteService.reportePuestos(seccion, tipoDueno, activo));
    }

    @GetMapping("/puestos/pdf")
    public ResponseEntity<byte[]> puestosPdf(
            @RequestParam(required = false) String seccion,
            @RequestParam(required = false) TipoDueno tipoDueno,
            @RequestParam(required = false) Boolean activo) {
        return pdf(TipoReporte.PUESTOS, iReporteService.reportePuestos(seccion, tipoDueno, activo));
    }


    @GetMapping("/conceptos")
    public ResponseEntity<ReporteResponse<ReporteConceptoFila>> conceptos(
            @RequestParam(required = false) Boolean activo) {
        return ResponseEntity.ok(iReporteService.reporteConceptos(activo));
    }

    @GetMapping("/conceptos/pdf")
    public ResponseEntity<byte[]> conceptosPdf(
            @RequestParam(required = false) Boolean activo) {
        return pdf(TipoReporte.CONCEPTOS, iReporteService.reporteConceptos(activo));
    }


    @GetMapping("/cargos")
    public ResponseEntity<ReporteResponse<ReporteCargoFila>> cargos(
            @RequestParam(required = false) EstadoCargo estado,
            @RequestParam(required = false) String periodo,
            @RequestParam(required = false) Integer conceptoId) {
        return ResponseEntity.ok((ReporteResponse<ReporteCargoFila>) iReporteService.reporteCargos(estado, periodo, conceptoId));
    }

    @GetMapping("/cargos/pdf")
    public ResponseEntity<byte[]> cargosPdf(
            @RequestParam(required = false) EstadoCargo estado,
            @RequestParam(required = false) String periodo,
            @RequestParam(required = false) Integer conceptoId) {
        return pdf(TipoReporte.CARGOS, iReporteService.reporteCargos(estado, periodo, conceptoId));
    }


    @GetMapping("/lotes")
    public ResponseEntity<ReporteResponse<ReporteLoteFila>> lotes(
            @RequestParam(required = false) String periodo,
            @RequestParam(required = false) EstadoLote estado) {
        return ResponseEntity.ok(iReporteService.reporteLotes(periodo, estado));
    }

    @GetMapping("/lotes/pdf")
    public ResponseEntity<byte[]> lotesPdf(
            @RequestParam(required = false) String periodo,
            @RequestParam(required = false) EstadoLote estado) {
        return pdf(TipoReporte.LOTES, iReporteService.reporteLotes(periodo, estado));
    }


    @GetMapping("/caja")
    public ResponseEntity<ReporteResponse<ReporteCajaFila>> caja(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) MetodoPago metodo) {
        return ResponseEntity.ok(iReporteService.reporteCaja(desde, hasta, metodo));
    }

    @GetMapping("/caja/pdf")
    public ResponseEntity<byte[]> cajaPdf(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) MetodoPago metodo) {
        return pdf(TipoReporte.CAJA, iReporteService.reporteCaja(desde, hasta, metodo));
    }


    private ResponseEntity<byte[]> pdf(TipoReporte tipo, ReporteResponse<?> reporte) {
        byte[] contenido = iReportePdfService.generar(tipo, reporte);
        String nombre = "reporte-" + tipo.getArchivo() + "-" + LocalDate.now(ZONA_PERU) + ".pdf";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline().filename(nombre).build().toString())
                .contentType(MediaType.APPLICATION_PDF)
                .body(contenido);
    }
}
