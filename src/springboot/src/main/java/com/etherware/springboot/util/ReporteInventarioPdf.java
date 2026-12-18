package com.etherware.springboot.util;

import com.etherware.springboot.dto.Respuestas.FilaReporte;
import com.etherware.springboot.dto.Respuestas.ReporteInventario;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/**
 * Genera el reporte de inventario en PDF con orientación horizontal.
 */
public final class ReporteInventarioPdf {

    private ReporteInventarioPdf() {
    }

    /** Construye el documento PDF a partir del reporte consolidado. */
    public static byte[] generar(ReporteInventario reporte) {
        if (reporte == null) {
            throw new IllegalArgumentException("Los datos del reporte son obligatorios.");
        }
        PDType1Font normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDType1Font negrita = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        try (PDDocument documento = new PDDocument();
                ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            PDPage pagina = nuevaPagina(documento);
            PDRectangle tamano = pagina.getMediaBox();
            float margen = 32f;
            float ancho = tamano.getWidth() - margen * 2;
            float[] columnas = {55f, 130f, 88f, 58f, 46f, 46f, 85f, 95f, 55f};
            String[] encabezados = {"Tipo", "Nombre", "Categoría", "Unidad", "Stock",
                    "Mínimo", "Valor unitario", "Valor total", "Alerta"};
            float y = dibujarCabecera(documento, pagina, normal, negrita, margen, ancho,
                    tamano.getHeight(), reporte);
            float[] x = new float[columnas.length];
            float acumulado = margen;
            for (int i = 0; i < columnas.length; i++) {
                x[i] = acumulado;
                acumulado += columnas[i];
            }
            PDPageContentStream contenido = new PDPageContentStream(documento, pagina,
                    PDPageContentStream.AppendMode.APPEND, true, true);
            try {
                y -= 16f;
                for (int i = 0; i < encabezados.length; i++) {
                    texto(contenido, negrita, 8f, x[i], y, encabezados[i]);
                }
                y -= 12f;
                contenido.setLineWidth(0.6f);
                contenido.moveTo(margen, y);
                contenido.lineTo(margen + ancho, y);
                contenido.stroke();
                y -= 14f;
                for (FilaReporte fila : reporte.filas()) {
                    if (y < 42f) {
                        contenido.close();
                        pagina = nuevaPagina(documento);
                        y = pagina.getMediaBox().getHeight() - margen;
                        contenido = new PDPageContentStream(documento, pagina,
                                PDPageContentStream.AppendMode.APPEND, true, true);
                        for (int i = 0; i < encabezados.length; i++) {
                            texto(contenido, negrita, 8f, x[i], y, encabezados[i]);
                        }
                        y -= 14f;
                    }
                    String[] celdas = {fila.tipo(), fila.nombre(), fila.categoria(),
                            fila.unidad(), String.valueOf(fila.stockActual()),
                            String.valueOf(fila.stockMinimo()), fila.valorUnitarioTexto(),
                            fila.valorTotalTexto(), fila.alerta() ? "Sí" : "No"};
                    float[] anchos = new float[columnas.length];
                    for (int i = 0; i < columnas.length; i++) {
                        anchos[i] = columnas[i] - 4f;
                    }
                    for (int i = 0; i < celdas.length; i++) {
                        texto(contenido, fila.alerta() && i == 8 ? negrita : normal, 8f,
                                x[i], y, recortar(celdas[i], anchos[i], 8f));
                    }
                    y -= 13f;
                }
                y -= 4f;
                contenido.moveTo(margen, y);
                contenido.lineTo(margen + ancho, y);
                contenido.stroke();
                y -= 16f;
                texto(contenido, negrita, 10f, margen, y, "Total consolidado: "
                        + reporte.valorTotalTexto() + "   |   Alertas de stock: "
                        + reporte.totalAlertas());
                if (reporte.filas().isEmpty()) {
                    y -= 18f;
                    texto(contenido, normal, 9f, margen, y,
                            "No hay productos o insumos para los filtros seleccionados.");
                }
            } finally {
                contenido.close();
            }
            documento.save(salida);
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el reporte PDF.", ex);
        }
    }

    private static PDPage nuevaPagina(PDDocument documento) {
        PDRectangle horizontal = new PDRectangle(PDRectangle.A4.getHeight(),
                PDRectangle.A4.getWidth());
        PDPage pagina = new PDPage(horizontal);
        documento.addPage(pagina);
        return pagina;
    }

    private static float dibujarCabecera(PDDocument documento, PDPage pagina, PDType1Font normal,
            PDType1Font negrita, float margen, float ancho, float alto,
            ReporteInventario reporte) throws IOException {
        float y = alto - margen;
        try (PDPageContentStream contenido = new PDPageContentStream(documento, pagina,
                PDPageContentStream.AppendMode.APPEND, true, true)) {
            texto(contenido, negrita, 16f, margen, y, "Fresitas · Reporte de inventario");
            y -= 18f;
            String filtros = "Generado: " + reporte.fechaGeneracionTexto()
                    + "   |   Categoría: "
                    + (reporte.categoria() == null || reporte.categoria().isBlank()
                            ? "Todas" : reporte.categoria())
                    + "   |   Desde: "
                    + (reporte.desdeTexto() == null ? "Sin límite" : reporte.desdeTexto())
                    + "   |   Hasta: "
                    + (reporte.hastaTexto() == null ? "Sin límite" : reporte.hastaTexto());
            texto(contenido, normal, 9f, margen, y, recortar(filtros, ancho, 9f));
        }
        return y;
    }

    private static void texto(PDPageContentStream contenido, PDType1Font fuente, float tamano,
            float x, float y, String valor) throws IOException {
        contenido.beginText();
        contenido.setFont(fuente, tamano);
        contenido.newLineAtOffset(x, y);
        contenido.showText(valor == null ? "" : valor);
        contenido.endText();
    }

    private static String recortar(String valor, float ancho, float tamano) throws IOException {
        if (valor == null) {
            return "";
        }
        PDType1Font fuente = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        String texto = valor;
        while (fuente.getStringWidth(texto) / 1000f * tamano > ancho && texto.length() > 1) {
            texto = texto.substring(0, texto.length() - 1);
        }
        return texto;
    }
}
