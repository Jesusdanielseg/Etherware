package com.etherware.springboot.util;

/**
 * Parámetros generales del negocio configurables por variables de entorno.
 */
public final class ConfiguracionNegocio {

    private static final String TELEFONO_POR_DEFECTO = "573001234567";

    private ConfiguracionNegocio() {
        // Clase utilitaria.
    }

    /**
     * Número de WhatsApp de Fresitas al que llegan los pedidos del catálogo.
     */
    public static String telefonoWhatsApp() {
        String valor = System.getProperty("etherware.whatsapp");
        if (valor == null || valor.isBlank()) {
            valor = System.getenv("ETHERWARE_WHATSAPP");
        }
        if (valor == null || valor.isBlank()) {
            valor = System.getenv("ETHERWARE_WHATSAPP_NUMERO");
        }
        return valor == null || valor.isBlank() ? TELEFONO_POR_DEFECTO : valor.trim();
    }
}
