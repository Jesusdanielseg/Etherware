package com.etherware.catalogo.web;

import com.etherware.catalogo.modelo.ItemCarrito;
import com.etherware.catalogo.util.CarritoUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.inventario.dao.ProductoDAO;
import com.etherware.inventario.modelo.Producto;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * Carrito de compras público guardado en sesión. Valida cantidades enteras contra el stock.
 */
@WebServlet("/carrito")
public class CarritoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ProductoDAO productoDAO = new ProductoDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            Map<Integer, Integer> carrito = CarritoUtil.obtenerCarrito(request);
            List<ItemCarrito> items = CarritoUtil.cargarItems(carrito, productoDAO);
            request.setAttribute("itemsCarrito", items);
            request.setAttribute("totalCarrito", CarritoUtil.calcularTotal(items));
            request.setAttribute("unidadesCarrito", CarritoUtil.contarUnidades(carrito));
            request.getRequestDispatcher("/WEB-INF/views/carrito.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar carrito", ex);
            Flash.error(request, "No fue posible cargar el carrito.");
            response.sendRedirect(request.getContextPath() + "/catalogo");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String accion = request.getParameter("accion");
        try {
            Map<Integer, Integer> carrito = CarritoUtil.obtenerCarrito(request);
            if ("agregar".equals(accion)) {
                agregar(carrito, request);
            } else if ("actualizar".equals(accion)) {
                actualizar(carrito, request);
            } else if ("eliminar".equals(accion)) {
                eliminar(carrito, request);
            } else {
                throw new IllegalArgumentException("Acción de carrito no válida.");
            }
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
        } catch (RuntimeException ex) {
            getServletContext().log("Error al actualizar carrito", ex);
            Flash.error(request, "No fue posible actualizar el carrito. Intenta nuevamente.");
        }
        response.sendRedirect(request.getContextPath() + "/carrito");
    }

    private void agregar(Map<Integer, Integer> carrito, HttpServletRequest request) {
        int idProducto = Validador.enteroPositivo(request.getParameter("idProducto"), "producto");
        int cantidad = Validador.enteroPositivo(request.getParameter("cantidad"), "cantidad");
        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null || !producto.isActivo()) {
            throw new IllegalArgumentException("El producto seleccionado no está disponible.");
        }
        int nuevaCantidad = carrito.getOrDefault(idProducto, 0) + cantidad;
        validarCantidadContraStock(producto, nuevaCantidad);
        carrito.put(idProducto, nuevaCantidad);
        Flash.exito(request, "Producto agregado al carrito.");
    }

    private void actualizar(Map<Integer, Integer> carrito, HttpServletRequest request) {
        int idProducto = Validador.enteroPositivo(request.getParameter("idProducto"), "producto");
        int cantidad = Validador.enteroPositivo(request.getParameter("cantidad"), "cantidad");
        if (!carrito.containsKey(idProducto)) {
            throw new IllegalArgumentException("El producto no está en el carrito.");
        }
        Producto producto = productoDAO.buscarPorId(idProducto);
        if (producto == null || !producto.isActivo()) {
            carrito.remove(idProducto);
            throw new IllegalArgumentException("El producto ya no está disponible y se retiró del carrito.");
        }
        validarCantidadContraStock(producto, cantidad);
        carrito.put(idProducto, cantidad);
        Flash.exito(request, "Cantidad actualizada correctamente.");
    }

    private void eliminar(Map<Integer, Integer> carrito, HttpServletRequest request) {
        int idProducto = Validador.enteroPositivo(request.getParameter("idProducto"), "producto");
        if (carrito.remove(idProducto) == null) {
            throw new IllegalArgumentException("El producto no estaba en el carrito.");
        }
        Flash.exito(request, "Producto eliminado del carrito.");
    }

    private void validarCantidadContraStock(Producto producto, int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser un número entero mayor que cero.");
        }
        if (cantidad > producto.getStockActual()) {
            throw new IllegalArgumentException("Solo hay " + producto.getStockActual()
                    + " unidades disponibles de " + producto.getNombre() + ".");
        }
    }
}
