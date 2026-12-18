package com.etherware.springboot.servicio;

import com.etherware.springboot.dto.Peticiones.Asignar;
import com.etherware.springboot.dto.Peticiones.ConfirmarEntrega;
import com.etherware.springboot.dto.Peticiones.IniciarEntrega;
import com.etherware.springboot.dto.Peticiones.ItemPedido;
import com.etherware.springboot.dto.Peticiones.NovedadEntrega;
import com.etherware.springboot.dto.Peticiones.OrdenItem;
import com.etherware.springboot.dto.Peticiones.PedidoGuardar;
import com.etherware.springboot.dto.Peticiones.RutaEntregas;
import com.etherware.springboot.dto.Peticiones.RutaGuardar;
import com.etherware.springboot.dto.Peticiones.RutaOrden;
import com.etherware.springboot.dto.Peticiones.ValidarPago;
import com.etherware.springboot.dto.Respuestas.ConfirmacionPedido;
import com.etherware.springboot.dto.Respuestas.DetallePedidoVista;
import com.etherware.springboot.dto.Respuestas.RutaDetalle;
import com.etherware.springboot.modelo.Cliente;
import com.etherware.springboot.modelo.DetallePedido;
import com.etherware.springboot.modelo.Entrega;
import com.etherware.springboot.modelo.MovimientoInventario;
import com.etherware.springboot.modelo.Pago;
import com.etherware.springboot.modelo.Pedido;
import com.etherware.springboot.modelo.Producto;
import com.etherware.springboot.modelo.Ruta;
import com.etherware.springboot.modelo.Usuario;
import com.etherware.springboot.repositorio.ClienteRepositorio;
import com.etherware.springboot.repositorio.DetallePedidoRepositorio;
import com.etherware.springboot.repositorio.EntregaRepositorio;
import com.etherware.springboot.repositorio.MovimientoInventarioRepositorio;
import com.etherware.springboot.repositorio.PagoRepositorio;
import com.etherware.springboot.repositorio.PedidoRepositorio;
import com.etherware.springboot.repositorio.ProductoRepositorio;
import com.etherware.springboot.repositorio.RutaRepositorio;
import com.etherware.springboot.repositorio.UsuarioRepositorio;
import com.etherware.springboot.util.ConfiguracionNegocio;
import com.etherware.springboot.util.EnlaceWhatsApp;
import com.etherware.springboot.util.Formato;
import com.etherware.springboot.util.Validador;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica transaccional de pedidos, pagos, asignaciones, rutas y entregas.
 */
@Service
public class PedidoServicio {

    private final PedidoRepositorio pedidoRepositorio;
    private final DetallePedidoRepositorio detalleRepositorio;
    private final PagoRepositorio pagoRepositorio;
    private final ClienteRepositorio clienteRepositorio;
    private final ProductoRepositorio productoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final MovimientoInventarioRepositorio movimientoRepositorio;
    private final EntregaRepositorio entregaRepositorio;
    private final RutaRepositorio rutaRepositorio;

    public PedidoServicio(PedidoRepositorio pedidoRepositorio,
            DetallePedidoRepositorio detalleRepositorio,
            PagoRepositorio pagoRepositorio,
            ClienteRepositorio clienteRepositorio,
            ProductoRepositorio productoRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            MovimientoInventarioRepositorio movimientoRepositorio,
            EntregaRepositorio entregaRepositorio,
            RutaRepositorio rutaRepositorio) {
        this.pedidoRepositorio = pedidoRepositorio;
        this.detalleRepositorio = detalleRepositorio;
        this.pagoRepositorio = pagoRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
        this.entregaRepositorio = entregaRepositorio;
        this.rutaRepositorio = rutaRepositorio;
    }

    private static Integer idRequerido(Integer id, String campo) {
        if (id == null) {
            throw new IllegalArgumentException("El campo " + campo + " es obligatorio.");
        }
        return Validador.enteroPositivo(String.valueOf(id), campo);
    }

    private static String texto(Integer valor) {
        return valor == null ? "" : String.valueOf(valor);
    }

    private Map<Integer, Usuario> usuariosPorId() {
        Map<Integer, Usuario> mapa = new HashMap<>();
        for (Usuario u : usuarioRepositorio.findAll()) {
            mapa.put(u.getIdUsuario(), u);
        }
        return mapa;
    }

    private void enriquecerPedido(Pedido p) {
        if (p == null) {
            return;
        }
        clienteRepositorio.findById(p.getIdCliente()).ifPresent(c -> {
            p.setNombreCliente(c.getNombre());
            p.setTelefonoCliente(c.getTelefono());
            p.setDireccionCliente(c.getDireccion());
        });
        if (p.getIdUsuario() != null) {
            usuarioRepositorio.findById(p.getIdUsuario())
                    .ifPresent(u -> p.setNombreUsuario(u.getNombre()));
        }
    }

    private void enriquecerEntrega(Entrega e) {
        if (e == null) {
            return;
        }
        if (e.getIdPedido() != null) {
            pedidoRepositorio.findById(e.getIdPedido()).ifPresent(p -> {
                e.setTotalPedido(p.getTotal());
                clienteRepositorio.findById(p.getIdCliente()).ifPresent(c -> {
                    e.setNombreCliente(c.getNombre());
                    e.setTelefonoCliente(c.getTelefono());
                });
                e.setDireccionEntrega(p.getDireccionEntrega());
            });
        }
        if (e.getIdRepartidor() != null) {
            usuarioRepositorio.findById(e.getIdRepartidor())
                    .ifPresent(u -> e.setNombreRepartidor(u.getNombre()));
        }
        if (e.getIdRuta() != null) {
            rutaRepositorio.findById(e.getIdRuta())
                    .ifPresent(r -> e.setNombreRuta(r.getNombre()));
        }
    }

    private void enriquecerRuta(Ruta r, List<Entrega> entregas) {
        if (r == null) {
            return;
        }
        if (r.getIdUsuario() != null) {
            usuarioRepositorio.findById(r.getIdUsuario())
                    .ifPresent(u -> r.setNombreRepartidor(u.getNombre()));
        }
        long total = entregas.stream().filter(e -> r.getIdRuta().equals(e.getIdRuta())).count();
        r.setTotalEntregas((int) total);
    }

    private Pedido pedidoConDetalleCompleto(Integer id) {
        Pedido pedido = pedidoRepositorio.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("El pedido solicitado no existe."));
        enriquecerPedido(pedido);
        return pedido;
    }

    private List<DetallePedido> detallesEnriquecidos(Integer idPedido) {
        List<DetallePedido> detalles = detalleRepositorio.findByIdPedidoOrderByIdDetalleAsc(idPedido);
        Map<Integer, String> nombres = new HashMap<>();
        for (Producto p : productoRepositorio.findAll()) {
            nombres.put(p.getIdProducto(), p.getNombre());
        }
        for (DetallePedido d : detalles) {
            d.setNombreProducto(nombres.getOrDefault(d.getIdProducto(), "Producto #" + d.getIdProducto()));
        }
        return detalles;
    }

    private Pago pagoEnriquecido(Pedido pedido) {
        Pago pago = pagoRepositorio.findByIdPedido(pedido.getIdPedido()).orElse(null);
        if (pago != null && pago.getIdUsuarioValida() != null) {
            usuarioRepositorio.findById(pago.getIdUsuarioValida())
                    .ifPresent(u -> pago.setNombreUsuarioValida(u.getNombre()));
        }
        return pago;
    }

    private Entrega entregaEnriquecida(Pedido pedido) {
        Entrega e = entregaRepositorio.findByIdPedido(pedido.getIdPedido()).orElse(null);
        enriquecerEntrega(e);
        return e;
    }

    /**
     * Lista pedidos con filtros opcionales de estado y búsqueda de texto.
     */
    /** Lista los clientes registrados para preseleccionar un pedido. */
    @Transactional(readOnly = true)
    public List<Cliente> listarClientes() {
        return clienteRepositorio.findAllByOrderByNombreAsc();
    }

    /** Lista los repartidores activos disponibles para asignación y rutas. */
    @Transactional(readOnly = true)
    public List<Usuario> listarRepartidores() {
        return usuarioRepositorio.findByIdRolAndActivoTrueOrderByNombreAsc(5);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listar(String estadoPago, String estadoEntrega, String q) {
        String ep = estadoPago == null ? "" : estadoPago.trim().toUpperCase();
        String ee = estadoEntrega == null ? "" : estadoEntrega.trim().toUpperCase();
        String texto = q == null ? "" : q.trim().toLowerCase();
        List<Pedido> resultado = new ArrayList<>();
        for (Pedido p : pedidoRepositorio.findAllByOrderByFechaCreacionDescIdPedidoDesc()) {
            enriquecerPedido(p);
            if (!ep.isEmpty() && !ep.equals(p.getEstadoPago())) {
                continue;
            }
            if (!ee.isEmpty() && !ee.equals(p.getEstadoEntrega())) {
                continue;
            }
            if (!texto.isEmpty()) {
                String bloque = (texto(p.getIdPedido()) + " " + nvl(p.getNombreCliente()) + " "
                        + nvl(p.getTelefonoCliente()) + " " + nvl(p.getDireccionEntrega())).toLowerCase();
                if (!bloque.contains(texto)) {
                    continue;
                }
            }
            resultado.add(p);
        }
        return resultado;
    }

    private static String nvl(String s) {
        return s == null ? "" : s;
    }

    /**
     * Consulta un pedido con sus detalles, pago, entrega y datos para operar.
     */
    @Transactional(readOnly = true)
    public DetallePedidoVista obtenerDetalle(Integer id, Usuario actor) {
        Pedido pedido = pedidoConDetalleCompleto(idRequerido(id, "pedido"));
        List<DetallePedido> detalles = detallesEnriquecidos(pedido.getIdPedido());
        Pago pago = pagoEnriquecido(pedido);
        Entrega entrega = entregaEnriquecida(pedido);
        List<Usuario> repartidores = usuarioRepositorio
                .findByIdRolAndActivoTrueOrderByNombreAsc(5);
        boolean puedeValidar = actor != null && (actor.getIdRol() == 1 || actor.getIdRol() == 4);
        boolean puedeAsignar = actor != null && (actor.getIdRol() == 1 || actor.getIdRol() == 3);
        return new DetallePedidoVista(pedido, detalles, pago, entrega, repartidores,
                puedeValidar, puedeAsignar);
    }

    /**
     * Confirma al público los datos del pedido recién creado.
     */
    @Transactional(readOnly = true)
    public ConfirmacionPedido confirmacionPublica(Integer id) {
        Pedido pedido = pedidoConDetalleCompleto(idRequerido(id, "pedido"));
        List<DetallePedido> detalles = detallesEnriquecidos(pedido.getIdPedido());
        Pago pago = pagoEnriquecido(pedido);
        return new ConfirmacionPedido(pedido, detalles, pago, ConfiguracionNegocio.telefonoWhatsApp());
    }

    private Cliente resolverCliente(PedidoGuardar req, String[] direccionFinal) {
        Cliente cliente;
        String direccionReq = Validador.opcional(req.direccionEntrega(), "dirección de entrega", 255);
        if (req.idCliente() != null) {
            cliente = clienteRepositorio.findById(idRequerido(req.idCliente(), "cliente"))
                    .orElseThrow(() -> new IllegalArgumentException("El cliente seleccionado no existe."));
            direccionFinal[0] = direccionReq != null ? direccionReq : cliente.getDireccion();
        } else {
            String nombre = Validador.nombrePersona(req.nuevoNombre(), "nombre del cliente");
            String telefono = Validador.telefono(req.nuevoTelefono(), "teléfono del cliente");
            String email = Validador.emailOpcional(req.nuevoEmail(), "correo del cliente");
            direccionFinal[0] = Validador.requerido(req.direccionEntrega(), "dirección de entrega", 255);
            Optional<Cliente> existente = clienteRepositorio.findByTelefono(telefono);
            if (existente.isPresent()) {
                cliente = existente.get();
                cliente.setNombre(nombre);
                cliente.setDireccion(direccionFinal[0]);
                if (email != null) {
                    cliente.setEmail(email);
                }
            } else {
                cliente = new Cliente();
                cliente.setNombre(nombre);
                cliente.setTelefono(telefono);
                cliente.setDireccion(direccionFinal[0]);
                cliente.setEmail(email);
            }
            cliente = clienteRepositorio.save(cliente);
        }
        direccionFinal[0] = Validador.requerido(direccionFinal[0], "dirección de entrega", 255);
        return cliente;
    }

    private record ItemValidado(Producto producto, int cantidad) {
    }

    /**
     * Registra un pedido público o interno sin descontar stock.
     */
    @Transactional
    public Pedido crearPedido(PedidoGuardar req, Usuario actor) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos del pedido son obligatorios.");
        }
        String metodoPago = Validador.opcion(req.metodoPago(), "método de pago",
                "TRANSFERENCIA", "NEQUI", "EFECTIVO", "DAVIPLATA");
        String referencia = Validador.opcional(req.referencia(), "referencia de pago", 100);
        String nota = Validador.opcional(req.nota(), "nota", 255);
        if (req.items() == null || req.items().isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto al pedido.");
        }
        List<ItemValidado> items = new ArrayList<>();
        Set<Integer> vistos = new HashSet<>();
        for (ItemPedido item : req.items()) {
            if (item == null) {
                throw new IllegalArgumentException("El producto del pedido no es válido.");
            }
            int idProducto = idRequerido(item.idProducto(), "producto");
            if (!vistos.add(idProducto)) {
                throw new IllegalArgumentException("No repitas el mismo producto en el pedido.");
            }
            if (item.cantidad() == null) {
                throw new IllegalArgumentException("El campo cantidad es obligatorio.");
            }
            int cantidad = Validador.enteroPositivo(texto(item.cantidad()), "cantidad");
            Producto producto = productoRepositorio.findById(idProducto)
                    .orElseThrow(() -> new IllegalArgumentException("El producto seleccionado no existe."));
            if (!producto.isActivo()) {
                throw new IllegalArgumentException("El producto " + producto.getNombre() + " no está disponible.");
            }
            if (producto.getStockActual() < cantidad) {
                throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre()
                        + ". Disponible: " + producto.getStockActual() + " unidades.");
            }
            items.add(new ItemValidado(producto, cantidad));
        }

        Usuario vendedor = actor;
        if (vendedor == null) {
            vendedor = usuarioRepositorio.findFirstByIdRolAndActivoTrueOrderByIdUsuarioAsc(4)
                    .or(() -> usuarioRepositorio.findFirstByIdRolAndActivoTrueOrderByIdUsuarioAsc(1))
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No hay un usuario activo para registrar el pedido. Comunícate con el negocio."));
        }

        String[] direccion = new String[1];
        Cliente cliente = resolverCliente(req, direccion);

        BigDecimal total = BigDecimal.ZERO;
        for (ItemValidado item : items) {
            BigDecimal subtotal = item.producto().getPrecio()
                    .multiply(BigDecimal.valueOf(item.cantidad()));
            total = total.add(subtotal);
        }
        total = total.setScale(2, RoundingMode.HALF_UP);

        Pedido pedido = new Pedido();
        pedido.setIdCliente(cliente.getIdCliente());
        pedido.setIdLead(null);
        pedido.setIdUsuario(vendedor.getIdUsuario());
        pedido.setEstadoPago("PENDIENTE");
        pedido.setEstadoEntrega("PENDIENTE");
        pedido.setTotal(total);
        pedido.setDireccionEntrega(direccion[0]);
        pedido = pedidoRepositorio.saveAndFlush(pedido);

        List<String> lineas = new ArrayList<>();
        for (ItemValidado item : items) {
            DetallePedido detalle = new DetallePedido();
            detalle.setIdPedido(pedido.getIdPedido());
            detalle.setIdProducto(item.producto().getIdProducto());
            detalle.setCantidad(item.cantidad());
            BigDecimal precio = item.producto().getPrecio().setScale(2, RoundingMode.HALF_UP);
            detalle.setPrecioUnitario(precio);
            detalleRepositorio.save(detalle);
            BigDecimal subtotal = precio.multiply(BigDecimal.valueOf(item.cantidad()));
            lineas.add("- " + item.cantidad() + " x " + item.producto().getNombre()
                    + " (" + Formato.moneda(precio) + " c/u) = " + Formato.moneda(subtotal));
        }

        Pago pago = new Pago();
        pago.setIdPedido(pedido.getIdPedido());
        pago.setMonto(total);
        pago.setMetodo(metodoPago);
        pago.setReferenciaComprobante(referencia);
        pago.setEstado("PENDIENTE");
        pagoRepositorio.save(pago);

        StringBuilder mensaje = new StringBuilder();
        mensaje.append("Pedido #").append(pedido.getIdPedido()).append(" - Fresitas\n")
                .append("Cliente: ").append(cliente.getNombre()).append("\n")
                .append("Teléfono: ").append(cliente.getTelefono()).append("\n")
                .append("Dirección: ").append(direccion[0]).append("\n\nProductos:\n");
        for (String linea : lineas) {
            mensaje.append(linea).append("\n");
        }
        mensaje.append("\nTotal: ").append(Formato.moneda(total)).append("\n")
                .append("Método de pago: ").append(metodoPago).append("\n");
        if (referencia != null) {
            mensaje.append("Referencia: ").append(referencia).append("\n");
        }
        if (nota != null) {
            mensaje.append("Nota: ").append(nota).append("\n");
        }
        mensaje.append("\nQuedo atento a la validación manual del pago.");
        String enlace = EnlaceWhatsApp.construir(ConfiguracionNegocio.telefonoWhatsApp(),
                mensaje.toString());
        pedido.setEnlaceWhatsapp(enlace);
        pedido = pedidoRepositorio.saveAndFlush(pedido);
        enriquecerPedido(pedido);
        return pedido;
    }

    /**
     * Aprueba o rechaza el pago de un pedido de forma transaccional.
     */
    @Transactional
    public void validarPago(ValidarPago req, Usuario actor) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos de validación son obligatorios.");
        }
        Integer idPedido = idRequerido(req.idPedido(), "pedido");
        String decision = Validador.opcion(req.decision(), "decisión", "aprobar", "rechazar");
        Pedido pedido = pedidoRepositorio.buscarParaActualizar(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("El pedido solicitado no existe."));
        if (!"PENDIENTE".equals(pedido.getEstadoPago())) {
            throw new IllegalArgumentException("El pago de este pedido ya fue procesado.");
        }
        Pago pago = pagoRepositorio.findByIdPedido(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("No existe un pago asociado al pedido."));
        if (!"PENDIENTE".equals(pago.getEstado())) {
            throw new IllegalArgumentException("El pago de este pedido ya fue procesado.");
        }
        LocalDateTime ahora = LocalDateTime.now();
        String referencia = Validador.opcional(req.referencia(), "referencia de pago", 100);
        if ("aprobar".equals(decision)) {
            List<DetallePedido> detalles = detalleRepositorio.findByIdPedidoOrderByIdDetalleAsc(idPedido);
            List<DetallePedido> ordenados = new ArrayList<>(detalles);
            ordenados.sort(Comparator.comparing(DetallePedido::getIdProducto));
            Map<Integer, Producto> bloqueados = new LinkedHashMap<>();
            for (DetallePedido d : ordenados) {
                if (!bloqueados.containsKey(d.getIdProducto())) {
                    Producto producto = productoRepositorio.buscarParaActualizar(d.getIdProducto())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Uno de los productos del pedido ya no existe."));
                    bloqueados.put(d.getIdProducto(), producto);
                }
            }
            for (DetallePedido d : detalles) {
                Producto producto = bloqueados.get(d.getIdProducto());
                if (producto.getStockActual() < d.getCantidad()) {
                    throw new IllegalArgumentException("Stock insuficiente para " + producto.getNombre()
                            + ". Disponible: " + producto.getStockActual() + " unidades.");
                }
            }
            for (DetallePedido d : detalles) {
                Producto producto = bloqueados.get(d.getIdProducto());
                producto.setStockActual(producto.getStockActual() - d.getCantidad());
                productoRepositorio.save(producto);
                MovimientoInventario mov = new MovimientoInventario();
                mov.setIdProducto(producto.getIdProducto());
                mov.setIdInsumo(null);
                mov.setIdUsuario(actor.getIdUsuario());
                mov.setTipoMovimiento("SALIDA");
                mov.setCantidad(d.getCantidad());
                mov.setNota("Salida por venta del pedido #" + idPedido);
                movimientoRepositorio.save(mov);
            }
            pago.setEstado("VALIDADO");
            if (referencia != null) {
                pago.setReferenciaComprobante(referencia);
            }
            pedido.setEstadoPago("VALIDADO");
            pedido.setEstadoEntrega("EN_PREPARACION");
        } else {
            String observacion = Validador.requerido(req.observacion(),
                    "observación del rechazo", 255);
            pago.setEstado("RECHAZADO");
            pago.setObservacion(observacion);
            pedido.setEstadoPago("RECHAZADO");
            pedido.setEstadoEntrega("CANCELADO");
        }
        pago.setIdUsuarioValida(actor.getIdUsuario());
        pago.setFechaValidacion(ahora);
        pedido.setIdUsuarioActualizacion(actor.getIdUsuario());
        pagoRepositorio.save(pago);
        pedidoRepositorio.save(pedido);
    }

    /**
     * Asigna un repartidor activo a un pedido en preparación con pago validado.
     */
    @Transactional
    public void asignar(Asignar req, Usuario actor) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos de asignación son obligatorios.");
        }
        Integer idPedido = idRequerido(req.idPedido(), "pedido");
        Integer idRepartidor = idRequerido(req.idRepartidor(), "repartidor");
        Pedido pedido = pedidoRepositorio.buscarParaActualizar(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("El pedido solicitado no existe."));
        if (!"VALIDADO".equals(pedido.getEstadoPago())
                || !"EN_PREPARACION".equals(pedido.getEstadoEntrega())) {
            throw new IllegalArgumentException(
                    "Solo se puede asignar un pedido con pago validado y en preparación.");
        }
        Usuario repartidor = usuarioRepositorio.findById(idRepartidor)
                .orElseThrow(() -> new IllegalArgumentException("El repartidor seleccionado no existe."));
        if (repartidor.getIdRol() == null || repartidor.getIdRol() != 5 || !repartidor.isActivo()) {
            throw new IllegalArgumentException("Selecciona un repartidor activo.");
        }
        if (entregaRepositorio.findByIdPedido(idPedido).isPresent()) {
            throw new IllegalArgumentException("El pedido ya tiene una entrega asignada.");
        }
        Entrega entrega = new Entrega();
        entrega.setIdPedido(idPedido);
        entrega.setIdRepartidor(idRepartidor);
        entrega.setEstado("ASIGNADA");
        entregaRepositorio.save(entrega);
        pedido.setEstadoEntrega("ASIGNADA");
        pedido.setIdUsuarioActualizacion(actor.getIdUsuario());
        pedidoRepositorio.save(pedido);
    }

    /**
     * Lista las entregas propias de un repartidor.
     */
    @Transactional(readOnly = true)
    public List<Entrega> listarEntregasRepartidor(Usuario actor) {
        List<Entrega> entregas = entregaRepositorio
                .findByIdRepartidorOrderByEstadoAscFechaAsignacionDesc(actor.getIdUsuario());
        for (Entrega e : entregas) {
            enriquecerEntrega(e);
        }
        return entregas;
    }

    private Entrega entregaPropiaParaActualizar(Integer idEntrega, Usuario actor) {
        Integer id = idRequerido(idEntrega, "entrega");
        Entrega entrega = entregaRepositorio.buscarParaActualizar(id)
                .orElseThrow(() -> new IllegalArgumentException("La entrega solicitada no existe."));
        if (!actor.getIdUsuario().equals(entrega.getIdRepartidor())) {
            throw new IllegalArgumentException("La entrega no pertenece al repartidor autenticado.");
        }
        return entrega;
    }

    private void actualizarEstadoPedidoEntrega(Integer idPedido, String estado, Usuario actor) {
        Pedido pedido = pedidoRepositorio.buscarParaActualizar(idPedido)
                .orElseThrow(() -> new IllegalArgumentException("El pedido de la entrega no existe."));
        pedido.setEstadoEntrega(estado);
        pedido.setIdUsuarioActualizacion(actor.getIdUsuario());
        pedidoRepositorio.save(pedido);
    }

    @Transactional
    public void iniciarEntrega(IniciarEntrega req, Usuario actor) {
        if (req == null) {
            throw new IllegalArgumentException("La entrega es obligatoria.");
        }
        Entrega entrega = entregaPropiaParaActualizar(req.idEntrega(), actor);
        if (!"ASIGNADA".equals(entrega.getEstado())) {
            throw new IllegalArgumentException("Solo una entrega asignada puede marcarse como en camino.");
        }
        entrega.setEstado("EN_CAMINO");
        entrega.setFechaSalida(LocalDateTime.now());
        entregaRepositorio.save(entrega);
        actualizarEstadoPedidoEntrega(entrega.getIdPedido(), "EN_CAMINO", actor);
    }

    @Transactional
    public void confirmarEntrega(ConfirmarEntrega req, Usuario actor) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos de confirmación son obligatorios.");
        }
        Entrega entrega = entregaPropiaParaActualizar(req.idEntrega(), actor);
        if (!"EN_CAMINO".equals(entrega.getEstado())) {
            throw new IllegalArgumentException("Solo se puede confirmar una entrega que está en camino.");
        }
        String nombreRecibe = Validador.nombrePersona(req.nombreRecibe(), "nombre de quien recibe");
        String nota = Validador.opcional(req.nota(), "nota de confirmación", 255);
        entrega.setEstado("ENTREGADO");
        entrega.setFechaConfirmacion(LocalDateTime.now());
        entrega.setNombreRecibe(nombreRecibe);
        entrega.setNotaConfirmacion(nota);
        entregaRepositorio.save(entrega);
        actualizarEstadoPedidoEntrega(entrega.getIdPedido(), "ENTREGADO", actor);
    }

    @Transactional
    public void reportarNovedad(NovedadEntrega req, Usuario actor) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos de la novedad son obligatorios.");
        }
        Entrega entrega = entregaPropiaParaActualizar(req.idEntrega(), actor);
        if (!"EN_CAMINO".equals(entrega.getEstado())) {
            throw new IllegalArgumentException("Solo se puede reportar una novedad de una entrega en camino.");
        }
        String tipo = Validador.opcion(req.tipoNovedad(), "tipo de novedad",
                "FALLIDO", "REPROGRAMADO");
        String novedad = Validador.requerido(req.novedad(), "descripción de la novedad", 255);
        entrega.setEstado(tipo);
        entrega.setNovedad(novedad);
        entregaRepositorio.save(entrega);
        actualizarEstadoPedidoEntrega(entrega.getIdPedido(), tipo, actor);
    }

    /**
     * Lista rutas con repartidor y número de entregas.
     */
    @Transactional(readOnly = true)
    public List<Ruta> listarRutas() {
        List<Ruta> rutas = rutaRepositorio.findAllByOrderByFechaDescIdRutaDesc();
        List<Entrega> todas = entregaRepositorio.findAll();
        for (Ruta r : rutas) {
            enriquecerRuta(r, todas);
        }
        return rutas;
    }

    /**
     * Consulta una ruta con entregas ordenadas y entregas disponibles del repartidor.
     */
    @Transactional(readOnly = true)
    public RutaDetalle verRuta(Integer idRuta) {
        Ruta ruta = rutaRepositorio.findById(idRequerido(idRuta, "ruta"))
                .orElseThrow(() -> new IllegalArgumentException("La ruta solicitada no existe."));
        List<Entrega> deRuta = entregaRepositorio.findByIdRutaOrderByOrdenVisitaAsc(ruta.getIdRuta());
        for (Entrega e : deRuta) {
            enriquecerEntrega(e);
        }
        enriquecerRuta(ruta, deRuta);
        List<Entrega> disponibles = new ArrayList<>();
        for (Entrega e : entregaRepositorio.findByEstadoAndIdRutaIsNullOrderByFechaAsignacionAsc("ASIGNADA")) {
            if (ruta.getIdUsuario().equals(e.getIdRepartidor())) {
                enriquecerEntrega(e);
                disponibles.add(e);
            }
        }
        return new RutaDetalle(ruta, deRuta, disponibles);
    }

    /**
     * Crea una ruta para un repartidor activo.
     */
    @Transactional
    public Ruta crearRuta(RutaGuardar req, Usuario actor) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos de la ruta son obligatorios.");
        }
        Integer idRepartidor = idRequerido(req.idRepartidor(), "repartidor");
        Usuario repartidor = usuarioRepositorio.findById(idRepartidor)
                .orElseThrow(() -> new IllegalArgumentException("El repartidor seleccionado no existe."));
        if (repartidor.getIdRol() == null || repartidor.getIdRol() != 5 || !repartidor.isActivo()) {
            throw new IllegalArgumentException("Selecciona un repartidor activo.");
        }
        String nombre = Validador.requerido(req.nombre(), "nombre de la ruta", 100);
        LocalDate fecha = Validador.fechaOpcional(req.fecha(), "fecha de la ruta");
        if (fecha == null) {
            throw new IllegalArgumentException("El campo fecha de la ruta es obligatorio.");
        }
        Ruta ruta = new Ruta();
        ruta.setIdUsuario(idRepartidor);
        ruta.setNombre(nombre);
        ruta.setFecha(fecha);
        ruta = rutaRepositorio.saveAndFlush(ruta);
        ruta.setNombreRepartidor(repartidor.getNombre());
        ruta.setTotalEntregas(0);
        return ruta;
    }

    /**
     * Agrega entregas asignadas del mismo repartidor al final de la ruta.
     */
    @Transactional
    public void agregarEntregas(RutaEntregas req) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos para agregar entregas son obligatorios.");
        }
        Integer idRuta = idRequerido(req.idRuta(), "ruta");
        if (req.idEntregas() == null || req.idEntregas().isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos una entrega.");
        }
        Ruta ruta = rutaRepositorio.buscarParaActualizar(idRuta)
                .orElseThrow(() -> new IllegalArgumentException("La ruta solicitada no existe."));
        List<Entrega> actuales = entregaRepositorio.findByIdRutaOrderByOrdenVisitaAsc(idRuta);
        int siguiente = 0;
        for (Entrega e : actuales) {
            if (e.getOrdenVisita() != null && e.getOrdenVisita() > siguiente) {
                siguiente = e.getOrdenVisita();
            }
        }
        Set<Integer> ids = new HashSet<>();
        for (Integer raw : req.idEntregas()) {
            int idEntrega = idRequerido(raw, "entrega");
            if (!ids.add(idEntrega)) {
                throw new IllegalArgumentException("No repitas una entrega en la misma ruta.");
            }
            Entrega entrega = entregaRepositorio.buscarParaActualizar(idEntrega)
                    .orElseThrow(() -> new IllegalArgumentException("La entrega seleccionada no existe."));
            if (!"ASIGNADA".equals(entrega.getEstado())) {
                throw new IllegalArgumentException("Solo se pueden agregar entregas asignadas a una ruta.");
            }
            if (entrega.getIdRuta() != null) {
                throw new IllegalArgumentException("La entrega ya pertenece a una ruta.");
            }
            if (!ruta.getIdUsuario().equals(entrega.getIdRepartidor())) {
                throw new IllegalArgumentException("La entrega pertenece a otro repartidor.");
            }
            entrega.setIdRuta(idRuta);
            entrega.setOrdenVisita(++siguiente);
            entregaRepositorio.save(entrega);
        }
    }

    /**
     * Reordena las visitas de una ruta validando que estén todas las entregas.
     */
    @Transactional
    public void reordenar(RutaOrden req) {
        if (req == null) {
            throw new IllegalArgumentException("Los datos de ordenamiento son obligatorios.");
        }
        Integer idRuta = idRequerido(req.idRuta(), "ruta");
        rutaRepositorio.buscarParaActualizar(idRuta)
                .orElseThrow(() -> new IllegalArgumentException("La ruta solicitada no existe."));
        List<Entrega> actuales = entregaRepositorio.findByIdRutaOrderByOrdenVisitaAsc(idRuta);
        if (req.orden() == null || req.orden().isEmpty()) {
            throw new IllegalArgumentException("La ruta no tiene entregas para ordenar.");
        }
        if (actuales.isEmpty()) {
            throw new IllegalArgumentException("La ruta no tiene entregas para ordenar.");
        }
        Map<Integer, Integer> nuevos = new HashMap<>();
        Set<Integer> ordenes = new HashSet<>();
        for (OrdenItem item : req.orden()) {
            if (item == null || item.idEntrega() == null) {
                throw new IllegalArgumentException("El identificador de la entrega es obligatorio.");
            }
            int idEntrega = Validador.enteroPositivo(texto(item.idEntrega()), "entrega");
            if (item.orden() == null) {
                throw new IllegalArgumentException("El campo orden de visita es obligatorio.");
            }
            int orden = Validador.enteroPositivo(texto(item.orden()), "orden de visita");
            if (!ordenes.add(orden)) {
                throw new IllegalArgumentException("Cada entrega debe tener un orden de visita único.");
            }
            nuevos.put(idEntrega, orden);
        }
        if (nuevos.size() != actuales.size() || nuevos.size() != ordenes.size()) {
            throw new IllegalArgumentException("Debes enviar todas las entregas de la ruta con un orden único.");
        }
        Map<Integer, Entrega> porId = new HashMap<>();
        for (Entrega e : actuales) {
            if (!nuevos.containsKey(e.getIdEntrega())) {
                throw new IllegalArgumentException("Debes enviar todas las entregas de la ruta con un orden único.");
            }
            porId.put(e.getIdEntrega(), e);
        }
        for (Entrega e : actuales) {
            e.setOrdenVisita(null);
            entregaRepositorio.save(e);
        }
        entregaRepositorio.flush();
        for (Map.Entry<Integer, Integer> entry : nuevos.entrySet()) {
            Entrega e = porId.get(entry.getKey());
            e.setOrdenVisita(entry.getValue());
            entregaRepositorio.save(e);
        }
        entregaRepositorio.flush();
    }
}
