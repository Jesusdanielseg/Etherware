package com.etherware.seguridad.web;

import com.etherware.comun.util.SesionUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Cierra la sesión del usuario y redirige al formulario de inicio de sesión.
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        cerrarYRedirigir(request, response);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        cerrarYRedirigir(request, response);
    }

    private void cerrarYRedirigir(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        SesionUtil.cerrarSesion(request);
        response.sendRedirect(request.getContextPath() + "/login?cerrado=1");
    }
}
