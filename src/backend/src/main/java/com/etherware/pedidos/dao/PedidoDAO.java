package com.etherware.pedidos.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.comun.util.EnlaceWhatsApp;
import com.etherware.comun.util.Formato;
import com.etherware.comun.util.Validador;
import com.etherware.inventario.dao.MovimientoInventarioDAO;
import com.etherware.inventario.modelo.MovimientoInventario;
import com.etherware.pedidos.modelo.DetallePedido;
import com.etherware.pedidos.modelo.Pedido;
import com.etherware.seguridad.modelo.RolSistema;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Gestiona pedidos, sus detalles, pagos y asignación de entregas mediante transacciones JDBC.
 */
public class PedidoDAO {

    private static final MovimientoInventarioDAO MOVIMIENTO_DAO = new MovimientoInventarioDAO();

    private static final String SELECT_PEDIDO =
            "SELECT p.id_pedido, p.id_cliente, p.id_lead, p.id_usuario, p.estado_pago, "
            + "p.estado_entrega, p.total, p.enlace_whatsapp, p.direccion_entrega, "
            + "p.id_usuario_actualizacion, p.fecha_creacion, p.fecha_actualizacion, "
            + "c.nombre AS nombre_cliente, c.telefono AS telefono_cliente, "
            + "u.nombre AS nombre_usuario "
            + "FROM pedidos p INNER JOIN clientes c ON c.id_cliente = p.id_cliente "
            + "INNER JOIN usuarios u ON u.id_usuario = p.id_usuario ";

    /**
     * Lista pedidos con filtros opcionales de estado de pago, entrega y búsqueda de texto.
     */
    public List<Pedido> listar(String estadoPago, String estadoEntrega, String busqueda) {
        StringBuilder sql = new StringBuilder(SELECT_PEDIDO).append("WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (estadoPago != null && !estadoPago.isBlank()) {
            sql.append("AND p.estado_pago = ? ");
            parametros.add(estadoPago.trim());
        }
        if (estadoEntrega != null && !estadoEntrega.isBlank()) {
            sql.append("AND p.estado_entrega = ? ");
            parametros.add(estadoEntrega.trim());
        }
        if (busqueda != null && !busqueda.isBlank()) {
            String patron = "%" + busqueda.trim() + "%";
            sql.append("AND (c.nombre LIKE ? OR c.telefono LIKE ? OR p.direccion_entrega LIKE ? "
                    + "OR CAST(p.id_pedido AS CHAR) LIKE ?) ");
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }
        sql.append("ORDER BY p.fecha_creacion DESC, p.id_pedido DESC");

        List<Pedido> pedidos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                sentencia.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    pedidos.add(mapearPedido(resultado));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de pedidos.", ex);
        }
        return pedidos;
    }

    /**
     * Busca un pedido por identificador.
     */
    public Pedido buscarPorId(int idPedido) {
        String sql = SELECT_PEDIDO + "WHERE p.id_pedido = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPedido);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapearPedido(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el pedido.", ex);
        }
    }

    /**
     * Lista los productos y cantidades de un pedido con su precio histórico.
     */
    public List<DetallePedido> listarDetalles(int idPedido) {
        String sql = "SELECT d.id_detalle, d.id_pedido, d.id_producto, pr.nombre AS nombre_producto, "
                + "d.cantidad, d.precio_unitario, d.subtotal "
                + "FROM detalle_pedidos d INNER JOIN productos pr ON pr.id_producto = d.id_producto "
                + "WHERE d.id_pedido = ? ORDER BY d.id_detalle";
        List<DetallePedido> detalles = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPedido);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    DetallePedido detalle = new DetallePedido();
                    detalle.setIdDetalle(resultado.getInt("id_detalle"));
                    detalle.setIdPedido(resultado.getInt("id_pedido"));
                    detalle.setIdProducto(resultado.getInt("id_producto"));
                    detalle.setNombreProducto(resultado.getString("nombre_producto"));
                    detalle.setCantidad(resultado.getInt("cantidad"));
                    detalle.setPrecioUnitario(resultado.getBigDecimal("precio_unitario"));
                    detalle.setSubtotal(resultado.getBigDecimal("subtotal"));
                    detalles.add(detalle);
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudieron consultar los productos del pedido.", ex);
        }
        return detalles;
    }

    /**
     * Crea el pedido, sus detalles y el pago pendiente en una sola transacción. Comprueba
     * disponibilidad de stock y guarda el enlace de WhatsApp con el resumen del pedido.
     */
    public int crearPedido(int idCliente, Integer idLead, int idUsuario, String direccionEntrega,
            List<DetallePedido> items, String metodoPago, String referencia,
            String telefonoNegocio, String nombreCliente, String telefonoCliente) {
        String direccion = Validador.requerido(direccionEntrega, "dirección de entrega", 255);
        String metodo = Validador.opcion(metodoPago, "método de pago",
                "TRANSFERENCIA", "NEQUI", "EFECTIVO", "DAVIPLATA");
        String referenciaLimpia = Validador.opcional(referencia, "referencia de pago", 100);
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Agrega al menos un producto al pedido.");
        }
        Set<Integer> productosVistos = new HashSet<>();
        for (DetallePedido item : items) {
            if (item.getIdProducto() <= 0 || item.getCantidad() <= 0) {
                throw new IllegalArgumentException("Cada producto debe tener una cantidad mayor que cero.");
            }
            if (!productosVistos.add(item.getIdProducto())) {
                throw new IllegalArgumentException(
                        "Un producto no puede aparecer repetido en el mismo pedido.");
            }
        }

        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                List<DetallePedido> validados = new ArrayList<>();
                BigDecimal total = BigDecimal.ZERO;
                for (DetallePedido item : items) {
                    DetallePedido validado = validarProductoPedido(conexion, item);
                    validados.add(validado);
                    total = total.add(validado.getSubtotal());
                }

                int idPedido = insertarPedido(conexion, idCliente, idLead, idUsuario,
                        direccion, total);
                for (DetallePedido detalle : validados) {
                    insertarDetalle(conexion, idPedido, detalle);
                }
                insertarPagoPendiente(conexion, idPedido, total, metodo, referenciaLimpia);

                String mensaje = construirMensajePedido(idPedido, validados, total,
                        nombreCliente, telefonoCliente, direccion);
                String enlace = EnlaceWhatsApp.construir(
                        telefonoNegocio == null || telefonoNegocio.isBlank()
                                ? "573001234567" : telefonoNegocio,
                        mensaje);
                actualizarEnlace(conexion, idPedido, enlace);
                conexion.commit();
                return idPedido;
            } catch (SQLException ex) {
                revertir(conexion);
                throw new DAOException("No se pudo registrar el pedido.", ex);
            } catch (RuntimeException ex) {
                revertir(conexion);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo conectar para registrar el pedido.", ex);
        }
    }

    /**
     * Valida o rechaza manualmente el pago de un pedido. Al aprobar descuenta stock y
     * registra los movimientos de salida dentro de la misma transacción.
     */
    public void validarPago(int idPedido, int idUsuario, boolean aprobar,
            String observacion, String referencia) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                bloquearPedidoParaPago(conexion, idPedido);
                if (aprobar) {
                    aprobarPago(conexion, idPedido, idUsuario, observacion, referencia);
                } else {
                    rechazarPago(conexion, idPedido, idUsuario, observacion);
                }
                conexion.commit();
            } catch (SQLException ex) {
                revertir(conexion);
                throw new DAOException("No se pudo actualizar el estado del pago.", ex);
            } catch (RuntimeException ex) {
                revertir(conexion);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo conectar para validar el pago.", ex);
        }
    }

    /**
     * Asigna un repartidor activo a un pedido en preparación creando su entrega ASIGNADA.
     */
    public void asignarRepartidor(int idPedido, int idRepartidor, int idUsuarioActualizacion) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                String estadoPago;
                String estadoEntrega;
                String sqlPedido = "SELECT estado_pago, estado_entrega FROM pedidos "
                        + "WHERE id_pedido = ? FOR UPDATE";
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlPedido)) {
                    sentencia.setInt(1, idPedido);
                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalArgumentException("El pedido no existe.");
                        }
                        estadoPago = resultado.getString("estado_pago");
                        estadoEntrega = resultado.getString("estado_entrega");
                    }
                }
                if (!"VALIDADO".equals(estadoPago) || !"EN_PREPARACION".equals(estadoEntrega)) {
                    throw new IllegalArgumentException(
                            "Solo se pueden asignar pedidos con pago validado y en preparación.");
                }
                String sqlExiste = "SELECT id_entrega FROM entregas WHERE id_pedido = ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlExiste)) {
                    sentencia.setInt(1, idPedido);
                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (resultado.next()) {
                            throw new IllegalArgumentException(
                                    "El pedido ya tiene una entrega asignada.");
                        }
                    }
                }
                validarRepartidorActivo(conexion, idRepartidor);
                String sqlInsertar = "INSERT INTO entregas (id_pedido, id_repartidor, estado) "
                        + "VALUES (?, ?, 'ASIGNADA')";
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlInsertar)) {
                    sentencia.setInt(1, idPedido);
                    sentencia.setInt(2, idRepartidor);
                    sentencia.executeUpdate();
                }
                String sqlActualizar = "UPDATE pedidos SET estado_entrega = 'ASIGNADA', "
                        + "id_usuario_actualizacion = ? WHERE id_pedido = ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlActualizar)) {
                    sentencia.setInt(1, idUsuarioActualizacion);
                    sentencia.setInt(2, idPedido);
                    sentencia.executeUpdate();
                }
                conexion.commit();
            } catch (SQLException ex) {
                revertir(conexion);
                throw new DAOException("No se pudo asignar el repartidor al pedido.", ex);
            } catch (RuntimeException ex) {
                revertir(conexion);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo conectar para asignar el repartidor.", ex);
        }
    }

    private DetallePedido validarProductoPedido(Connection conexion, DetallePedido item)
            throws SQLException {
        String sql = "SELECT nombre, precio, stock_actual, activo FROM productos "
                + "WHERE id_producto = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, item.getIdProducto());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next() || !resultado.getBoolean("activo")) {
                    throw new IllegalArgumentException(
                            "Uno de los productos seleccionados no existe o está inactivo.");
                }
                String nombre = resultado.getString("nombre");
                int stock = resultado.getInt("stock_actual");
                if (stock < item.getCantidad()) {
                    throw new IllegalArgumentException("Stock insuficiente para " + nombre
                            + ". Disponible: " + stock + " unidades.");
                }
                BigDecimal precio = resultado.getBigDecimal("precio");
                DetallePedido validado = new DetallePedido(item.getIdProducto(), item.getCantidad());
                validado.setNombreProducto(nombre);
                validado.setPrecioUnitario(precio);
                validado.setSubtotal(precio.multiply(BigDecimal.valueOf(item.getCantidad())));
                return validado;
            }
        }
    }

    private int insertarPedido(Connection conexion, int idCliente, Integer idLead, int idUsuario,
            String direccion, BigDecimal total) throws SQLException {
        String sql = "INSERT INTO pedidos (id_cliente, id_lead, id_usuario, estado_pago, "
                + "estado_entrega, total, direccion_entrega) "
                + "VALUES (?, ?, ?, 'PENDIENTE', 'PENDIENTE', ?, ?)";
        try (PreparedStatement sentencia =
                conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, idCliente);
            if (idLead == null) {
                sentencia.setNull(2, java.sql.Types.INTEGER);
            } else {
                sentencia.setInt(2, idLead);
            }
            sentencia.setInt(3, idUsuario);
            sentencia.setBigDecimal(4, total);
            sentencia.setString(5, direccion);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    return claves.getInt(1);
                }
            }
        }
        throw new DAOException("No se generó el identificador del pedido.", null);
    }

    private void insertarDetalle(Connection conexion, int idPedido, DetallePedido detalle)
            throws SQLException {
        String sql = "INSERT INTO detalle_pedidos (id_pedido, id_producto, cantidad, "
                + "precio_unitario) VALUES (?, ?, ?, ?)";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPedido);
            sentencia.setInt(2, detalle.getIdProducto());
            sentencia.setInt(3, detalle.getCantidad());
            sentencia.setBigDecimal(4, detalle.getPrecioUnitario());
            sentencia.executeUpdate();
        }
    }

    private void insertarPagoPendiente(Connection conexion, int idPedido, BigDecimal total,
            String metodo, String referencia) throws SQLException {
        String sql = "INSERT INTO pagos (id_pedido, monto, metodo, referencia_comprobante, "
                + "estado) VALUES (?, ?, ?, ?, 'PENDIENTE')";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPedido);
            sentencia.setBigDecimal(2, total);
            sentencia.setString(3, metodo);
            sentencia.setString(4, referencia);
            sentencia.executeUpdate();
        }
    }

    private void actualizarEnlace(Connection conexion, int idPedido, String enlace)
            throws SQLException {
        String sql = "UPDATE pedidos SET enlace_whatsapp = ? WHERE id_pedido = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, enlace);
            sentencia.setInt(2, idPedido);
            sentencia.executeUpdate();
        }
    }

    private String construirMensajePedido(int idPedido, List<DetallePedido> detalles,
            BigDecimal total, String nombreCliente, String telefonoCliente, String direccion) {
        StringBuilder mensaje = new StringBuilder("Hola Fresitas, quiero confirmar el pedido #");
        mensaje.append(idPedido).append(": ");
        for (int i = 0; i < detalles.size(); i++) {
            DetallePedido detalle = detalles.get(i);
            if (i > 0) {
                mensaje.append(", ");
            }
            mensaje.append(detalle.getCantidad()).append(" x ")
                    .append(detalle.getNombreProducto());
        }
        mensaje.append(". Total: ").append(Formato.moneda(total));
        if (nombreCliente != null) {
            mensaje.append(". Cliente: ").append(nombreCliente);
        }
        if (telefonoCliente != null) {
            mensaje.append(" (").append(telefonoCliente).append(")");
        }
        mensaje.append(". Entrega: ").append(direccion);
        return mensaje.toString();
    }

    private void bloquearPedidoParaPago(Connection conexion, int idPedido) throws SQLException {
        String sql = "SELECT estado_pago FROM pedidos WHERE id_pedido = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPedido);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException("El pedido no existe.");
                }
                if (!"PENDIENTE".equals(resultado.getString("estado_pago"))) {
                    throw new IllegalArgumentException(
                            "El pago de este pedido ya fue procesado anteriormente.");
                }
            }
        }
        String sqlPago = "SELECT estado FROM pagos WHERE id_pedido = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlPago)) {
            sentencia.setInt(1, idPedido);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException("El pedido no tiene un pago registrado.");
                }
                if (!"PENDIENTE".equals(resultado.getString("estado"))) {
                    throw new IllegalArgumentException(
                            "El pago de este pedido ya fue procesado anteriormente.");
                }
            }
        }
    }

    private void aprobarPago(Connection conexion, int idPedido, int idUsuario,
            String observacion, String referencia) throws SQLException {
        String obs = Validador.opcional(observacion, "observación", 255);
        String ref = Validador.opcional(referencia, "referencia de pago", 100);
        List<DetallePedido> detalles = new ArrayList<>();
        String sqlDetalles = "SELECT d.id_producto, d.cantidad, pr.nombre, pr.stock_actual "
                + "FROM detalle_pedidos d INNER JOIN productos pr ON pr.id_producto = d.id_producto "
                + "WHERE d.id_pedido = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlDetalles)) {
            sentencia.setInt(1, idPedido);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    int stock = resultado.getInt("stock_actual");
                    int cantidad = resultado.getInt("cantidad");
                    String nombre = resultado.getString("nombre");
                    if (stock < cantidad) {
                        throw new IllegalArgumentException("Stock insuficiente para " + nombre
                                + ". Disponible: " + stock + " unidades.");
                    }
                    DetallePedido detalle = new DetallePedido(
                            resultado.getInt("id_producto"), cantidad);
                    detalle.setNombreProducto(nombre);
                    detalles.add(detalle);
                }
            }
        }
        if (detalles.isEmpty()) {
            throw new IllegalArgumentException("El pedido no tiene productos para descontar.");
        }

        String sqlPago = "UPDATE pagos SET estado = 'VALIDADO', observacion = ?, "
                + "referencia_comprobante = COALESCE(?, referencia_comprobante), "
                + "id_usuario_valida = ?, fecha_validacion = NOW() WHERE id_pedido = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlPago)) {
            sentencia.setString(1, obs);
            sentencia.setString(2, ref);
            sentencia.setInt(3, idUsuario);
            sentencia.setInt(4, idPedido);
            sentencia.executeUpdate();
        }
        String sqlPedido = "UPDATE pedidos SET estado_pago = 'VALIDADO', "
                + "estado_entrega = 'EN_PREPARACION', id_usuario_actualizacion = ? "
                + "WHERE id_pedido = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlPedido)) {
            sentencia.setInt(1, idUsuario);
            sentencia.setInt(2, idPedido);
            sentencia.executeUpdate();
        }
        for (DetallePedido detalle : detalles) {
            MovimientoInventario movimiento = new MovimientoInventario();
            movimiento.setIdProducto(detalle.getIdProducto());
            movimiento.setIdUsuario(idUsuario);
            movimiento.setTipoMovimiento("SALIDA");
            movimiento.setCantidad(detalle.getCantidad());
            movimiento.setNota("Salida por venta del pedido #" + idPedido);
            MOVIMIENTO_DAO.registrarEnTransaccion(conexion, movimiento);
        }
    }

    private void rechazarPago(Connection conexion, int idPedido, int idUsuario,
            String observacion) throws SQLException {
        String obs = Validador.requerido(observacion, "observación del rechazo", 255);
        String sqlPago = "UPDATE pagos SET estado = 'RECHAZADO', observacion = ?, "
                + "id_usuario_valida = ?, fecha_validacion = NOW() WHERE id_pedido = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlPago)) {
            sentencia.setString(1, obs);
            sentencia.setInt(2, idUsuario);
            sentencia.setInt(3, idPedido);
            sentencia.executeUpdate();
        }
        String sqlPedido = "UPDATE pedidos SET estado_pago = 'RECHAZADO', "
                + "estado_entrega = 'CANCELADO', id_usuario_actualizacion = ? "
                + "WHERE id_pedido = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sqlPedido)) {
            sentencia.setInt(1, idUsuario);
            sentencia.setInt(2, idPedido);
            sentencia.executeUpdate();
        }
    }

    private void validarRepartidorActivo(Connection conexion, int idRepartidor)
            throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios WHERE id_usuario = ? AND activo = 1 "
                + "AND id_rol = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idRepartidor);
            sentencia.setInt(2, RolSistema.REPARTIDOR.getIdRol());
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException(
                            "El repartidor seleccionado no existe, está inactivo o no tiene ese rol.");
                }
            }
        }
    }

    private void revertir(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException ex) {
            // Se ignora el error de rollback para conservar el mensaje original.
        }
    }

    private Pedido mapearPedido(ResultSet resultado) throws SQLException {
        Pedido pedido = new Pedido();
        pedido.setIdPedido(resultado.getInt("id_pedido"));
        pedido.setIdCliente(resultado.getInt("id_cliente"));
        pedido.setIdLead(resultado.getObject("id_lead") == null
                ? null : resultado.getInt("id_lead"));
        pedido.setIdUsuario(resultado.getInt("id_usuario"));
        pedido.setEstadoPago(resultado.getString("estado_pago"));
        pedido.setEstadoEntrega(resultado.getString("estado_entrega"));
        pedido.setTotal(resultado.getBigDecimal("total"));
        pedido.setEnlaceWhatsapp(resultado.getString("enlace_whatsapp"));
        pedido.setDireccionEntrega(resultado.getString("direccion_entrega"));
        int idActualizacion = resultado.getInt("id_usuario_actualizacion");
        pedido.setIdUsuarioActualizacion(resultado.wasNull() ? null : idActualizacion);
        Timestamp creacion = resultado.getTimestamp("fecha_creacion");
        Timestamp actualizacion = resultado.getTimestamp("fecha_actualizacion");
        pedido.setFechaCreacion(creacion == null ? null : creacion.toLocalDateTime());
        pedido.setFechaActualizacion(
                actualizacion == null ? null : actualizacion.toLocalDateTime());
        pedido.setNombreCliente(resultado.getString("nombre_cliente"));
        pedido.setTelefonoCliente(resultado.getString("telefono_cliente"));
        pedido.setNombreUsuario(resultado.getString("nombre_usuario"));
        return pedido;
    }
}
