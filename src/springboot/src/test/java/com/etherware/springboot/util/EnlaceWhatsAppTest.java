package com.etherware.springboot.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Pruebas de la construcción de enlaces de WhatsApp.
 */
class EnlaceWhatsAppTest {

    @Test
    void construyeEnlaceConMensajeCodificado() {
        String enlace = EnlaceWhatsApp.construir("+57 300 123 4567", "Hola Fresitas, quiero mi pedido");
        assertEquals("https://wa.me/573001234567?text=Hola%20Fresitas%2C%20quiero%20mi%20pedido", enlace);
    }

    @Test
    void agregaIndicativoAUnCelularColombianoDeDiezDigitos() {
        String enlace = EnlaceWhatsApp.construir("3001234567", "Pedido");
        assertTrue(enlace.startsWith("https://wa.me/573001234567?text="));
    }

    @Test
    void respetaLimiteDeCaracteresRecortandoElMensaje() {
        String largo = "Producto de prueba ".repeat(80);
        String enlace = EnlaceWhatsApp.construir("573001234567", largo);
        assertTrue(enlace.length() <= 500, "Longitud: " + enlace.length());
        assertTrue(enlace.endsWith("..."));
        assertTrue(enlace.startsWith("https://wa.me/573001234567?text="));
        assertFalse(enlace.contains(" "));
    }
}
