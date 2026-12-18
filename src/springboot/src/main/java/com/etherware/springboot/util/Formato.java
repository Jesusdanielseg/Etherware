package com.etherware.springboot.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilidades de formato para moneda, fechas y valores mostrados en las vistas.
 */
public final class Formato {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_FECHA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formato() {
        // Clase utilitaria.
    }

    /**
     * Formatea un valor monetario en pesos colombianos.
     */
    public static String moneda(BigDecimal valor) {
        BigDecimal seguro = valor == null ? BigDecimal.ZERO : valor;
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols(Locale.forLanguageTag("es-CO"));
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        DecimalFormat formato = new DecimalFormat("$#,##0.##", simbolos);
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return formato.format(seguro);
    }

    /**
     * Formatea una fecha como dd/MM/yyyy.
     */
    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FORMATO_FECHA.format(fecha);
    }

    /**
     * Formatea una fecha y hora como dd/MM/yyyy HH:mm.
     */
    public static String fechaHora(LocalDateTime fecha) {
        return fecha == null ? "" : FORMATO_FECHA_HORA.format(fecha);
    }
}
