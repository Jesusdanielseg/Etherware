package com.etherware.springboot.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/**
 * Pruebas unitarias de las validaciones compartidas de la aplicación.
 */
class ValidadorTest {

    @Test
    void nombrePersonaAceptaTildesYNormalizaEspacios() {
        assertEquals("María José Pérez", Validador.nombrePersona("  María José Pérez  ", "nombre"));
    }

    @Test
    void nombrePersonaRechazaDigitosEtiquetasHtmlYCaracteresEspeciales() {
        assertThrows(IllegalArgumentException.class,
                () -> Validador.nombrePersona("Cliente 1", "nombre"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.nombrePersona("<script>", "nombre"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.nombrePersona("Cliente @ correo", "nombre"));
    }

    @Test
    void requeridoRechazaVacioYExcedeLongitud() {
        assertThrows(IllegalArgumentException.class, () -> Validador.requerido("   ", "campo", 10));
        assertThrows(IllegalArgumentException.class, () -> Validador.requerido("123456", "campo", 5));
        assertEquals("Fresas", Validador.requerido("  Fresas  ", "campo", 10));
    }

    @Test
    void enteroPositivoAceptaYRechaza() {
        assertEquals(5, Validador.enteroPositivo("5", "cantidad"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.enteroPositivo("0", "cantidad"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.enteroPositivo("2.5", "cantidad"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.enteroPositivo("dos", "cantidad"));
    }

    @Test
    void enteroNoNegativoAceptaCero() {
        assertEquals(0, Validador.enteroNoNegativo("0", "stock"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.enteroNoNegativo("-1", "stock"));
    }

    @Test
    void decimalNoNegativoConvierteComaYRedondea() {
        assertEquals(new BigDecimal("12.35"), Validador.decimalNoNegativo("12,345", "precio"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.decimalNoNegativo("-0.01", "precio"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.decimalNoNegativo(" ", "precio"));
    }

    @Test
    void telefonoSoloConservaDigitos() {
        assertEquals("573001234567", Validador.telefono("+57 (300) 123-4567", "teléfono"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.telefono("12345", "teléfono"));
    }

    @Test
    void emailNormalizaYValidaOpcional() {
        assertEquals("cliente@ejemplo.com", Validador.email(" Cliente@Ejemplo.COM ", "correo"));
        assertNull(Validador.emailOpcional(" ", "correo"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.emailOpcional("correo-invalido", "correo"));
    }

    @Test
    void fechaOpcionalConvierteIso() {
        assertEquals(LocalDate.of(2026, 12, 18), Validador.fechaOpcional("2026-12-18", "fecha"));
        assertNull(Validador.fechaOpcional("", "fecha"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.fechaOpcional("18/12/2026", "fecha"));
    }

    @Test
    void opcionYContrasena() {
        assertEquals("ENTRADA", Validador.opcion("ENTRADA", "tipo", "ENTRADA", "SALIDA"));
        assertThrows(IllegalArgumentException.class,
                () -> Validador.opcion("AJUSTE", "tipo", "ENTRADA", "SALIDA"));
        assertNull(Validador.opcionOpcional("", "zona", "NORTE", "CENTRO", "SUR"));
        assertEquals("ClaveEjemplo2026", Validador.contrasena("ClaveEjemplo2026"));
        assertThrows(IllegalArgumentException.class, () -> Validador.contrasena("corta1"));
        assertThrows(IllegalArgumentException.class, () -> Validador.contrasena("solamenteletras"));
    }

    @Test
    void enteroOpcionalConvierteVacioANull() {
        assertNull(Validador.enteroOpcional(" "));
        assertEquals(12, Validador.enteroOpcional("12"));
        assertThrows(IllegalArgumentException.class, () -> Validador.enteroOpcional("abc"));
    }
}
