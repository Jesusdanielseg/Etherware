package com.etherware.springboot.util;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Construye enlaces de WhatsApp Web/App con el mensaje codificado y respeta el límite
 * de 500 caracteres de la columna pedidos.enlace_whatsapp.
 */
public final class EnlaceWhatsApp {

    private static final int LONGITUD_MAXIMA_ENLACE = 500;

    private EnlaceWhatsApp() {
        // Clase utilitaria.
    }

    /**
     * Genera un enlace https://wa.me con el texto indicado.
     */
    public static String construir(String telefono, String mensaje) {
        String destino = normalizarTelefono(telefono);
        String texto = mensaje == null ? "" : mensaje.trim();
        String enlace = armarEnlace(destino, texto);
        if (enlace.length() <= LONGITUD_MAXIMA_ENLACE) {
            return enlace;
        }

        // Recorta el mensaje de forma progresiva para no superar el campo de base de datos.
        int inicio = 0;
        int fin = texto.length() - 1;
        String mejor = armarEnlace(destino, "");
        while (inicio <= fin) {
            int medio = (inicio + fin) / 2;
            String candidato = armarEnlace(destino, recortarTexto(texto, medio));
            if (candidato.length() <= LONGITUD_MAXIMA_ENLACE) {
                mejor = candidato;
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return mejor;
    }

    private static String armarEnlace(String telefono, String mensaje) {
        return "https://wa.me/" + telefono + "?text=" + codificar(mensaje);
    }

    private static String recortarTexto(String texto, int longitud) {
        if (longitud <= 0) {
            return "";
        }
        if (longitud >= texto.length()) {
            return texto;
        }
        String recorte = texto.substring(0, longitud);
        int ultimoEspacio = recorte.lastIndexOf(' ');
        if (ultimoEspacio > longitud * 7 / 10) {
            recorte = recorte.substring(0, ultimoEspacio);
        }
        return recorte + "...";
    }

    private static String codificar(String texto) {
        try {
            return URLEncoder.encode(texto, StandardCharsets.UTF_8.name()).replace("+", "%20");
        } catch (UnsupportedEncodingException ex) {
            throw new IllegalStateException("Codificación UTF-8 no disponible.", ex);
        }
    }

    private static String normalizarTelefono(String telefono) {
        String digitos = telefono == null ? "" : telefono.replaceAll("\\D", "");
        if (digitos.length() == 10 && digitos.startsWith("3")) {
            return "57" + digitos;
        }
        return digitos;
    }
}
