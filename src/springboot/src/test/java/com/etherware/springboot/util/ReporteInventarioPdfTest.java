package com.etherware.springboot.util;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.etherware.springboot.dto.Respuestas.FilaReporte;
import com.etherware.springboot.dto.Respuestas.ReporteInventario;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de la generación del reporte PDF de inventario.
 */
class ReporteInventarioPdfTest {

    @Test
    void generaPdfValidoConFilasYAlertas() {
        FilaReporte fila = new FilaReporte("Producto", "Fresas con crema", "Postres", "Unidad",
                18, 5, new BigDecimal("12000"), new BigDecimal("216000"), false,
                "$ 12.000", "$ 216.000");
        ReporteInventario reporte = new ReporteInventario(
                "2026-12-19T10:00", "19/12/2026 10:00", null, null, null,
                "Sin límite", "Sin límite", List.of(fila), 1,
                new BigDecimal("216000"), "$ 216.000");

        byte[] pdf = ReporteInventarioPdf.generar(reporte);

        assertTrue(pdf.length > 500);
        String cabecera = new String(pdf, 0, 5, StandardCharsets.ISO_8859_1);
        assertTrue(cabecera.startsWith("%PDF-"));
    }

    @Test
    void generaPdfSinFilas() {
        ReporteInventario reporte = new ReporteInventario(
                "2026-12-19T10:00", "19/12/2026 10:00", "Postres", "2026-12-01", "2026-12-19",
                "01/12/2026", "19/12/2026", List.of(), 0,
                BigDecimal.ZERO, "$ 0");

        byte[] pdf = ReporteInventarioPdf.generar(reporte);

        assertTrue(pdf.length > 500);
        assertTrue(new String(pdf, 0, 5, StandardCharsets.ISO_8859_1).startsWith("%PDF-"));
    }

    @Test
    void rechazaReporteNulo() {
        assertThrows(IllegalArgumentException.class, () -> ReporteInventarioPdf.generar(null));
    }
}
