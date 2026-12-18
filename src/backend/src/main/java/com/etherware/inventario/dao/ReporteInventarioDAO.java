package com.etherware.inventario.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.comun.util.Formato;
import com.etherware.inventario.modelo.FilaReporteInventario;
import com.etherware.inventario.modelo.ReporteInventario;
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
import java.util.TreeSet;

/**
 * Construye el reporte de existencias y costos consultando productos e insumos activos.
 */
public class ReporteInventarioDAO {

    /**
     * Genera el reporte para los filtros indicados. Si no se envían fechas se incluyen todos
     * los ítems; cuando se envían, se conservan los ítems creados, actualizados o con
     * movimientos dentro del rango.
     */
    public ReporteInventario generar(String categoria, LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) {
            throw new IllegalArgumentException(
                    "La fecha inicial no puede ser posterior a la fecha final.");
        }
        ReporteInventario reporte = new ReporteInventario();
        reporte.setCategoria(categoria == null || categoria.isBlank() ? null : categoria.trim());
        reporte.setDesdeTexto(desde == null ? null : Formato.fecha(desde));
        reporte.setHastaTexto(hasta == null ? null : Formato.fecha(hasta));
        reporte.setFechaGeneracion(LocalDateTime.now());
        reporte.getFilas().addAll(consultarProductos(reporte.getCategoria(), desde, hasta));
        reporte.getFilas().addAll(consultarInsumos(reporte.getCategoria(), desde, hasta));
        reporte.getFilas().sort((a, b) -> {
            int porTipo = a.getTipo().compareTo(b.getTipo());
            return porTipo != 0 ? porTipo : a.getNombre().compareToIgnoreCase(b.getNombre());
        });
        return reporte;
    }

    /**
     * Lista todas las categorías presentes en productos e insumos para el filtro del reporte.
     */
    public List<String> listarCategorias() {
        TreeSet<String> categorias = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        String sql = "SELECT categoria FROM productos UNION SELECT categoria FROM insumos "
                + "ORDER BY categoria";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                categorias.add(resultado.getString(1));
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudieron consultar las categorías del inventario.", ex);
        }
        return new ArrayList<>(categorias);
    }

    private List<FilaReporteInventario> consultarProductos(
            String categoria, LocalDate desde, LocalDate hasta) {
        StringBuilder sql = new StringBuilder(
                "SELECT nombre, categoria, unidad, stock_actual, stock_minimo, precio "
                + "FROM productos p WHERE activo = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (categoria != null) {
            sql.append("AND categoria = ? ");
            parametros.add(categoria);
        }
        agregarFiltroFechas(sql, parametros, "p.fecha_creacion", "p.fecha_actualizacion",
                "id_producto", desde, hasta);
        sql.append("ORDER BY nombre");

        List<FilaReporteInventario> filas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    filas.add(mapearFila(resultado, "Producto"));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo generar el reporte de productos.", ex);
        }
        return filas;
    }

    private List<FilaReporteInventario> consultarInsumos(
            String categoria, LocalDate desde, LocalDate hasta) {
        StringBuilder sql = new StringBuilder(
                "SELECT nombre, categoria, unidad, stock_actual, stock_minimo, costo_unitario "
                + "FROM insumos i WHERE activo = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (categoria != null) {
            sql.append("AND categoria = ? ");
            parametros.add(categoria);
        }
        agregarFiltroFechas(sql, parametros, "i.fecha_creacion", "i.fecha_actualizacion",
                "id_insumo", desde, hasta);
        sql.append("ORDER BY nombre");

        List<FilaReporteInventario> filas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    filas.add(mapearFila(resultado, "Insumo"));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo generar el reporte de insumos.", ex);
        }
        return filas;
    }

    private void agregarFiltroFechas(StringBuilder sql, List<Object> parametros,
            String columnaCreacion, String columnaActualizacion, String columnaId,
            LocalDate desde, LocalDate hasta) {
        if (desde == null && hasta == null) {
            return;
        }
        Timestamp inicio = desde == null ? null : Timestamp.valueOf(desde.atStartOfDay());
        Timestamp fin = hasta == null ? null
                : Timestamp.valueOf(hasta.plusDays(1).atStartOfDay());
        String tabla = columnaId.equals("id_producto") ? "productos" : "insumos";
        sql.append("AND (");
        boolean agregado = false;
        if (inicio != null) {
            sql.append("(").append(columnaCreacion).append(" >= ? OR ")
                    .append(columnaActualizacion).append(" >= ? OR EXISTS (SELECT 1 FROM ")
                    .append("movimientos_inventario m WHERE m.").append(columnaId)
                    .append(" = ").append(tabla).append(".").append(columnaId)
                    .append(" AND m.fecha >= ?))");
            parametros.add(inicio);
            parametros.add(inicio);
            parametros.add(inicio);
            agregado = true;
        }
        if (fin != null) {
            if (agregado) {
                sql.append(" AND ");
            }
            sql.append("(").append(columnaCreacion).append(" < ? OR ")
                    .append(columnaActualizacion).append(" < ? OR EXISTS (SELECT 1 FROM ")
                    .append("movimientos_inventario m WHERE m.").append(columnaId)
                    .append(" = ").append(tabla).append(".").append(columnaId)
                    .append(" AND m.fecha < ?))");
            parametros.add(fin);
            parametros.add(fin);
            parametros.add(fin);
        }
        sql.append(") ");
    }

    private void asignarParametros(PreparedStatement sentencia, List<Object> parametros)
            throws SQLException {
        for (int i = 0; i < parametros.size(); i++) {
            sentencia.setObject(i + 1, parametros.get(i));
        }
    }

    private FilaReporteInventario mapearFila(ResultSet resultado, String tipo)
            throws SQLException {
        FilaReporteInventario fila = new FilaReporteInventario();
        fila.setTipo(tipo);
        fila.setNombre(resultado.getString("nombre"));
        fila.setCategoria(resultado.getString("categoria"));
        fila.setUnidad(resultado.getString("unidad"));
        int stockActual = resultado.getInt("stock_actual");
        int stockMinimo = resultado.getInt("stock_minimo");
        fila.setStockActual(stockActual);
        fila.setStockMinimo(stockMinimo);
        BigDecimal valorUnitario = resultado.getBigDecimal(6);
        fila.setValorUnitario(valorUnitario);
        fila.setValorTotal(valorUnitario.multiply(BigDecimal.valueOf(stockActual)));
        fila.setAlerta(stockActual <= stockMinimo);
        return fila;
    }
}
