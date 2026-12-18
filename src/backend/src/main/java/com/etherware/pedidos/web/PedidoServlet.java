package com.etherware.pedidos.web;

import com.etherware.comun.util.ConfiguracionNegocio;
import com.etherware.comun.util.SesionUtil;
import com.etherware.comun.util.Validador;
import com.etherware.comun.web.Flash;
import com.etherware.inventario.dao.ProductoDAO;
import com.etherware.pedidos.dao.ClienteDAO;
import com.etherware.pedidos.dao.EntregaDAO;
import com.etherware.pedidos.dao.PagoDAO;
import com.etherware.pedidos.dao.PedidoDAO;
import com.etherware.pedidos.modelo.Cliente;
import com.etherware.pedidos.modelo.DetallePedido;
import com.etherware.pedidos.modelo.Pedido;
import com.etherware.seguridad.dao.UsuarioDAO;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Gestiona el alta de pedidos, la validación manual de pagos y la asignación de repartidores.
 */
@WebServlet("/pedidos/*")
public class PedidoServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final PagoDAO pagoDAO = new PagoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final EntregaDAO entregaDAO = new EntregaDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!SesionUtil.autorizado(request, response, RolSistema.ADMINISTRADOR,
                RolSistema.COORDINADOR, RolSistema.VENDEDOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        try {
            if ("/nuevo".equals(ruta)) {
                request.setAttribute("productos", productoDAO.listar("", "", false, true));
                request.setAttribute("clientes", clienteDAO.listar());
                request.getRequestDispatcher("/WEB-INF/views/pedidos/formulario.jsp")
                        .forward(request, response);
                return;
            }
            if ("/ver".equals(ruta)) {
                Integer id = Validador.enteroOpcional(request.getParameter("id"));
                if (id == null) {
                    throw new IllegalArgumentException("Selecciona un pedido válido.");
                }
                Pedido pedido = pedidoDAO.buscarPorId(id);
                if (pedido == null) {
                    throw new IllegalArgumentException("El pedido solicitado no existe.");
                }
                Usuario usuario = SesionUtil.obtenerUsuario(request);
                request.setAttribute("pedido", pedido);
                request.setAttribute("detalles", pedidoDAO.listarDetalles(id));
                request.setAttribute("pago", pagoDAO.buscarPorPedido(id));
                request.setAttribute("entrega", entregaDAO.buscarPorPedido(id));
                request.setAttribute("repartidores", usuarioDAO.listarRepartidoresActivos());
                request.setAttribute("puedeValidarPago", usuario.tieneRol(
                        RolSistema.ADMINISTRADOR, RolSistema.VENDEDOR));
                request.setAttribute("puedeAsignar", usuario.tieneRol(
                        RolSistema.ADMINISTRADOR, RolSistema.COORDINADOR));
                request.getRequestDispatcher("/WEB-INF/views/pedidos/detalle.jsp")
                        .forward(request, response);
                return;
            }
            String estadoPago = request.getParameter("estadoPago");
            String estadoEntrega = request.getParameter("estadoEntrega");
            String busqueda = request.getParameter("q");
            request.setAttribute("pedidos", pedidoDAO.listar(estadoPago, estadoEntrega, busqueda));
            request.setAttribute("estadoPagoSeleccionado", estadoPago);
            request.setAttribute("estadoEntregaSeleccionado", estadoEntrega);
            request.setAttribute("q", busqueda);
            request.getRequestDispatcher("/WEB-INF/views/pedidos/lista.jsp")
                    .forward(request, response);
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            response.sendRedirect(request.getContextPath() + "/pedidos");
        } catch (RuntimeException ex) {
            getServletContext().log("Error al consultar pedidos", ex);
            Flash.error(request, "No fue posible consultar los pedidos.");
            response.sendRedirect(request.getContextPath() + "/pedidos");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        if (!SesionUtil.autorizado(request, response, RolSistema.ADMINISTRADOR,
                RolSistema.COORDINADOR, RolSistema.VENDEDOR)) {
            return;
        }
        String ruta = request.getPathInfo() == null ? "/" : request.getPathInfo();
        try {
            if ("/crear".equals(ruta)) {
                int idPedido = crear(request);
                Flash.exito(request, "Pedido #" + idPedido
                        + " registrado en estado PENDIENTE de pago.");
                response.sendRedirect(request.getContextPath()
                        + "/pedidos/ver?id=" + idPedido);
                return;
            }
            if ("/validar-pago".equals(ruta)) {
                if (!SesionUtil.autorizado(request, response, RolSistema.ADMINISTRADOR,
                        RolSistema.VENDEDOR)) {
                    return;
                }
                validarPago(request);
                response.sendRedirect(request.getContextPath()
                        + "/pedidos/ver?id=" + request.getParameter("idPedido"));
                return;
            }
            if ("/asignar".equals(ruta)) {
                if (!SesionUtil.autorizado(request, response, RolSistema.ADMINISTRADOR,
                        RolSistema.COORDINADOR)) {
                    return;
                }
                asignar(request);
                response.sendRedirect(request.getContextPath()
                        + "/pedidos/ver?id=" + request.getParameter("idPedido"));
                return;
            }
            throw new IllegalArgumentException("Acción de pedidos no válida.");
        } catch (IllegalArgumentException ex) {
            Flash.error(request, ex.getMessage());
            redirigirError(request, response, ruta);
        } catch (RuntimeException ex) {
            getServletContext().log("Error al procesar pedido", ex);
            Flash.error(request, "No fue posible completar la operación sobre el pedido.");
            redirigirError(request, response, ruta);
        }
    }

    private int crear(HttpServletRequest request) {
        Cliente cliente;
        String direccion;
        String idClienteTexto = request.getParameter("idCliente");
        if (idClienteTexto != null && !idClienteTexto.isBlank()) {
            int idCliente = Validador.enteroPositivo(idClienteTexto, "cliente");
            cliente = clienteDAO.buscarPorId(idCliente);
            if (cliente == null) {
                throw new IllegalArgumentException("El cliente seleccionado no existe.");
            }
            String direccionFormulario = Validador.opcional(
                    request.getParameter("direccionEntrega"), "dirección de entrega", 255);
            direccion = direccionFormulario == null
                    ? cliente.getDireccion() : direccionFormulario;
        } else {
            String nombre = Validador.nombrePersona(
                    request.getParameter("nuevoNombre"), "nombre del cliente");
            String telefono = Validador.telefono(
                    request.getParameter("nuevoTelefono"), "teléfono del cliente");
            direccion = Validador.requerido(request.getParameter("nuevoDireccion"),
                    "dirección del cliente", 255);
            String email = Validador.emailOpcional(
                    request.getParameter("nuevoEmail"), "correo del cliente");
            Cliente existente = clienteDAO.buscarPorTelefono(telefono);
            if (existente != null) {
                throw new IllegalArgumentException(
                        "Ya existe un cliente con ese teléfono. Selecciónalo en la lista.");
            }
            cliente = new Cliente();
            cliente.setNombre(nombre);
            cliente.setTelefono(telefono);
            cliente.setDireccion(direccion);
            cliente.setEmail(email);
            clienteDAO.insertar(cliente);
        }

        String metodoPago = Validador.opcion(request.getParameter("metodoPago"),
                "método de pago", "TRANSFERENCIA", "NEQUI", "EFECTIVO", "DAVIPLATA");
        String referencia = Validador.opcional(
                request.getParameter("referencia"), "referencia de pago", 100);
        List<DetallePedido> items = parsearItems(request);

        Usuario usuario = SesionUtil.obtenerUsuario(request);
        return pedidoDAO.crearPedido(cliente.getIdCliente(), null, usuario.getIdUsuario(),
                direccion, items, metodoPago, referencia,
                ConfiguracionNegocio.telefonoWhatsApp(), cliente.getNombre(),
                cliente.getTelefono());
    }

    private List<DetallePedido> parsearItems(HttpServletRequest request) {
        String[] productos = request.getParameterValues("idProducto");
        String[] cantidades = request.getParameterValues("cantidad");
        if (productos == null || cantidades == null || productos.length != cantidades.length) {
            throw new IllegalArgumentException("Agrega al menos un producto con su cantidad.");
        }
        List<DetallePedido> items = new ArrayList<>();
        Set<Integer> vistos = new HashSet<>();
        for (int i = 0; i < productos.length; i++) {
            String idTexto = productos[i] == null ? "" : productos[i].trim();
            String cantidadTexto = cantidades[i] == null ? "" : cantidades[i].trim();
            if (idTexto.isEmpty() && cantidadTexto.isEmpty()) {
                continue;
            }
            int idProducto = Validador.enteroPositivo(idTexto, "producto");
            int cantidad = Validador.enteroPositivo(cantidadTexto, "cantidad");
            if (!vistos.add(idProducto)) {
                throw new IllegalArgumentException(
                        "Un producto no puede aparecer repetido en el mismo pedido.");
            }
            items.add(new DetallePedido(idProducto, cantidad));
        }
        if (items.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto con su cantidad.");
        }
        return items;
    }

    private void validarPago(HttpServletRequest request) {
        int idPedido = Validador.enteroPositivo(request.getParameter("idPedido"), "pedido");
        String decision = request.getParameter("decision");
        boolean aprobar = "aprobar".equalsIgnoreCase(decision)
                || "1".equals(request.getParameter("aprobar"));
        String observacion = request.getParameter("observacion");
        String referencia = request.getParameter("referencia");
        Usuario usuario = SesionUtil.obtenerUsuario(request);
        pedidoDAO.validarPago(idPedido, usuario.getIdUsuario(), aprobar, observacion, referencia);
        if (aprobar) {
            Flash.exito(request, "Pago aprobado. El pedido pasó a preparación y se descontó el stock.");
        } else {
            Flash.exito(request, "Pago rechazado. El pedido quedó cancelado.");
        }
    }

    private void asignar(HttpServletRequest request) {
        int idPedido = Validador.enteroPositivo(request.getParameter("idPedido"), "pedido");
        int idRepartidor = Validador.enteroPositivo(
                request.getParameter("idRepartidor"), "repartidor");
        Usuario usuario = SesionUtil.obtenerUsuario(request);
        pedidoDAO.asignarRepartidor(idPedido, idRepartidor, usuario.getIdUsuario());
        Flash.exito(request, "Repartidor asignado y entrega creada en estado ASIGNADA.");
    }

    private void redirigirError(HttpServletRequest request,
            HttpServletResponse response, String ruta) throws IOException {
        if ("/crear".equals(ruta)) {
            response.sendRedirect(request.getContextPath() + "/pedidos/nuevo");
        } else if (request.getParameter("idPedido") != null) {
            response.sendRedirect(request.getContextPath()
                    + "/pedidos/ver?id=" + request.getParameter("idPedido"));
        } else {
            response.sendRedirect(request.getContextPath() + "/pedidos");
        }
    }
}
