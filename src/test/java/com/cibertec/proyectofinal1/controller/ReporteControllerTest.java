package com.cibertec.proyectofinal1.controller;

import com.cibertec.proyectofinal1.dto.response.MorosidadResponse;
import com.cibertec.proyectofinal1.dto.response.ReciboResponse;
import com.cibertec.proyectofinal1.enums.EstadoPago;
import com.cibertec.proyectofinal1.enums.MetodoPago;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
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

    @Test
    void morosidad_devuelveElResumenEnJson() throws Exception {
        when(iReporteService.morosidad()).thenReturn(MorosidadResponse.builder()
                .periodoActual("2026-12").deudaVencida(new BigDecimal("220.00")).sociosMorosos(2).build());

        MvcResult resultado = mockMvc.perform(get("/api/reportes/morosidad"))
                .andExpect(status().isOk())
                .andReturn();

        String cuerpo = resultado.getResponse().getContentAsString(StandardCharsets.UTF_8);
        assertThat(cuerpo).contains("\"periodoActual\":\"2026-12\"").contains("\"sociosMorosos\":2");
    }

    @Test
    void recibos_pasaLosFiltrosAlServicio() throws Exception {
        when(iReporteService.listarRecibos(any(), any(), any(), any(), any())).thenReturn(List.of());

        mockMvc.perform(get("/api/reportes/recibos")
                        .param("desde", "2026-11-01")
                        .param("hasta", "2026-11-30")
                        .param("metodo", "YAPE")
                        .param("estado", "ANULADO")
                        .param("busqueda", "ana"))
                .andExpect(status().isOk());

        verify(iReporteService).listarRecibos(LocalDate.of(2026, 11, 1), LocalDate.of(2026, 11, 30),
                MetodoPago.YAPE, EstadoPago.ANULADO, "ana");
    }

    @Test
    void reciboPdf_devuelveUnPdfConElNumeroEnElNombre() throws Exception {
        ReciboResponse recibo = ReciboResponse.builder().id(7).numero("R-000007").build();
        when(iReporteService.obtenerRecibo(7)).thenReturn(recibo);
        when(iReportePdfService.generarRecibo(recibo)).thenReturn("%PDF-prueba".getBytes(StandardCharsets.US_ASCII));

        MvcResult resultado = mockMvc.perform(get("/api/reportes/recibos/7/pdf"))
                .andExpect(status().isOk())
                .andReturn();

        assertThat(resultado.getResponse().getContentType()).isEqualTo(MediaType.APPLICATION_PDF_VALUE);
        assertThat(resultado.getResponse().getHeader("Content-Disposition")).contains("recibo-R-000007.pdf");
        assertThat(resultado.getResponse().getContentAsByteArray()).startsWith("%PDF".getBytes(StandardCharsets.US_ASCII));
    }

    @Test
    void recaudacionPorPeriodo_aceptaElRangoDeFechas() throws Exception {
        mockMvc.perform(get("/api/reportes/recaudacion/periodo")
                        .param("desde", "2026-01-01")
                        .param("hasta", "2026-12-15"))
                .andExpect(status().isOk());

        verify(iReporteService).recaudacionPorPeriodo(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 15));
    }
}
