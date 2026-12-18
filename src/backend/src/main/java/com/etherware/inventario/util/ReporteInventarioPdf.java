package com.etherware.inventario.util;

import com.etherware.comun.util.Formato;
import com.etherware.inventario.modelo.FilaReporteInventario;
import com.etherware.inventario.modelo.ReporteInventario;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

/**
 * Exporta el reporte de inventario a un documento PDF con orientación horizontal.
 */
public final class ReporteInventarioPdf {

    private static final float MARGEN = 30f;
    private static final float ALTO_FILA = 15f;
    private static final float[] ANCHOS = {52f, 165f, 95f, 48f, 42f, 42f, 88f, 92f, 48f};
    private static final String[] TITULOS = {
        "Tipo", "Nombre", "Categoría", "Unidad", "Stock", "Mínimo",
        "Valor unitario", "Valor total", "Alerta"
    };
    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private ReporteInventarioPdf() {
        // Clase utilitaria.
    }

    /**
     * Genera el contenido binario del PDF del reporte.
     */
    public static byte[] generar(ReporteInventario reporte) {
        if (reporte == null) {
            throw new IllegalArgumentException("El reporte es obligatorio.");
        }
        PDFont normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
        PDFont negrita = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
        try (PDDocument documento = new PDDocument();
                ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            PDPage pagina = crearPagina(documento);
            PDPageContentStream contenido = new PDPageContentStream(documento, pagina);
            float y = dibujarEncabezado(contenido, negrita, normal, reporte);
            y = dibujarCabeceraTabla(contenido, negrita, y);

            for (FilaReporteInventario fila : reporte.getFilas()) {
                if (y < MARGEN + ALTO_FILA + 18) {
                    contenido.close();
                    pagina = crearPagina(documento);
                    contenido = new PDPageContentStream(documento, pagina);
                    y = dibujarEncabezado(contenido, negrita, normal, reporte);
                    y = dibujarCabeceraTabla(contenido, negrita, y);
                }
                dibujarFila(contenido, normal, fila, y);
                y -= ALTO_FILA;
            }

            if (y < MARGEN + 30) {
                contenido.close();
                pagina = crearPagina(documento);
                contenido = new PDPageContentStream(documento, pagina);
                y = dibujarEncabezado(contenido, negrita, normal, reporte);
            }
            contenido.setFont(negrita, 9);
            contenido.beginText();
            contenido.newLineAtOffset(MARGEN, y - 8);
            contenido.showText("Total de ítems: " + reporte.getFilas().size()
                    + "   |   Alertas de stock: " + reporte.getTotalAlertas()
                    + "   |   Valor total estimado: " + Formato.moneda(reporte.getValorTotal()));
            contenido.endText();
            contenido.close();
            documento.save(salida);
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el PDF del reporte.", ex);
        }
    }

    private static PDPage crearPagina(PDDocument documento) {
        PDPage pagina = new PDPage(new PDRectangle(PDRectangle.A4.getHeight(),
                PDRectangle.A4.getWidth()));
        documento.addPage(pagina);
        return pagina;
    }

    private static float dibujarEncabezado(PDPageContentStream contenido, PDFont negrita,
            PDFont normal, ReporteInventario reporte) throws IOException {
        float y = PDRectangle.A4.getWidth() - MARGEN;
        contenido.setFont(negrita, 16);
        contenido.beginText();
        contenido.newLineAtOffset(MARGEN, y);
        contenido.showText("Fresitas - Reporte de inventario y costos");
        contenido.endText();
        y -= 18;
        contenido.setFont(normal, 9);
        contenido.beginText();
        contenido.newLineAtOffset(MARGEN, y);
        String filtros = "Categoría: "
                + (reporte.getCategoria() == null ? "Todas" : reporte.getCategoria())
                + "   |   Actividad desde: "
                + (reporte.getDesdeTexto() == null ? "Sin límite" : reporte.getDesdeTexto())
                + "   |   hasta: "
                + (reporte.getHastaTexto() == null ? "Sin límite" : reporte.getHastaTexto());
        contenido.showText(recortar(filtros, normal, 9, 780));
        contenido.endText();
        y -= 13;
        contenido.beginText();
        contenido.newLineAtOffset(MARGEN, y);
        String generado = "Generado: " + reporte.getFechaGeneracion().format(FORMATO_FECHA_HORA);
        contenido.showText(generado);
        contenido.endText();
        return y - 15;
    }

    private static float dibujarCabeceraTabla(PDPageContentStream contenido, PDFont negrita,
            float y) throws IOException {
        float x = MARGEN;
        contenido.setFont(negrita, 8.5f);
        for (int i = 0; i < TITULOS.length; i++) {
            contenido.beginText();
            contenido.newLineAtOffset(x + 2, y);
            contenido.showText(recortar(TITULOS[i], negrita, 8.5f, ANCHOS[i] - 4));
            contenido.endText();
            x += ANCHOS[i];
        }
        contenido.setLineWidth(0.7f);
        contenido.moveTo(MARGEN, y - 4);
        contenido.lineTo(MARGEN + sumaAnchos(), y - 4);
        contenido.stroke();
        return y - ALTO_FILA;
    }

    private static void dibujarFila(PDPageContentStream contenido, PDFont normal,
            FilaReporteInventario fila, float y) throws IOException {
        String[] valores = {
            fila.getTipo(),
            fila.getNombre(),
            fila.getCategoria(),
            fila.getUnidad(),
            String.valueOf(fila.getStockActual()),
            String.valueOf(fila.getStockMinimo()),
            Formato.moneda(fila.getValorUnitario()),
            Formato.moneda(fila.getValorTotal()),
            fila.isAlerta() ? "STOCK BAJO" : "OK"
        };
        float x = MARGEN;
        contenido.setFont(normal, 8);
        for (int i = 0; i < valores.length; i++) {
            contenido.beginText();
            contenido.newLineAtOffset(x + 2, y);
            contenido.showText(recortar(valores[i] == null ? "" : valores[i], normal, 8,
                    ANCHOS[i] - 4));
            contenido.endText();
            x += ANCHOS[i];
        }
        contenido.setLineWidth(0.25f);
        contenido.moveTo(MARGEN, y - 4);
        contenido.lineTo(MARGEN + sumaAnchos(), y - 4);
        contenido.stroke();
    }

    private static float sumaAnchos() {
        float total = 0;
        for (float ancho : ANCHOS) {
            total += ancho;
        }
        return total;
    }

    private static String recortar(String texto, PDFont fuente, float tamano, float ancho) {
        String limpio = texto == null ? "" : texto.replace('\n', ' ').replace('\r', ' ');
        try {
            if (fuente.getStringWidth(limpio) / 1000f * tamano <= ancho) {
                return limpio;
            }
            String recorte = limpio;
            while (recorte.length() > 1
                    && fuente.getStringWidth(recorte + "...") / 1000f * tamano > ancho) {
                recorte = recorte.substring(0, recorte.length() - 1);
            }
            return recorte + "...";
        } catch (IOException ex) {
            return limpio.length() > 20 ? limpio.substring(0, 18) + "..." : limpio;
        }
    }
}
