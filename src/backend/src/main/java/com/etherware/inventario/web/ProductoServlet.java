package com.etherware.inventario.web;

import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.inventario.dao.ProductoDAO;
import com.etherware.inventario.modelo.Producto;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;

/**
 * Gestiona el listado y CRUD de productos del inventario.
 */
@WebServlet("/inventario/productos")
public class ProductoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ProductoDAO productoDAO = new ProductoDAO();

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
            request.setAttribute("productos",
                    productoDAO.listar(busqueda, categoria, alerta, activos));
            request.setAttribute("categorias", productoDAO.listarCategorias());
            request.setAttribute("q", busqueda);
            request.setAttribute("categoriaSeleccionada", categoria);
            request.setAttribute("soloAlerta", alerta);
            request.setAttribute("soloActivos", activos);

            Integer idEditar = Validador.enteroOpcional(request.getParameter("editar"));
            Producto productoEditar = idEditar == null ? null : productoDAO.buscarPorId(idEditar);
            if (idEditar != null && productoEditar == null) {
                Flash.error(request, "El producto que intentas editar no existe.");
                response.sendRedirect(request.getContextPath() + "/inventario/productos");
                return;
            }
            request.setAttribute("productoEditar", productoEditar);
            request.getRequestDispatcher("/WEB-INF/views/inventario/productos.jsp")
                    .forward(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar productos", ex);
            Flash.error(request, "No fue posible consultar los productos.");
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
        String accion = request.getParameter("accion");
        try {
            if ("eliminar".equals(accion)) {
                int id = Validador.enteroPositivo(request.getParameter("idProducto"), "producto");
                if (!productoDAO.eliminar(id)) {
                    throw new IllegalArgumentException("El producto ya no existe.");
                }
                Flash.exito(request, "Producto eliminado correctamente.");
                response.sendRedirect(request.getContextPath() + "/inventario/productos");
                return;
            }
            if (!"guardar".equals(accion)) {
                throw new IllegalArgumentException("Acción no válida.");
            }
            guardar(request);
            response.sendRedirect(request.getContextPath() + "/inventario/productos");
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            redirigirFormulario(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al guardar producto", ex);
            Flash.error(request, "No fue posible guardar el producto. Intenta nuevamente.");
            redirigirFormulario(request, response);
        }
    }

    private void guardar(HttpServletRequest request) {
        Integer id = Validador.enteroOpcional(request.getParameter("idProducto"));
        Producto producto = id == null ? new Producto() : productoDAO.buscarPorId(id);
        if (producto == null) {
            throw new IllegalArgumentException("El producto que intentas editar no existe.");
        }
        producto.setNombre(Validador.requerido(request.getParameter("nombre"), "nombre", 100));
        producto.setCategoria(
                Validador.requerido(request.getParameter("categoria"), "categoría", 60));
        producto.setUnidad(Validador.requerido(request.getParameter("unidad"), "unidad", 30));
        producto.setStockMinimo(Validador.enteroNoNegativo(
                request.getParameter("stockMinimo"), "stock mínimo"));
        BigDecimal precio = Validador.decimalNoNegativo(
                request.getParameter("precio"), "precio");
        producto.setPrecio(precio);
        String imagen = Validador.opcional(request.getParameter("imagenUrl"), "imagen", 255);
        if (imagen != null && !imagen.matches("^(https?://.+|/assets/img/.+)$")) {
            throw new IllegalArgumentException(
                    "La imagen debe ser una URL http(s) o una ruta /assets/img/...");
        }
        producto.setImagenUrl(imagen);
        producto.setActivo("1".equals(request.getParameter("activo")));
        if (id == null) {
            int nuevoId = productoDAO.insertar(producto);
            Usuario usuario = SesionUtil.obtenerUsuario(request);
            Flash.exito(request, "Producto registrado con id " + nuevoId
                    + ". Registra un movimiento de entrada para cargar stock.");
        } else {
            productoDAO.actualizar(producto);
            Flash.exito(request, "Producto actualizado correctamente.");
        }
    }

    private void redirigirFormulario(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String editar = request.getParameter("idProducto");
        String destino = request.getContextPath() + "/inventario/productos";
        if (editar != null && !editar.isBlank()) {
            destino += "?editar=" + java.net.URLEncoder.encode(editar, "UTF-8");
        }
        response.sendRedirect(destino);
    }
}
