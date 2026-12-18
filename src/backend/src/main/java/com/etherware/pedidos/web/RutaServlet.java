package com.etherware.pedidos.web;

import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.pedidos.dao.EntregaDAO;
import com.etherware.pedidos.dao.RutaDAO;
import com.etherware.pedidos.modelo.Ruta;
import com.etherware.seguridad.dao.UsuarioDAO;
import com.etherware.seguridad.modelo.RolSistema;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Programa rutas de reparto por repartidor y permite ordenar sus paradas de visita.
 */
@WebServlet("/pedidos/rutas/*")
public class RutaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final RutaDAO rutaDAO = new RutaDAO();
    private final EntregaDAO entregaDAO = new EntregaDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.COORDINADOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        try {
            if ("/ver".equals(ruta)) {
                Integer id = Validador.enteroOpcional(request.getParameter("id"));
                if (id == null) {
                    throw new IllegalArgumentException("Selecciona una ruta válida.");
                }
                Ruta encontrada = rutaDAO.buscarPorId(id);
                if (encontrada == null) {
                    throw new IllegalArgumentException("La ruta solicitada no existe.");
                }
                request.setAttribute("ruta", encontrada);
                request.setAttribute("entregasRuta", entregaDAO.listarPorRuta(id));
                request.setAttribute("entregasDisponibles",
                        entregaDAO.listarDisponiblesParaRuta(encontrada.getIdUsuario()));
                request.getRequestDispatcher("/WEB-INF/views/pedidos/ruta-detalle.jsp")
                        .forward(request, response);
                return;
            }
            request.setAttribute("rutas", rutaDAO.listar());
            request.setAttribute("repartidores", usuarioDAO.listarRepartidoresActivos());
            request.getRequestDispatcher("/WEB-INF/views/pedidos/rutas.jsp")
                    .forward(request, response);
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/pedidos/rutas");
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar rutas", ex);
            Flash.error(request, "No fue posible consultar las rutas.");
            response.sendRedirect(request.getContextPath() + "/pedidos/rutas");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.COORDINADOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        String idRutaTexto = request.getParameter("idRuta");
        try {
            if ("/crear".equals(ruta)) {
                int idRepartidor = Validador.enteroPositivo(
                        request.getParameter("idRepartidor"), "repartidor");
                String nombre = Validador.requerido(
                        request.getParameter("nombre"), "nombre de la ruta", 100);
                LocalDate fecha = Validador.fechaOpcional(
                        request.getParameter("fecha"), "fecha de la ruta");
                if (fecha == null) {
                    throw new IllegalArgumentException("La fecha de la ruta es obligatoria.");
                }
                int idNuevaRuta = rutaDAO.crearRuta(idRepartidor, nombre, fecha);
                Flash.exito(request, "Ruta creada correctamente.");
                response.sendRedirect(request.getContextPath()
                        + "/pedidos/rutas/ver?id=" + idNuevaRuta);
                return;
            }
            int idRuta = Validador.enteroPositivo(idRutaTexto, "ruta");
            if ("/agregar".equals(ruta)) {
                String[] seleccionadas = request.getParameterValues("idEntrega");
                List<Integer> ids = new ArrayList<>();
                if (seleccionadas != null) {
                    for (String valor : seleccionadas) {
                        ids.add(Validador.enteroPositivo(valor, "entrega"));
                    }
                }
                rutaDAO.agregarEntregas(idRuta, ids);
                Flash.exito(request, "Entregas agregadas a la ruta en el orden indicado.");
            } else if ("/ordenar".equals(ruta)) {
                Map<Integer, Integer> ordenes = new LinkedHashMap<>();
                for (Map.Entry<String, String[]> entrada : request.getParameterMap().entrySet()) {
                    if (entrada.getKey().startsWith("orden_")) {
                        String idTexto = entrada.getKey().substring("orden_".length());
                        String valor = entrada.getValue().length == 0
                                ? "" : entrada.getValue()[0].trim();
                        if (!valor.isEmpty()) {
                            int idEntrega = Validador.enteroPositivo(idTexto, "entrega");
                            int orden = Validador.enteroPositivo(
                                    valor, "orden de visita");
                            ordenes.put(idEntrega, orden);
                        }
                    }
                }
                rutaDAO.reordenarEntregas(idRuta, ordenes);
                Flash.exito(request, "Orden de visitas actualizado correctamente.");
            } else {
                throw new IllegalArgumentException("Acción de rutas no válida.");
            }
            response.sendRedirect(request.getContextPath()
                    + "/pedidos/rutas/ver?id=" + idRuta);
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            redirigir(request, response, ruta, idRutaTexto);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al procesar ruta", ex);
            Flash.error(request, "No fue posible completar la operación sobre la ruta.");
            redirigir(request, response, ruta, idRutaTexto);
        }
    }

    private void redirigir(HttpServletRequest request, HttpServletResponse response,
            String ruta, String idRutaTexto) throws IOException {
        if (!"/crear".equals(ruta) && idRutaTexto != null && !idRutaTexto.isBlank()) {
            response.sendRedirect(request.getContextPath()
                    + "/pedidos/rutas/ver?id=" + idRutaTexto);
        } else {
            response.sendRedirect(request.getContextPath() + "/pedidos/rutas");
        }
    }
}
