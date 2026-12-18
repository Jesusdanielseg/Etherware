package com.etherware.comun.web;

import com.etherware.comun.util.SesionUtil;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Filtro transversal: codifica peticiones en UTF-8, agrega cabeceras de seguridad y
 * restringe las rutas privadas según el rol interno del usuario.
 */
@WebFilter("/*")
public class FiltroAplicacion implements Filter {

    @Override
    public void doFilter(ServletRequest solicitud, ServletResponse respuesta, FilterChain cadena)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) solicitud;
        HttpServletResponse response = (HttpServletResponse) respuesta;

        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setHeader("X-Frame-Options", "SAMEORIGIN");
        response.setHeader("Referrer-Policy", "same-origin");

        String contexto = request.getContextPath();
        String ruta = request.getRequestURI().substring(contexto.length());
        if (ruta.isEmpty()) {
            ruta = "/";
        }

        if (esRutaPublica(ruta)) {
            cadena.doFilter(request, response);
            return;
        }

        Usuario usuario = SesionUtil.obtenerUsuario(request);
        if (usuario == null || !usuario.isActivo()) {
            response.sendRedirect(contexto + "/login");
            return;
        }

        if (esRutaPrivadaYNoAutorizada(ruta, usuario)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tienes permisos para acceder a esta sección.");
            return;
        }

        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        cadena.doFilter(request, response);
    }

    private boolean esRutaPublica(String ruta) {
        return "/".equals(ruta)
                || "/index.jsp".equals(ruta)
                || "/login".equals(ruta)
                || "/logout".equals(ruta)
                || "/catalogo".equals(ruta)
                || "/carrito".equals(ruta)
                || "/checkout".equals(ruta)
                || "/checkout/confirmacion".equals(ruta)
                || ruta.startsWith("/assets/")
                || "/favicon.ico".equals(ruta);
    }

    private boolean esRutaPrivadaYNoAutorizada(String ruta, Usuario usuario) {
        if (ruta.startsWith("/dashboard") || ruta.startsWith("/usuarios")) {
            return !usuario.tieneRol(RolSistema.ADMINISTRADOR);
        }
        if (ruta.startsWith("/inventario")) {
            return !usuario.tieneRol(RolSistema.ADMINISTRADOR, RolSistema.BODEGA);
        }
        if (ruta.startsWith("/pedidos")) {
            return !usuario.tieneRol(
                    RolSistema.ADMINISTRADOR, RolSistema.COORDINADOR, RolSistema.VENDEDOR);
        }
        if (ruta.startsWith("/crm")) {
            return !usuario.tieneRol(RolSistema.ADMINISTRADOR, RolSistema.VENDEDOR);
        }
        if (ruta.startsWith("/repartidor")) {
            return !usuario.tieneRol(RolSistema.REPARTIDOR);
        }
        return false;
    }
}
