package com.etherware.pedidos.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.pedidos.modelo.Pago;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

/**
 * Consulta el pago registrado para un pedido.
 */
public class PagoDAO {

    /**
     * Busca el pago asociado a un pedido, incluyendo el nombre de quien lo validó.
     */
    public Pago buscarPorPedido(int idPedido) {
        String sql = "SELECT pg.id_pago, pg.id_pedido, pg.monto, pg.metodo, "
                + "pg.referencia_comprobante, pg.estado, pg.observacion, "
                + "pg.id_usuario_valida, u.nombre AS nombre_usuario_valida, "
                + "pg.fecha_registro, pg.fecha_validacion "
                + "FROM pagos pg LEFT JOIN usuarios u ON u.id_usuario = pg.id_usuario_valida "
                + "WHERE pg.id_pedido = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPedido);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }
                Pago pago = new Pago();
                pago.setIdPago(resultado.getInt("id_pago"));
                pago.setIdPedido(resultado.getInt("id_pedido"));
                pago.setMonto(resultado.getBigDecimal("monto"));
                pago.setMetodo(resultado.getString("metodo"));
                pago.setReferenciaComprobante(resultado.getString("referencia_comprobante"));
                pago.setEstado(resultado.getString("estado"));
                pago.setObservacion(resultado.getString("observacion"));
                int idValida = resultado.getInt("id_usuario_valida");
                pago.setIdUsuarioValida(resultado.wasNull() ? null : idValida);
                pago.setNombreUsuarioValida(resultado.getString("nombre_usuario_valida"));
                Timestamp registro = resultado.getTimestamp("fecha_registro");
                Timestamp validacion = resultado.getTimestamp("fecha_validacion");
                pago.setFechaRegistro(registro == null ? null : registro.toLocalDateTime());
                pago.setFechaValidacion(validacion == null ? null : validacion.toLocalDateTime());
                return pago;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el pago del pedido.", ex);
        }
    }
}
