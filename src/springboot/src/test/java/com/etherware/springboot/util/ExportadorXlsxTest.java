package com.etherware.springboot.util;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.Test;

/**
 * Pruebas del exportador de reportes de inventario a XLSX.
 */
class ExportadorXlsxTest {

    @Test
    void generaArchivoXlsxConHojasYContenidoEscapado() throws Exception {
        byte[] xlsx = ExportadorXlsx.generar(
                "Inventario diciembre",
                List.of("Producto", "Stock", "Valor"),
                List.of(List.of("Fresas & crema <especial>", "20", "$240.000")));

        assertNotNull(xlsx);
        assertTrue(xlsx.length > 200);
        boolean tieneHoja = false;
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(xlsx))) {
            ZipEntry entrada;
            while ((entrada = zip.getNextEntry()) != null) {
                if ("xl/worksheets/sheet1.xml".equals(entrada.getName())) {
                    tieneHoja = true;
                    String xml = new String(zip.readAllBytes(), StandardCharsets.UTF_8);
                    assertTrue(xml.contains("Fresas &amp; crema &lt;especial&gt;"));
                }
            }
        }
        assertTrue(tieneHoja);
    }

    @Test
    void validaDatosObligatorios() {
        assertThrows(IllegalArgumentException.class,
                () -> ExportadorXlsx.generar(" ", List.of("A"), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> ExportadorXlsx.generar("Reporte", List.of(), List.of()));
        assertThrows(IllegalArgumentException.class,
                () -> ExportadorXlsx.generar("Reporte", List.of("A"), null));
    }

    @Test
    void escapaYLimitaElNombreDeLaHoja() throws Exception {
        byte[] xlsx = ExportadorXlsx.generar(
                "Reporte/Inventario:Diciembre[2026]*?",
                List.of("Producto"),
                List.of());
        try (ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(xlsx))) {
            ZipEntry entrada;
            while ((entrada = zip.getNextEntry()) != null) {
                if ("xl/workbook.xml".equals(entrada.getName())) {
                    String xml = new String(zip.readAllBytes(), StandardCharsets.UTF_8);
                    assertTrue(xml.contains("name=\"ReporteInventarioDiciembre2026\""));
                }
            }
        }
    }
}
