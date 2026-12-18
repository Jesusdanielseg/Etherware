package com.etherware.springboot.util;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Validaciones de datos compartidas por los módulos. Los mensajes están redactados
 * para mostrarse directamente al usuario de la aplicación.
 */
public final class Validador {

    private static final Pattern PATRON_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PATRON_NOMBRE_PERSONA =
            Pattern.compile("^[A-Za-zÁÉÍÓÚáéíóúÑñÜü\\s'.-]{2,100}$");
    private static final Pattern PATRON_CARACTERES_PROHIBIDOS =
            Pattern.compile("[<>\\p{Cntrl}]");

    private Validador() {
        // Clase utilitaria.
    }

    /**
     * Valida un texto obligatorio, elimina espacios extremos y controla la longitud máxima.
     */
    public static String requerido(String valor, String campo, int longitudMaxima) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        if (limpio.length() > longitudMaxima) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " admite máximo " + longitudMaxima + " caracteres.");
        }
        if (PATRON_CARACTERES_PROHIBIDOS.matcher(limpio).find()) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " contiene caracteres no permitidos.");
        }
        return limpio;
    }

    /**
     * Valida un nombre de persona con letras, tildes, espacios y signos básicos.
     */
    public static String nombrePersona(String valor, String campo) {
        String limpio = requerido(valor, campo, 100);
        if (!PATRON_NOMBRE_PERSONA.matcher(limpio).matches()) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " solo admite letras, espacios, tildes, puntos y guiones.");
        }
        return limpio;
    }

    /**
     * Valida un texto opcional; devuelve null cuando llega vacío.
     */
    public static String opcional(String valor, String campo, int longitudMaxima) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            return null;
        }
        if (limpio.length() > longitudMaxima) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " admite máximo " + longitudMaxima + " caracteres.");
        }
        if (PATRON_CARACTERES_PROHIBIDOS.matcher(limpio).find()) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " contiene caracteres no permitidos.");
        }
        return limpio;
    }

    /**
     * Valida un número entero positivo mayor que cero.
     */
    public static int enteroPositivo(String valor, String campo) {
        try {
            int numero = Integer.parseInt(valor == null ? "" : valor.trim());
            if (numero <= 0) {
                throw new IllegalArgumentException("El campo " + campo + " debe ser mayor que cero.");
            }
            return numero;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe ser un número entero válido.");
        }
    }

    /**
     * Valida un número entero mayor o igual a cero.
     */
    public static int enteroNoNegativo(String valor, String campo) {
        try {
            int numero = Integer.parseInt(valor == null ? "" : valor.trim());
            if (numero < 0) {
                throw new IllegalArgumentException(
                        "El campo " + campo + " no puede ser negativo.");
            }
            return numero;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe ser un número entero válido.");
        }
    }

    /**
     * Valida un valor decimal no negativo.
     */
    public static BigDecimal decimalNoNegativo(String valor, String campo) {
        try {
            String limpio = valor == null ? "" : valor.trim();
            if (limpio.isEmpty()) {
                throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
            }
            BigDecimal numero = new BigDecimal(limpio.replace(',', '.'));
            if (numero.compareTo(BigDecimal.ZERO) < 0) {
                throw new IllegalArgumentException(
                        "El campo " + campo + " no puede ser negativo.");
            }
            return numero.setScale(2, java.math.RoundingMode.HALF_UP);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe ser un número decimal válido.");
        }
    }

    /**
     * Valida un teléfono y lo devuelve solo con dígitos. Admite entre 7 y 15 dígitos.
     */
    public static String telefono(String valor, String campo) {
        String limpio = requerido(valor, campo, 20);
        String soloDigitos = limpio.replaceAll("[\\s+()-]", "");
        if (!soloDigitos.matches("\\d{7,15}")) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe tener entre 7 y 15 dígitos numéricos.");
        }
        return soloDigitos;
    }

    /**
     * Valida un correo electrónico obligatorio.
     */
    public static String email(String valor, String campo) {
        String limpio = requerido(valor, campo, 120).toLowerCase();
        if (!PATRON_EMAIL.matcher(limpio).matches()) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe tener un formato de correo válido.");
        }
        return limpio;
    }

    /**
     * Valida un correo electrónico opcional; devuelve null cuando está vacío.
     */
    public static String emailOpcional(String valor, String campo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            return null;
        }
        if (limpio.length() > 120 || !PATRON_EMAIL.matcher(limpio).matches()) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe tener un formato de correo válido.");
        }
        return limpio.toLowerCase();
    }

    /**
     * Convierte una fecha ISO (yyyy-MM-dd) y valida el formato.
     */
    public static LocalDate fechaOpcional(String valor, String campo) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(limpio, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " debe tener una fecha válida con formato AAAA-MM-DD.");
        }
    }

    /**
     * Valida que una lista de códigos pertenezca a un conjunto permitido.
     */
    public static String opcion(String valor, String campo, String... permitidos) {
        String limpio = requerido(valor, campo, 50);
        for (String permitido : permitidos) {
            if (permitido.equals(limpio)) {
                return limpio;
            }
        }
        throw new IllegalArgumentException("El valor seleccionado en " + campo + " no es válido.");
    }

    /**
     * Valida que el valor sea una opción permitida o quede vacío (null).
     */
    public static String opcionOpcional(String valor, String campo, String... permitidos) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            return null;
        }
        return opcion(limpio, campo, permitidos);
    }

    /**
     * Valida una contraseña con longitud mínima y al menos letras y números.
     */
    public static String contrasena(String valor) {
        if (valor == null || valor.length() < 8 || valor.length() > 72) {
            throw new IllegalArgumentException(
                    "La contraseña debe tener entre 8 y 72 caracteres.");
        }
        if (!valor.matches(".*[A-Za-zÁÉÍÓÚáéíóúÑñ].*") || !valor.matches(".*\\d.*")) {
            throw new IllegalArgumentException(
                    "La contraseña debe incluir al menos una letra y un número.");
        }
        return valor;
    }

    /**
     * Convierte un parámetro numérico opcional.
     */
    public static Integer enteroOpcional(String valor) {
        String limpio = valor == null ? "" : valor.trim();
        if (limpio.isEmpty()) {
            return null;
        }
        try {
            return Integer.valueOf(limpio);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("El identificador recibido no es válido.");
        }
    }
}
