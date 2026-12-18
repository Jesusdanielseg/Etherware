package com.etherware.dashboard.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.dashboard.modelo.ResumenDashboard;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas agregadas que alimentan el tablero administrativo.
 */
public class DashboardDAO {

    /**
     * Genera el resumen de indicadores para el rango de fechas indicado.
     */
    public ResumenDashboard generar(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior a la fecha final.");
        }
        ResumenDashboard resumen = new ResumenDashboard();
        resumen.setFechaGeneracion(LocalDateTime.now());
        cargarPedidos(resumen, desde, hasta);
        cargarTopProductos(resumen, desde, hasta);
        cargarAlertas(resumen);
        cargarLeads(resumen);
        cargarEntregas(resumen);
        return resumen;
    }

    private void cargarPedidos(ResumenDashboard resumen, LocalDate desde, LocalDate hasta) {
        StringBuilder sql = new StringBuilder(
                "SELECT COUNT(*) AS total, "
                + "COALESCE(SUM(CASE WHEN estado_pago = 'VALIDADO' THEN total ELSE 0 END), 0) "
                + "AS ventas, "
                + "SUM(CASE WHEN estado_pago = 'PENDIENTE' THEN 1 ELSE 0 END) AS pendientes, "
                + "SUM(CASE WHEN estado_entrega = 'ENTREGADO' THEN 1 ELSE 0 END) AS entregados "
                + "FROM pedidos WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        agregarRangoFechas(sql, parametros, "fecha_creacion", desde, hasta);
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    resumen.setTotalPedidos(resultado.getInt("total"));
                    resumen.setTotalVentas(resultado.getBigDecimal("ventas") == null
                            ? BigDecimal.ZERO : resultado.getBigDecimal("ventas"));
                    resumen.setPedidosPendientesPago(resultado.getInt("pendientes"));
                    resumen.setPedidosEntregados(resultado.getInt("entregados"));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudieron calcular los indicadores de pedidos.", ex);
        }
    }

    private void cargarTopProductos(ResumenDashboard resumen, LocalDate desde, LocalDate hasta) {
        StringBuilder sql = new StringBuilder(
                "SELECT pr.nombre, SUM(d.cantidad) AS cantidad, "
                + "SUM(d.cantidad * d.precio_unitario) AS valor "
                + "FROM detalle_pedidos d INNER JOIN pedidos p ON p.id_pedido = d.id_pedido "
                + "INNER JOIN productos pr ON pr.id_producto = d.id_producto "
                + "WHERE p.estado_pago = 'VALIDADO' ");
        List<Object> parametros = new ArrayList<>();
        agregarRangoFechas(sql, parametros, "p.fecha_creacion", desde, hasta);
        sql.append("GROUP BY pr.id_producto, pr.nombre "
                + "ORDER BY cantidad DESC, valor DESC LIMIT 5");
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    ResumenDashboard.ProductoVendido producto = new ResumenDashboard.ProductoVendido();
                    producto.setNombre(resultado.getString("nombre"));
                    producto.setCantidad(resultado.getInt("cantidad"));
                    producto.setValor(resultado.getBigDecimal("valor"));
                    resumen.getTopProductos().add(producto);
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo calcular el ranking de productos.", ex);
        }
    }

    private void cargarAlertas(ResumenDashboard resumen) {
        String sql = "SELECT tipo, nombre, stock_actual, stock_minimo FROM ("
                + "SELECT 'Producto' AS tipo, nombre, stock_actual, stock_minimo "
                + "FROM productos WHERE activo = 1 AND stock_actual <= stock_minimo "
                + "UNION ALL "
                + "SELECT 'Insumo' AS tipo, nombre, stock_actual, stock_minimo "
                + "FROM insumos WHERE activo = 1 AND stock_actual <= stock_minimo"
                + ") alertas ORDER BY (stock_actual - stock_minimo), tipo, nombre";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                ResumenDashboard.AlertaStock alerta = new ResumenDashboard.AlertaStock();
                alerta.setTipo(resultado.getString("tipo"));
                alerta.setNombre(resultado.getString("nombre"));
                alerta.setStockActual(resultado.getInt("stock_actual"));
                alerta.setStockMinimo(resultado.getInt("stock_minimo"));
                resumen.getAlertasInventario().add(alerta);
            }
            resumen.setTotalAlertasInventario(resumen.getAlertasInventario().size());
        } catch (SQLException ex) {
            throw new DAOException("No se pudieron consultar las alertas de inventario.", ex);
        }
    }

    private void cargarLeads(ResumenDashboard resumen) {
        for (String estado : new String[] {"NUEVO", "CONTACTADO", "CONVERTIDO", "DESCARTADO"}) {
            resumen.getLeadsPorEstado().put(estado, 0);
        }
        String sql = "SELECT estado, COUNT(*) AS total FROM leads GROUP BY estado";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            int total = 0;
            while (resultado.next()) {
                int cantidad = resultado.getInt("total");
                resumen.getLeadsPorEstado().put(resultado.getString("estado"), cantidad);
                total += cantidad;
            }
            resumen.setTotalLeads(total);
        } catch (SQLException ex) {
            throw new DAOException("No se pudieron calcular los indicadores de leads.", ex);
        }
    }

    private void cargarEntregas(ResumenDashboard resumen) {
        for (String estado : new String[] {
                "ASIGNADA", "EN_CAMINO", "ENTREGADO", "FALLIDO", "REPROGRAMADO"}) {
            resumen.getEntregasPorEstado().put(estado, 0);
        }
        String sql = "SELECT estado, COUNT(*) AS total FROM entregas GROUP BY estado";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                resumen.getEntregasPorEstado().put(
                        resultado.getString("estado"), resultado.getInt("total"));
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudieron calcular los indicadores de entregas.", ex);
        }
    }

    private void agregarRangoFechas(StringBuilder sql, List<Object> parametros,
            String columna, LocalDate desde, LocalDate hasta) {
        if (desde != null) {
            sql.append("AND ").append(columna).append(" >= ? ");
            parametros.add(Timestamp.valueOf(desde.atStartOfDay()));
        }
        if (hasta != null) {
            sql.append("AND ").append(columna).append(" < ? ");
            parametros.add(Timestamp.valueOf(hasta.plusDays(1).atStartOfDay()));
        }
    }

    private void asignarParametros(PreparedStatement sentencia, List<Object> parametros)
            throws SQLException {
        for (int i = 0; i < parametros.size(); i++) {
            sentencia.setObject(i + 1, parametros.get(i));
        }
    }
}
