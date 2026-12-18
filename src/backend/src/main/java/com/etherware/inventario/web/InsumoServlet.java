package com.etherware.inventario.web;

import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.inventario.dao.InsumoDAO;
import com.etherware.inventario.modelo.Insumo;
import com.etherware.seguridad.modelo.RolSistema;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Gestiona el listado y CRUD de insumos del inventario.
 */
@WebServlet("/inventario/insumos")
public class InsumoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final InsumoDAO insumoDAO = new InsumoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.BODEGA)) {
            return;
        }
        try {
            String busqueda = request.getParameter("q");
            String categoria = request.getParameter("categoria");
            boolean alerta = "1".equals(request.getParameter("alerta"));
            boolean activos = "1".equals(request.getParameter("activos"));
            request.setAttribute("insumos",
                    insumoDAO.listar(busqueda, categoria, alerta, activos));
            request.setAttribute("categorias", insumoDAO.listarCategorias());
            request.setAttribute("q", busqueda);
            request.setAttribute("categoriaSeleccionada", categoria);
            request.setAttribute("soloAlerta", alerta);
            request.setAttribute("soloActivos", activos);

            Integer idEditar = Validador.enteroOpcional(request.getParameter("editar"));
            Insumo insumoEditar = idEditar == null ? null : insumoDAO.buscarPorId(idEditar);
            if (idEditar != null && insumoEditar == null) {
                Flash.error(request, "El insumo que intentas editar no existe.");
                response.sendRedirect(request.getContextPath() + "/inventario/insumos");
                return;
            }
            request.setAttribute("insumoEditar", insumoEditar);
            request.getRequestDispatcher("/WEB-INF/views/inventario/insumos.jsp")
                    .forward(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar insumos", ex);
            Flash.error(request, "No fue posible consultar los insumos.");
            response.sendRedirect(request.getContextPath() + "/inventario/insumos");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.BODEGA)) {
            return;
        }
        String accion = request.getParameter("accion");
        try {
            if ("eliminar".equals(accion)) {
                int id = Validador.enteroPositivo(request.getParameter("idInsumo"), "insumo");
                if (!insumoDAO.eliminar(id)) {
                    throw new IllegalArgumentException("El insumo ya no existe.");
                }
                Flash.exito(request, "Insumo eliminado correctamente.");
                response.sendRedirect(request.getContextPath() + "/inventario/insumos");
                return;
            }
            if (!"guardar".equals(accion)) {
                throw new IllegalArgumentException("Acción no válida.");
            }
            guardar(request);
            response.sendRedirect(request.getContextPath() + "/inventario/insumos");
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            redirigirFormulario(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al guardar insumo", ex);
            Flash.error(request, "No fue posible guardar el insumo. Intenta nuevamente.");
            redirigirFormulario(request, response);
        }
    }

    private void guardar(HttpServletRequest request) {
        Integer id = Validador.enteroOpcional(request.getParameter("idInsumo"));
        Insumo insumo = id == null ? new Insumo() : insumoDAO.buscarPorId(id);
        if (insumo == null) {
            throw new IllegalArgumentException("El insumo que intentas editar no existe.");
        }
        insumo.setNombre(Validador.requerido(request.getParameter("nombre"), "nombre", 100));
        insumo.setCategoria(
                Validador.requerido(request.getParameter("categoria"), "categoría", 60));
        insumo.setUnidad(Validador.requerido(request.getParameter("unidad"), "unidad", 30));
        insumo.setStockMinimo(Validador.enteroNoNegativo(
                request.getParameter("stockMinimo"), "stock mínimo"));
        insumo.setCostoUnitario(
                Validador.decimalNoNegativo(request.getParameter("costo"), "costo unitario"));
        insumo.setActivo("1".equals(request.getParameter("activo")));
        if (id == null) {
            int nuevoId = insumoDAO.insertar(insumo);
            Flash.exito(request, "Insumo registrado con id " + nuevoId
                    + ". Registra un movimiento de entrada para cargar stock.");
        } else {
            insumoDAO.actualizar(insumo);
            Flash.exito(request, "Insumo actualizado correctamente.");
        }
    }

    private void redirigirFormulario(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String editar = request.getParameter("idInsumo");
        String destino = request.getContextPath() + "/inventario/insumos";
        if (editar != null && !editar.isBlank()) {
            destino += "?editar=" + java.net.URLEncoder.encode(editar, "UTF-8");
        }
        response.sendRedirect(destino);
    }
}
