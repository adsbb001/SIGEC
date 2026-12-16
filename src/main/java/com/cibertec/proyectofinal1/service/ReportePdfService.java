package com.cibertec.proyectofinal1.service;

import com.cibertec.proyectofinal1.dto.response.ReciboResponse;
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
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportePdfService implements IReportePdfService {

    private static final String PLANTILLA_RECIBO = "reportes/recibo.jrxml";
    private static final Locale LOCALE_PERU = Locale.forLanguageTag("es-PE");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // La plantilla se compila una sola vez, en el primer uso
    private volatile JasperReport plantillaRecibo;

    @Override
    public byte[] generarRecibo(ReciboResponse recibo) {
        try {
            JasperPrint impresion = JasperFillManager.fillReport(
                    plantilla(),
                    parametros(recibo),
                    new JRBeanCollectionDataSource(recibo.getLineas()));
            return JasperExportManager.exportReportToPdf(impresion);
        } catch (JRException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "No se pudo generar el PDF del recibo: " + ex.getMessage(), ex);
        }
    }

    private JasperReport plantilla() {
        JasperReport compilada = plantillaRecibo;
        if (compilada == null) {
            try (InputStream entrada = new ClassPathResource(PLANTILLA_RECIBO).getInputStream()) {
                compilada = JasperCompileManager.compileReport(entrada);
                plantillaRecibo = compilada;
            } catch (IOException | JRException ex) {
                throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                        "No se pudo compilar la plantilla " + PLANTILLA_RECIBO + ": " + ex.getMessage(), ex);
            }
        }
        return compilada;
    }

    private Map<String, Object> parametros(ReciboResponse recibo) {
        boolean sinSocio = recibo.getSocios() == null || recibo.getSocios().isEmpty();

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("numero", recibo.getNumero());
        parametros.put("fecha", recibo.getFecha().format(FORMATO_FECHA));
        parametros.put("socio", sinSocio ? "Asociación"
                : recibo.getSocios().stream().map(ReciboResponse.SocioDatos::getNombres)
                .collect(Collectors.joining(", ")));
        parametros.put("documento", sinSocio ? "—"
                : recibo.getSocios().stream().map(ReciboResponse.SocioDatos::getDocumento)
                .collect(Collectors.joining(", ")));
        parametros.put("cajero", recibo.getCajero());
        parametros.put("metodo", etiqueta(recibo.getMetodo()));
        parametros.put("estado", etiqueta(recibo.getEstado()));
        parametros.put("anulado", "ANULADO".equals(recibo.getEstado().name()));
        parametros.put("motivoAnulacion", recibo.getMotivoAnulacion());
        parametros.put("total", recibo.getTotal());
        parametros.put(JRParameter.REPORT_LOCALE, LOCALE_PERU);
        return parametros;
    }

    private String etiqueta(Enum<?> valor) {
        String nombre = valor.name();
        return nombre.charAt(0) + nombre.substring(1).toLowerCase();
    }
}
