package com.etherware.catalogo.web;

import com.etherware.catalogo.modelo.ItemCarrito;
import com.etherware.catalogo.util.CarritoUtil;
import com.etherware.comun.util.ConfiguracionNegocio;
import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.inventario.dao.ProductoDAO;
import com.etherware.inventario.modelo.Producto;
import com.etherware.pedidos.dao.ClienteDAO;
import com.etherware.pedidos.dao.PagoDAO;
import com.etherware.pedidos.dao.PedidoDAO;
import com.etherware.pedidos.modelo.Cliente;
import com.etherware.pedidos.modelo.DetallePedido;
import com.etherware.pedidos.modelo.Pedido;
import com.etherware.seguridad.dao.UsuarioDAO;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Registra la pre-orden del catálogo público, valida stock y datos del cliente y genera
 * el enlace de WhatsApp para confirmar el pedido.
 */
@WebServlet(urlPatterns = {"/checkout", "/checkout/confirmacion"})
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final PagoDAO pagoDAO = new PagoDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String ruta = request.getServletPath();
        if ("/checkout/confirmacion".equals(ruta)) {
            mostrarConfirmacion(request, response);
            return;
        }
        try {
            Map<Integer, Integer> carrito = CarritoUtil.obtenerCarrito(request);
            List<ItemCarrito> items = CarritoUtil.cargarItems(carrito, productoDAO);
            if (items.isEmpty()) {
                Flash.error(request, "Tu carrito está vacío. Agrega productos antes de continuar.");
                response.sendRedirect(request.getContextPath() + "/carrito");
                return;
            }
            request.setAttribute("itemsCarrito", items);
            request.setAttribute("totalCarrito", CarritoUtil.calcularTotal(items));
            request.getRequestDispatcher("/WEB-INF/views/checkout.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al mostrar checkout", ex);
            Flash.error(request, "No fue posible cargar el resumen del pedido.");
            response.sendRedirect(request.getContextPath() + "/carrito");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        try {
            Map<Integer, Integer> carrito = CarritoUtil.obtenerCarrito(request);
            if (carrito.isEmpty()) {
                throw new IllegalArgumentException("Tu carrito está vacío.");
            }
            String nombre = Validador.nombrePersona(request.getParameter("nombre"), "nombre");
            String telefono = Validador.telefono(request.getParameter("telefono"), "teléfono");
            String direccion = Validador.requerido(
                    request.getParameter("direccion"), "dirección de entrega", 255);
            String email = Validador.emailOpcional(request.getParameter("email"), "correo");
            String metodo = Validador.opcion(request.getParameter("metodoPago"),
                    "método de pago", "TRANSFERENCIA", "NEQUI", "EFECTIVO", "DAVIPLATA");
            String referencia = Validador.opcional(
                    request.getParameter("referencia"), "referencia de pago", 100);

            List<DetallePedido> items = new ArrayList<>();
            for (Map.Entry<Integer, Integer> entrada : carrito.entrySet()) {
                Producto producto = productoDAO.buscarPorId(entrada.getKey());
                if (producto == null || !producto.isActivo()) {
                    throw new IllegalArgumentException(
                            "Uno de los productos del carrito ya no está disponible.");
                }
                if (entrada.getValue() == null || entrada.getValue() <= 0
                        || entrada.getValue() > producto.getStockActual()) {
                    throw new IllegalArgumentException("Stock insuficiente para "
                            + producto.getNombre() + ". Disponible: "
                            + producto.getStockActual() + " unidades.");
                }
                items.add(new DetallePedido(producto.getIdProducto(), entrada.getValue()));
            }

            Usuario vendedor = usuarioDAO.buscarVendedorActivo();
            if (vendedor == null) {
                throw new IllegalArgumentException(
                        "No hay un vendedor activo para recibir el pedido en este momento.");
            }

            Cliente cliente = clienteDAO.buscarPorTelefono(telefono);
            if (cliente == null) {
                cliente = new Cliente();
                cliente.setNombre(nombre);
                cliente.setTelefono(telefono);
                cliente.setDireccion(direccion);
                cliente.setEmail(email);
                clienteDAO.insertar(cliente);
            } else {
                cliente.setNombre(nombre);
                cliente.setDireccion(direccion);
                cliente.setEmail(email);
                clienteDAO.actualizar(cliente);
            }

            int idPedido = pedidoDAO.crearPedido(cliente.getIdCliente(), null,
                    vendedor.getIdUsuario(), direccion, items, metodo, referencia,
                    ConfiguracionNegocio.telefonoWhatsApp(), cliente.getNombre(),
                    cliente.getTelefono());
            carrito.clear();
            response.sendRedirect(request.getContextPath()
                    + "/checkout/confirmacion?id=" + idPedido);
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/checkout");
        } catch (RuntimeException ex) {
            getServletContext().log("Error al registrar pedido desde catálogo", ex);
            Flash.error(request, "No fue posible registrar el pedido. Intenta nuevamente.");
            response.sendRedirect(request.getContextPath() + "/checkout");
        }
    }

    private void mostrarConfirmacion(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setHeader("Cache-Control", "no-store");
        try {
            Integer id = Validador.enteroOpcional(request.getParameter("id"));
            if (id == null) {
                throw new IllegalArgumentException("Pedido no válido.");
            }
            Pedido pedido = pedidoDAO.buscarPorId(id);
            if (pedido == null) {
                throw new IllegalArgumentException("El pedido solicitado no existe.");
            }
            request.setAttribute("pedido", pedido);
            request.setAttribute("detalles", pedidoDAO.listarDetalles(id));
            request.setAttribute("pago", pagoDAO.buscarPorPedido(id));
            request.setAttribute("telefonoNegocio",
                    ConfiguracionNegocio.telefonoWhatsApp());
            request.getRequestDispatcher("/WEB-INF/views/confirmacion.jsp")
                    .forward(request, response);
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/catalogo");
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar confirmación de pedido", ex);
            Flash.error(request, "No fue posible consultar el pedido.");
            response.sendRedirect(request.getContextPath() + "/catalogo");
        }
    }
}
