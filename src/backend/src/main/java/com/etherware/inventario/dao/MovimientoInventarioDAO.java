package com.etherware.inventario.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.comun.util.Validador;
import com.etherware.inventario.modelo.MovimientoInventario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Registra movimientos de inventario y actualiza el stock dentro de una misma transacción.
 */
public class MovimientoInventarioDAO {

    /**
     * Registra un movimiento y actualiza el stock del producto o insumo en una transacción.
     */
    public int registrar(MovimientoInventario movimiento) {
        validarMovimiento(movimiento);
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int id = registrarEnTransaccion(conexion, movimiento);
                conexion.commit();
                return id;
            } catch (SQLException | RuntimeException ex) {
                conexion.rollback();
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo registrar el movimiento de inventario.", ex);
        }
    }

    /**
     * Inserta el movimiento y ajusta el stock usando una conexión externa. No hace commit
     * ni rollback para que el llamador controle la transacción completa.
     */
    public int registrarEnTransaccion(Connection conexion, MovimientoInventario movimiento)
            throws SQLException {
        validarMovimiento(movimiento);
        int stockActual;
        if (movimiento.getIdProducto() != null) {
            stockActual = bloquearStockProducto(conexion, movimiento.getIdProducto());
        } else {
            stockActual = bloquearStockInsumo(conexion, movimiento.getIdInsumo());
        }

        int delta = calcularDelta(movimiento, stockActual);
        if (movimiento.getIdProducto() != null) {
            actualizarStockProducto(conexion, movimiento.getIdProducto(), delta);
        } else {
            actualizarStockInsumo(conexion, movimiento.getIdInsumo(), delta);
        }

        String sql = "INSERT INTO movimientos_inventario "
                + "(id_producto, id_insumo, id_usuario, tipo_movimiento, cantidad, nota) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement sentencia =
                conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (movimiento.getIdProducto() == null) {
                sentencia.setNull(1, java.sql.Types.INTEGER);
            } else {
                sentencia.setInt(1, movimiento.getIdProducto());
            }
            if (movimiento.getIdInsumo() == null) {
                sentencia.setNull(2, java.sql.Types.INTEGER);
            } else {
                sentencia.setInt(2, movimiento.getIdInsumo());
            }
            sentencia.setInt(3, movimiento.getIdUsuario());
            sentencia.setString(4, movimiento.getTipoMovimiento());
            sentencia.setInt(5, movimiento.getCantidad());
            sentencia.setString(6, movimiento.getNota());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    movimiento.setIdMovimiento(id);
                    return id;
                }
            }
        }
        throw new DAOException("No se generó el identificador del movimiento.", null);
    }

    /**
     * Lista los movimientos recientes con el nombre del ítem y del usuario responsable.
     */
    public List<MovimientoInventario> listar(String tipo, String textoBusqueda) {
        StringBuilder sql = new StringBuilder(
                "SELECT m.id_movimiento, m.id_producto, m.id_insumo, m.id_usuario, "
                + "m.tipo_movimiento, m.cantidad, m.nota, m.fecha, u.nombre AS nombre_usuario, "
                + "COALESCE(p.nombre, i.nombre) AS nombre_item "
                + "FROM movimientos_inventario m "
                + "INNER JOIN usuarios u ON u.id_usuario = m.id_usuario "
                + "LEFT JOIN productos p ON p.id_producto = m.id_producto "
                + "LEFT JOIN insumos i ON i.id_insumo = m.id_insumo WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (tipo != null && !tipo.isBlank()) {
            sql.append("AND m.tipo_movimiento = ? ");
            parametros.add(tipo.trim());
        }
        if (textoBusqueda != null && !textoBusqueda.isBlank()) {
            sql.append("AND COALESCE(p.nombre, i.nombre) LIKE ? ");
            parametros.add("%" + textoBusqueda.trim() + "%");
        }
        sql.append("ORDER BY m.fecha DESC, m.id_movimiento DESC LIMIT 200");

        List<MovimientoInventario> movimientos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                sentencia.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    movimientos.add(mapear(resultado));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el historial de movimientos.", ex);
        }
        return movimientos;
    }

    private void validarMovimiento(MovimientoInventario movimiento) {
        if (movimiento == null) {
            throw new IllegalArgumentException("Los datos del movimiento son obligatorios.");
        }
        if (movimiento.getIdProducto() == null && movimiento.getIdInsumo() == null) {
            throw new IllegalArgumentException("Debes seleccionar un producto o un insumo.");
        }
        if (movimiento.getIdProducto() != null && movimiento.getIdInsumo() != null) {
            throw new IllegalArgumentException("Un movimiento solo puede afectar un ítem.");
        }
        if (movimiento.getIdUsuario() <= 0) {
            throw new IllegalArgumentException("El usuario responsable es obligatorio.");
        }
        Validador.opcion(movimiento.getTipoMovimiento(), "tipo de movimiento",
                "ENTRADA", "SALIDA", "DEVOLUCION");
        if (movimiento.getCantidad() <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser un número entero mayor que cero.");
        }
        if (movimiento.getNota() != null && movimiento.getNota().length() > 255) {
            throw new IllegalArgumentException("La nota admite máximo 255 caracteres.");
        }
    }

    private int bloquearStockProducto(Connection conexion, int idProducto) throws SQLException {
        String sql = "SELECT stock_actual FROM productos WHERE id_producto = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("stock_actual");
                }
            }
        }
        throw new IllegalArgumentException("El producto seleccionado no existe.");
    }

    private int bloquearStockInsumo(Connection conexion, int idInsumo) throws SQLException {
        String sql = "SELECT stock_actual FROM insumos WHERE id_insumo = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idInsumo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("stock_actual");
                }
            }
        }
        throw new IllegalArgumentException("El insumo seleccionado no existe.");
    }

    private int calcularDelta(MovimientoInventario movimiento, int stockActual) {
        if ("SALIDA".equals(movimiento.getTipoMovimiento())) {
            if (stockActual < movimiento.getCantidad()) {
                throw new IllegalArgumentException(
                        "Stock insuficiente. Disponible: " + stockActual + " unidades.");
            }
            return -movimiento.getCantidad();
        }
        return movimiento.getCantidad();
    }

    private void actualizarStockProducto(Connection conexion, int idProducto, int delta)
            throws SQLException {
        String sql = "UPDATE productos SET stock_actual = stock_actual + ? WHERE id_producto = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, delta);
            sentencia.setInt(2, idProducto);
            sentencia.executeUpdate();
        }
    }

    private void actualizarStockInsumo(Connection conexion, int idInsumo, int delta)
            throws SQLException {
        String sql = "UPDATE insumos SET stock_actual = stock_actual + ? WHERE id_insumo = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, delta);
            sentencia.setInt(2, idInsumo);
            sentencia.executeUpdate();
        }
    }

    private MovimientoInventario mapear(ResultSet resultado) throws SQLException {
        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setIdMovimiento(resultado.getInt("id_movimiento"));
        int idProducto = resultado.getInt("id_producto");
        movimiento.setIdProducto(resultado.wasNull() ? null : idProducto);
        int idInsumo = resultado.getInt("id_insumo");
        movimiento.setIdInsumo(resultado.wasNull() ? null : idInsumo);
        movimiento.setIdUsuario(resultado.getInt("id_usuario"));
        movimiento.setNombreUsuario(resultado.getString("nombre_usuario"));
        movimiento.setNombreItem(resultado.getString("nombre_item"));
        movimiento.setTipoMovimiento(resultado.getString("tipo_movimiento"));
        movimiento.setCantidad(resultado.getInt("cantidad"));
        movimiento.setNota(resultado.getString("nota"));
        Timestamp fecha = resultado.getTimestamp("fecha");
        movimiento.setFecha(fecha == null ? null : fecha.toLocalDateTime());
        return movimiento;
    }
}
