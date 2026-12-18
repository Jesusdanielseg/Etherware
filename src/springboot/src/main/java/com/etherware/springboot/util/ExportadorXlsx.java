package com.etherware.springboot.util;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

/**
 * Genera libros de Excel (.xlsx) sencillos usando el formato OOXML y las clases de
 * compresión estándar de Java, sin dependencias externas adicionales.
 */
public final class ExportadorXlsx {

    private ExportadorXlsx() {
        // Clase utilitaria.
    }

    /**
     * Construye un archivo XLSX de una hoja con encabezados y filas de texto.
     */
    public static byte[] generar(
            String nombreHoja, List<String> encabezados, List<List<String>> filas) {
        validar(nombreHoja, encabezados, filas);
        try {
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            try (ZipOutputStream zip = new ZipOutputStream(salida, StandardCharsets.UTF_8)) {
                escribir(zip, "[Content_Types].xml", contentTypes());
                escribir(zip, "_rels/.rels", relacionesRaiz());
                escribir(zip, "xl/workbook.xml", libroTrabajo(nombreHoja));
                escribir(zip, "xl/_rels/workbook.xml.rels", relacionesLibro());
                escribir(zip, "xl/styles.xml", estilos());
                escribir(zip, "xl/worksheets/sheet1.xml", hoja(encabezados, filas));
            }
            return salida.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo generar el archivo XLSX.", ex);
        }
    }

    private static void validar(String nombreHoja, List<String> encabezados,
            List<List<String>> filas) {
        if (nombreHoja == null || nombreHoja.isBlank()) {
            throw new IllegalArgumentException("El nombre de la hoja es obligatorio.");
        }
        if (encabezados == null || encabezados.isEmpty()) {
            throw new IllegalArgumentException("El reporte no tiene encabezados.");
        }
        if (filas == null) {
            throw new IllegalArgumentException("Las filas del reporte son obligatorias.");
        }
    }

    private static void escribir(ZipOutputStream zip, String nombre, String contenido)
            throws IOException {
        zip.putNextEntry(new ZipEntry(nombre));
        zip.write(contenido.getBytes(StandardCharsets.UTF_8));
        zip.closeEntry();
    }

    private static String contentTypes() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                + "</Types>";
    }

    private static String relacionesRaiz() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>";
    }

    private static String relacionesLibro() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                + "</Relationships>";
    }

    private static String libroTrabajo(String nombreHoja) {
        String hoja = escaparXml(nombreHoja.replaceAll("[\\\\/?*\\[\\]:]", "").trim());
        if (hoja.isEmpty()) {
            hoja = "Reporte";
        }
        if (hoja.length() > 31) {
            hoja = hoja.substring(0, 31);
        }
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" "
                + "xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets><sheet name=\"" + hoja + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
                + "</workbook>";
    }

    private static String estilos() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"2\">"
                + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "</fonts>"
                + "<fills count=\"2\"><fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill></fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"2\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"
                + "</cellXfs></styleSheet>";
    }

    private static String hoja(List<String> encabezados, List<List<String>> filas) {
        StringBuilder xml = new StringBuilder(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>"
                + "<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<sheetViews><sheetView workbookViewId=\"0\"/></sheetViews>"
                + "<sheetData>");
        int numeroFila = 1;
        xml.append("<row r=\"").append(numeroFila).append("\">");
        for (int columna = 0; columna < encabezados.size(); columna++) {
            agregarCelda(xml, numeroFila, columna, encabezados.get(columna), true);
        }
        xml.append("</row>");
        for (List<String> fila : filas) {
            numeroFila++;
            xml.append("<row r=\"").append(numeroFila).append("\">");
            for (int columna = 0; columna < fila.size(); columna++) {
                agregarCelda(xml, numeroFila, columna, fila.get(columna), false);
            }
            xml.append("</row>");
        }
        xml.append("</sheetData></worksheet>");
        return xml.toString();
    }

    private static void agregarCelda(StringBuilder xml, int fila, int columna, String valor,
            boolean encabezado) {
        String referencia = letraColumna(columna) + fila;
        xml.append("<c r=\"").append(referencia).append("\" t=\"inlineStr\"");
        if (encabezado) {
            xml.append(" s=\"1\"");
        }
        xml.append("><is><t xml:space=\"preserve\">")
                .append(escaparXml(valor == null ? "" : valor))
                .append("</t></is></c>");
    }

    private static String letraColumna(int indice) {
        StringBuilder letras = new StringBuilder();
        int actual = indice;
        do {
            letras.insert(0, (char) ('A' + (actual % 26)));
            actual = actual / 26 - 1;
        } while (actual >= 0);
        return letras.toString();
    }

    private static String escaparXml(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
