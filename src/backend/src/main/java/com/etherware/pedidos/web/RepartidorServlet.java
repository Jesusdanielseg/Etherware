package com.etherware.pedidos.web;

import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.pedidos.dao.EntregaDAO;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Vista móvil del repartidor para consultar sus entregas y reportar su avance.
 */
@WebServlet("/repartidor/*")
public class RepartidorServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final EntregaDAO entregaDAO = new EntregaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response, RolSistema.REPARTIDOR)) {
            return;
        }
        try {
            Usuario usuario = SesionUtil.obtenerUsuario(request);
            request.setAttribute("entregas",
                    entregaDAO.listarPorRepartidor(usuario.getIdUsuario()));
            request.getRequestDispatcher("/WEB-INF/views/repartidor/entregas.jsp")
                    .forward(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar entregas del repartidor", ex);
            throw new ServletException("No fue posible consultar las entregas.", ex);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!SesionUtil.autorizado(request, response, RolSistema.REPARTIDOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        Usuario usuario = SesionUtil.obtenerUsuario(request);
        try {
            if ("/iniciar".equals(ruta)) {
                int idEntrega = Validador.enteroPositivo(
                        request.getParameter("idEntrega"), "entrega");
                entregaDAO.iniciarEntrega(idEntrega, usuario.getIdUsuario());
                Flash.exito(request, "Entrega marcada como EN CAMINO.");
            } else if ("/confirmar".equals(ruta)) {
                int idEntrega = Validador.enteroPositivo(
                        request.getParameter("idEntrega"), "entrega");
                entregaDAO.confirmarEntrega(idEntrega, usuario.getIdUsuario(),
                        request.getParameter("nombreRecibe"),
                        request.getParameter("nota"));
                Flash.exito(request, "Entrega confirmada como ENTREGADA.");
            } else if ("/novedad".equals(ruta)) {
                int idEntrega = Validador.enteroPositivo(
                        request.getParameter("idEntrega"), "entrega");
                boolean reprogramar = "REPROGRAMADO".equals(
                        request.getParameter("tipoNovedad"));
                entregaDAO.reportarNovedad(idEntrega, usuario.getIdUsuario(),
                        reprogramar, request.getParameter("novedad"));
                Flash.exito(request, reprogramar
                        ? "Entrega marcada como REPROGRAMADA."
                        : "Entrega marcada como FALLIDA.");
            } else {
                throw new IllegalArgumentException("Acción de entrega no válida.");
            }
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
        } catch (RuntimeException ex) {
            getServletContext().log("Error al actualizar entrega", ex);
            Flash.error(request, "No fue posible actualizar la entrega. Intenta nuevamente.");
        }
        response.sendRedirect(request.getContextPath() + "/repartidor/entregas");
    }
}
