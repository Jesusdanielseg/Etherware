package com.etherware.inventario.web;

import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.inventario.dao.InsumoDAO;
import com.etherware.inventario.dao.MovimientoInventarioDAO;
import com.etherware.inventario.dao.ProductoDAO;
import com.etherware.inventario.modelo.MovimientoInventario;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Consulta el historial de movimientos y registra entradas, salidas y devoluciones.
 */
@WebServlet("/inventario/movimientos")
public class MovimientoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final MovimientoInventarioDAO movimientoDAO = new MovimientoInventarioDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final InsumoDAO insumoDAO = new InsumoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.BODEGA)) {
            return;
        }
        try {
            String tipo = request.getParameter("tipo");
            String busqueda = request.getParameter("q");
            request.setAttribute("movimientos", movimientoDAO.listar(tipo, busqueda));
            request.setAttribute("productos", productoDAO.listar("", "", false, false));
            request.setAttribute("insumos", insumoDAO.listar("", "", false, false));
            request.setAttribute("tipoSeleccionado", tipo);
            request.setAttribute("q", busqueda);
            request.getRequestDispatcher("/WEB-INF/views/inventario/movimientos.jsp")
                    .forward(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar movimientos", ex);
            Flash.error(request, "No fue posible consultar los movimientos.");
            response.sendRedirect(request.getContextPath() + "/inventario/productos");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!SesionUtil.autorizado(request, response,
                RolSistema.ADMINISTRADOR, RolSistema.BODEGA)) {
            return;
        }
        try {
            Usuario usuario = SesionUtil.obtenerUsuario(request);
            String idProductoTexto = request.getParameter("idProducto");
            String idInsumoTexto = request.getParameter("idInsumo");
            boolean hayProducto = idProductoTexto != null && !idProductoTexto.isBlank();
            boolean hayInsumo = idInsumoTexto != null && !idInsumoTexto.isBlank();
            if (hayProducto == hayInsumo) {
                throw new IllegalArgumentException(
                        "Selecciona un producto o un insumo, pero no ambos.");
            }
            MovimientoInventario movimiento = new MovimientoInventario();
            if (hayProducto) {
                movimiento.setIdProducto(
                        Validador.enteroPositivo(idProductoTexto, "producto"));
            } else {
                movimiento.setIdInsumo(Validador.enteroPositivo(idInsumoTexto, "insumo"));
            }
            movimiento.setIdUsuario(usuario.getIdUsuario());
            movimiento.setTipoMovimiento(Validador.opcion(
                    request.getParameter("tipoMovimiento"), "tipo de movimiento",
                    "ENTRADA", "SALIDA", "DEVOLUCION"));
            movimiento.setCantidad(Validador.enteroPositivo(
                    request.getParameter("cantidad"), "cantidad"));
            movimiento.setNota(
                    Validador.opcional(request.getParameter("nota"), "nota", 255));
            movimientoDAO.registrar(movimiento);
            Flash.exito(request, "Movimiento registrado y stock actualizado correctamente.");
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
        } catch (RuntimeException ex) {
            getServletContext().log("Error al registrar movimiento", ex);
            Flash.error(request, "No fue posible registrar el movimiento.");
        }
        response.sendRedirect(request.getContextPath() + "/inventario/movimientos");
    }
}
