package com.etherware.dashboard.web;

import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.dashboard.dao.DashboardDAO;
import com.etherware.seguridad.modelo.RolSistema;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Tablero administrativo con indicadores de ventas, inventario, leads y entregas.
 */
@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final DashboardDAO dashboardDAO = new DashboardDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response, RolSistema.ADMINISTRADOR)) {
            return;
        }
        String desdeTexto = request.getParameter("desde");
        String hastaTexto = request.getParameter("hasta");
        LocalDate desde = null;
        LocalDate hasta = null;
        try {
            desde = Validador.fechaOpcional(desdeTexto, "fecha inicial");
            hasta = Validador.fechaOpcional(hastaTexto, "fecha final");
            if (desde != null && hasta != null && desde.isAfter(hasta)) {
                throw new IllegalArgumentException(
                        "La fecha inicial no puede ser posterior a la fecha final.");
            }
            request.setAttribute("resumen", dashboardDAO.generar(desde, hasta));
        } catch (IllegalArgumentException ex) {
            request.setAttribute("errorFechas", ex.getMessage());
            request.setAttribute("resumen", dashboardDAO.generar(null, null));
        } catch (RuntimeException ex) {
            throw new ServletException("No fue posible generar el tablero.", ex);
        }
        request.setAttribute("desde", desdeTexto);
        request.setAttribute("hasta", hastaTexto);
        request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
    }
}
