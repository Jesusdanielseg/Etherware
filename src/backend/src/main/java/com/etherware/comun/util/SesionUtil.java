package com.etherware.comun.util;

import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/**
 * Utilidades para guardar, consultar y cerrar la sesión autenticada.
 */
public final class SesionUtil {

    public static final String ATRIBUTO_USUARIO = "usuarioSesion";

    private SesionUtil() {
        // Clase utilitaria.
    }

    /**
     * Devuelve el usuario autenticado de la sesión actual, o null si no ha iniciado sesión.
     */
    public static Usuario obtenerUsuario(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return null;
        }
        Object valor = sesion.getAttribute(ATRIBUTO_USUARIO);
        return valor instanceof Usuario ? (Usuario) valor : null;
    }

    /**
     * Guarda el usuario en la sesión y renueva el identificador para evitar fijación de sesión.
     */
    public static void guardarUsuario(HttpServletRequest request, Usuario usuario) {
        HttpSession sesion = request.getSession(true);
        if (!sesion.isNew()) {
            request.changeSessionId();
        }
        sesion.setAttribute(ATRIBUTO_USUARIO, usuario);
    }

    /**
     * Invalida la sesión actual.
     */
    public static void cerrarSesion(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }

    /**
     * Verifica que el usuario autenticado tenga alguno de los roles requeridos.
     */
    public static boolean tieneRol(HttpServletRequest request, RolSistema... roles) {
        Usuario usuario = obtenerUsuario(request);
        return usuario != null && usuario.isActivo() && usuario.tieneRol(roles);
    }

    /**
     * Envía 403 y devuelve false cuando el usuario no está autorizado para la operación.
     */
    public static boolean autorizado(
            HttpServletRequest request, HttpServletResponse response, RolSistema... roles)
            throws IOException {
        if (tieneRol(request, roles)) {
            return true;
        }
        response.sendError(HttpServletResponse.SC_FORBIDDEN,
                "No tienes permisos para realizar esta operación.");
        return false;
    }

    /**
     * Dirección inicial del portal privado según el rol del usuario.
     */
    public static String rutaInicio(Usuario usuario) {
        if (usuario == null) {
            return "/login";
        }
        switch (RolSistema.desdeId(usuario.getIdRol())) {
            case ADMINISTRADOR:
                return "/dashboard";
            case BODEGA:
                return "/inventario/productos";
            case COORDINADOR:
                return "/pedidos";
            case VENDEDOR:
                return "/pedidos";
            case REPARTIDOR:
                return "/repartidor/entregas";
            default:
                return "/login";
        }
    }
}
