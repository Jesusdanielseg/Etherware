package com.etherware.comun.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * Administra mensajes temporales de éxito o error en la sesión del usuario.
 */
public final class Flash {

    private static final String CLAVE_EXITO = "flashExito";
    private static final String CLAVE_ERROR = "flashError";

    private Flash() {
        // Clase utilitaria.
    }

    public static void exito(HttpServletRequest request, String mensaje) {
        request.getSession(true).setAttribute(CLAVE_EXITO, mensaje);
    }

    public static void error(HttpServletRequest request, String mensaje) {
        request.getSession(true).setAttribute(CLAVE_ERROR, mensaje);
    }

    public static String leerExito(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return null;
        }
        Object valor = sesion.getAttribute(CLAVE_EXITO);
        sesion.removeAttribute(CLAVE_EXITO);
        return valor == null ? null : valor.toString();
    }

    public static String leerError(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return null;
        }
        Object valor = sesion.getAttribute(CLAVE_ERROR);
        sesion.removeAttribute(CLAVE_ERROR);
        return valor == null ? null : valor.toString();
    }
}
