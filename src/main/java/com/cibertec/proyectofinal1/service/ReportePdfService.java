package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.ReporteResponse;
import com.cibertec.proyectofinal1.enums.TipoReporte;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ReportePdfService implements IReportePdfService {

    private static final Locale LOCALE_PERU = Locale.forLanguageTag("es-PE");

    private final Map<TipoReporte, JasperReport> plantillas = new ConcurrentHashMap<>();

    @Override
    public byte[] generar(TipoReporte tipo, ReporteResponse<?> reporte) {
        JasperReport plantilla = plantillas.computeIfAbsent(tipo, this::compilar);
        try {
            JasperPrint impresion = JasperFillManager.fillReport(
                    plantilla,
                    parametros(reporte),
                    new JRBeanCollectionDataSource(reporte.getFilas()));
            return JasperExportManager.exportReportToPdf(impresion);
        } catch (JRException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo generar el PDF del reporte: " + ex.getMessage(), ex);
        }
    }

    private JasperReport compilar(TipoReporte tipo) {
        try (InputStream entrada = new ClassPathResource(tipo.getPlantilla()).getInputStream()) {
            return JasperCompileManager.compileReport(entrada);
        } catch (IOException | JRException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo compilar la plantilla " + tipo.getPlantilla() + ": " + ex.getMessage(), ex);
        }
    }

    private Map<String, Object> parametros(ReporteResponse<?> reporte) {
        Map<String, Object> parametros = new HashMap<>();
        if (reporte.getResumen() != null) {
            parametros.putAll(reporte.getResumen());
        }
        parametros.put("titulo", reporte.getTitulo());
        parametros.put("filtros", reporte.getFiltros());
        parametros.put("generadoEn", reporte.getGeneradoEn());
        parametros.put(JRParameter.REPORT_LOCALE, LOCALE_PERU);
        return parametros;
    }
}
