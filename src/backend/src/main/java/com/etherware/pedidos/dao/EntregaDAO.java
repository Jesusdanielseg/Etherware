package com.etherware.pedidos.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.comun.util.Validador;
import com.etherware.pedidos.modelo.Entrega;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Gestiona la asignación y el ciclo de vida de las entregas de los repartidores.
 */
public class EntregaDAO {

    private static final String SELECT_BASE =
            "SELECT e.id_entrega, e.id_pedido, e.id_repartidor, e.id_ruta, e.orden_visita, "
            + "e.estado, e.fecha_asignacion, e.fecha_salida, e.fecha_confirmacion, "
            + "e.nombre_recibe, e.nota_confirmacion, e.novedad, e.fecha_actualizacion, "
            + "p.id_cliente, p.direccion_entrega, p.total AS total_pedido, "
            + "p.estado_pago AS estado_pago_pedido, p.estado_entrega AS estado_pedido, "
            + "c.nombre AS nombre_cliente, c.telefono AS telefono_cliente, "
            + "u.nombre AS nombre_repartidor, r.nombre AS nombre_ruta "
            + "FROM entregas e INNER JOIN pedidos p ON p.id_pedido = e.id_pedido "
            + "INNER JOIN clientes c ON c.id_cliente = p.id_cliente "
            + "INNER JOIN usuarios u ON u.id_usuario = e.id_repartidor "
            + "LEFT JOIN rutas r ON r.id_ruta = e.id_ruta ";

    /**
     * Busca la entrega asociada a un pedido.
     */
    public Entrega buscarPorPedido(int idPedido) {
        String sql = SELECT_BASE + "WHERE e.id_pedido = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPedido);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar la entrega del pedido.", ex);
        }
    }

    /**
     * Lista las entregas de una ruta ordenadas por número de parada.
     */
    public List<Entrega> listarPorRuta(int idRuta) {
        String sql = SELECT_BASE + "WHERE e.id_ruta = ? "
                + "ORDER BY (e.orden_visita IS NULL), e.orden_visita, e.id_entrega";
        return consultarLista(sql, idRuta);
    }

    /**
     * Lista las entregas ASIGNADA del repartidor que aún no tienen ruta.
     */
    public List<Entrega> listarDisponiblesParaRuta(int idRepartidor) {
        String sql = SELECT_BASE + "WHERE e.id_repartidor = ? AND e.estado = 'ASIGNADA' "
                + "AND e.id_ruta IS NULL ORDER BY e.fecha_asignacion, e.id_entrega";
        return consultarLista(sql, idRepartidor);
    }

    /**
     * Lista todas las entregas asignadas a un repartidor para su vista móvil.
     */
    public List<Entrega> listarPorRepartidor(int idRepartidor) {
        String sql = SELECT_BASE + "WHERE e.id_repartidor = ? "
                + "ORDER BY CASE e.estado WHEN 'EN_CAMINO' THEN 0 WHEN 'ASIGNADA' THEN 1 "
                + "WHEN 'REPROGRAMADO' THEN 2 WHEN 'FALLIDO' THEN 3 ELSE 4 END, "
                + "e.fecha_asignacion DESC, e.id_entrega DESC";
        return consultarLista(sql, idRepartidor);
    }

    /**
     * Lista las entregas en un estado determinado para el tablero o seguimiento.
     */
    public int contarPorEstado(String estado) {
        String sql = "SELECT COUNT(*) FROM entregas WHERE estado = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, estado);
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el conteo de entregas.", ex);
        }
    }

    /**
     * Marca una entrega ASIGNADA como EN_CAMINO registrando la fecha de salida.
     */
    public void iniciarEntrega(int idEntrega, int idRepartidor) {
        ejecutarTransicion(idEntrega, idRepartidor,
                new String[] {"ASIGNADA"},
                "Solo una entrega asignada puede marcarse como en camino.",
                conexion -> {
                    String sql = "UPDATE entregas SET estado = 'EN_CAMINO', "
                            + "fecha_salida = COALESCE(fecha_salida, NOW()) WHERE id_entrega = ?";
                    try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                        sentencia.setInt(1, idEntrega);
                        sentencia.executeUpdate();
                    }
                },
                "EN_CAMINO");
    }

    /**
     * Confirma una entrega entregada con el nombre de quien recibe.
     */
    public void confirmarEntrega(int idEntrega, int idRepartidor, String nombreRecibe,
            String nota) {
        final String nombre = Validador.requerido(nombreRecibe, "nombre de quien recibe", 100);
        final String notaValida = Validador.opcional(nota, "nota de confirmación", 255);
        ejecutarTransicion(idEntrega, idRepartidor,
                new String[] {"EN_CAMINO"},
                "Solo se puede confirmar una entrega que está en camino.",
                conexion -> {
                    String sql = "UPDATE entregas SET estado = 'ENTREGADO', "
                            + "fecha_confirmacion = NOW(), nombre_recibe = ?, "
                            + "nota_confirmacion = ?, novedad = NULL WHERE id_entrega = ?";
                    try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                        sentencia.setString(1, nombre);
                        sentencia.setString(2, notaValida);
                        sentencia.setInt(3, idEntrega);
                        sentencia.executeUpdate();
                    }
                },
                "ENTREGADO");
    }

    /**
     * Reporta una novedad que deja la entrega FALLIDA o REPROGRAMADA.
     */
    public void reportarNovedad(int idEntrega, int idRepartidor, boolean reprogramar,
            String novedad) {
        final String detalle = Validador.requerido(novedad, "novedad", 255);
        final String nuevoEstado = reprogramar ? "REPROGRAMADO" : "FALLIDO";
        ejecutarTransicion(idEntrega, idRepartidor,
                new String[] {"EN_CAMINO"},
                "Solo se puede reportar novedad en una entrega que está en camino.",
                conexion -> {
                    String sql = "UPDATE entregas SET estado = ?, novedad = ?, "
                            + "fecha_confirmacion = NULL, nombre_recibe = NULL, "
                            + "nota_confirmacion = NULL WHERE id_entrega = ?";
                    try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                        sentencia.setString(1, nuevoEstado);
                        sentencia.setString(2, detalle);
                        sentencia.setInt(3, idEntrega);
                        sentencia.executeUpdate();
                    }
                },
                nuevoEstado);
    }

    private void ejecutarTransicion(int idEntrega, int idRepartidor, String[] estadosPermitidos,
            String mensajeEstado, AccionEntrega accion, String nuevoEstadoPedido) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int idPedido;
                String sql = "SELECT id_pedido, id_repartidor, estado FROM entregas "
                        + "WHERE id_entrega = ? FOR UPDATE";
                try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
                    sentencia.setInt(1, idEntrega);
                    try (ResultSet resultado = sentencia.executeQuery()) {
                        if (!resultado.next()) {
                            throw new IllegalArgumentException("La entrega no existe.");
                        }
                        if (resultado.getInt("id_repartidor") != idRepartidor) {
                            throw new IllegalArgumentException(
                                    "No puedes gestionar una entrega asignada a otro repartidor.");
                        }
                        String estado = resultado.getString("estado");
                        boolean permitido = false;
                        for (String candidato : estadosPermitidos) {
                            permitido = permitido || candidato.equals(estado);
                        }
                        if (!permitido) {
                            throw new IllegalArgumentException(mensajeEstado);
                        }
                        idPedido = resultado.getInt("id_pedido");
                    }
                }
                accion.ejecutar(conexion);
                String sqlPedido = "UPDATE pedidos SET estado_entrega = ?, "
                        + "id_usuario_actualizacion = ? WHERE id_pedido = ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlPedido)) {
                    sentencia.setString(1, nuevoEstadoPedido);
                    sentencia.setInt(2, idRepartidor);
                    sentencia.setInt(3, idPedido);
                    sentencia.executeUpdate();
                }
                conexion.commit();
            } catch (SQLException ex) {
                revertir(conexion);
                throw new DAOException("No se pudo actualizar el estado de la entrega.", ex);
            } catch (RuntimeException ex) {
                revertir(conexion);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo conectar para actualizar la entrega.", ex);
        }
    }

    private List<Entrega> consultarLista(String sql, int parametro) {
        List<Entrega> entregas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, parametro);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    entregas.add(mapear(resultado));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de entregas.", ex);
        }
        return entregas;
    }

    private void revertir(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException ex) {
            // Se conserva la excepción original.
        }
    }

    private Entrega mapear(ResultSet resultado) throws SQLException {
        Entrega entrega = new Entrega();
        entrega.setIdEntrega(resultado.getInt("id_entrega"));
        entrega.setIdPedido(resultado.getInt("id_pedido"));
        entrega.setIdRepartidor(resultado.getInt("id_repartidor"));
        int idRuta = resultado.getInt("id_ruta");
        entrega.setIdRuta(resultado.wasNull() ? null : idRuta);
        int orden = resultado.getInt("orden_visita");
        entrega.setOrdenVisita(resultado.wasNull() ? null : orden);
        entrega.setEstado(resultado.getString("estado"));
        entrega.setFechaAsignacion(aLocalDateTime(resultado.getTimestamp("fecha_asignacion")));
        entrega.setFechaSalida(aLocalDateTime(resultado.getTimestamp("fecha_salida")));
        entrega.setFechaConfirmacion(aLocalDateTime(resultado.getTimestamp("fecha_confirmacion")));
        entrega.setNombreRecibe(resultado.getString("nombre_recibe"));
        entrega.setNotaConfirmacion(resultado.getString("nota_confirmacion"));
        entrega.setNovedad(resultado.getString("novedad"));
        entrega.setFechaActualizacion(aLocalDateTime(resultado.getTimestamp("fecha_actualizacion")));
        entrega.setIdCliente(resultado.getInt("id_cliente"));
        entrega.setDireccionEntrega(resultado.getString("direccion_entrega"));
        entrega.setTotalPedido(resultado.getBigDecimal("total_pedido"));
        entrega.setEstadoPagoPedido(resultado.getString("estado_pago_pedido"));
        entrega.setEstadoPedido(resultado.getString("estado_pedido"));
        entrega.setNombreCliente(resultado.getString("nombre_cliente"));
        entrega.setTelefonoCliente(resultado.getString("telefono_cliente"));
        entrega.setNombreRepartidor(resultado.getString("nombre_repartidor"));
        entrega.setNombreRuta(resultado.getString("nombre_ruta"));
        return entrega;
    }

    private java.time.LocalDateTime aLocalDateTime(Timestamp valor) {
        return valor == null ? null : valor.toLocalDateTime();
    }

    @FunctionalInterface
    private interface AccionEntrega {
        void ejecutar(Connection conexion) throws SQLException;
    }
}
