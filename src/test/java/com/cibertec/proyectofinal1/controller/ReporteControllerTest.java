package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.response.ReporteResponse;
import com.cibertec.proyectofinal1.dto.response.ReporteSocioFila;
import com.cibertec.proyectofinal1.enums.MetodoPago;
import com.cibertec.proyectofinal1.enums.TipoReporte;
import com.cibertec.proyectofinal1.service.IReportePdfService;
import com.cibertec.proyectofinal1.service.IReporteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ReporteControllerTest {

    private IReporteService iReporteService;
    private IReportePdfService iReportePdfService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        iReporteService = Mockito.mock(IReporteService.class);
        iReportePdfService = Mockito.mock(IReportePdfService.class);
        mockMvc = MockMvcBuilders
                .standaloneSetup(new ReporteController(iReporteService, iReportePdfService))
                .build();
    }

    private ReporteResponse<ReporteSocioFila> reporteDeSocios() {
        ReporteSocioFila fila = ReporteSocioFila.builder()
                .documento("11111111").nombres("Zoila Rios").telefono("999").estado("Activo")
                .totalPuestos(2).deudaPendiente(new BigDecimal("100.50")).build();
        return ReporteResponse.<ReporteSocioFila>builder()
                .titulo("Reporte de socios")
                .filtros("ninguno (todos los registros)")
                .generadoEn("14/12/2026 10:35")
                .resumen(Map.of("totalSocios", 1))
                .filas(List.of(fila))
                .build();
    }

    @Test
    void socios_devuelveElReporteEnJson() throws Exception {
        when(iReporteService.reporteSocios(null, null)).thenReturn(reporteDeSocios());

        MvcResult resultado = mockMvc.perform(get("/api/reportes/socios"))
                .andExpect(status().isOk())
                .andReturn();

        String json = resultado.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(json).contains("Reporte de socios").contains("Zoila Rios").contains("totalSocios");
    }

    @Test
    void socios_pasaLosFiltrosAlServicio() throws Exception {
        when(iReporteService.reporteSocios(true, true)).thenReturn(reporteDeSocios());

        mockMvc.perform(get("/api/reportes/socios?activo=true&conDeuda=true"))
                .andExpect(status().isOk());

        Mockito.verify(iReporteService).reporteSocios(true, true);
    }

    @Test
    void sociosPdf_devuelveUnPdfDescargable() throws Exception {
        when(iReporteService.reporteSocios(null, null)).thenReturn(reporteDeSocios());
        when(iReportePdfService.generar(eq(TipoReporte.SOCIOS), any())).thenReturn("%PDF-1.4".getBytes(StandardCharsets.US_ASCII));

        MvcResult resultado = mockMvc.perform(get("/api/reportes/socios/pdf"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(resultado.getResponse().getContentType()).isEqualTo(MediaType.APPLICATION_PDF_VALUE);
        assertThat(resultado.getResponse().getHeader("Content-Disposition"))
                .contains("reporte-socios-").contains(".pdf");
        assertThat(resultado.getResponse().getContentAsByteArray()).startsWith("%PDF".getBytes(StandardCharsets.US_ASCII));
    }

    @Test
    void caja_convierteLasFechasIsoYElMetodo() throws Exception {
        when(iReporteService.reporteCaja(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), MetodoPago.YAPE))
                .thenReturn(null);

        mockMvc.perform(get("/api/reportes/caja?desde=2026-11-01&hasta=2026-11-30&metodo=YAPE"))
                .andExpect(status().isOk());

        Mockito.verify(iReporteService)
                .reporteCaja(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30), MetodoPago.YAPE);
    }
}
