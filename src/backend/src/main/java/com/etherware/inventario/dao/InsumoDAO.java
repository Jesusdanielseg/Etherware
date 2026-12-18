package com.etherware.inventario.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.inventario.modelo.Insumo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Operaciones CRUD y consultas de insumos mediante JDBC.
 */
public class InsumoDAO {

    private static final String SELECT_BASE =
            "SELECT id_insumo, nombre, categoria, unidad, stock_actual, stock_minimo, "
            + "costo_unitario, activo, fecha_creacion, fecha_actualizacion FROM insumos ";

    /**
     * Lista insumos con filtros opcionales.
     */
    public List<Insumo> listar(
            String busqueda, String categoria, boolean soloAlerta, boolean soloActivos) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (busqueda != null && !busqueda.isBlank()) {
            sql.append("AND nombre LIKE ? ");
            parametros.add("%" + busqueda.trim() + "%");
        }
        if (categoria != null && !categoria.isBlank()) {
            sql.append("AND categoria = ? ");
            parametros.add(categoria.trim());
        }
        if (soloAlerta) {
            sql.append("AND stock_actual <= stock_minimo ");
        }
        if (soloActivos) {
            sql.append("AND activo = 1 ");
        }
        sql.append("ORDER BY nombre");

        List<Insumo> insumos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                sentencia.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    insumos.add(mapear(resultado));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de insumos.", ex);
        }
        return insumos;
    }

    /**
     * Obtiene las categorías distintas de insumos.
     */
    public List<String> listarCategorias() {
        List<String> categorias = new ArrayList<>();
        String sql = "SELECT DISTINCT categoria FROM insumos ORDER BY categoria";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                categorias.add(resultado.getString(1));
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudieron consultar las categorías de insumos.", ex);
        }
        return categorias;
    }

    /**
     * Busca un insumo por identificador.
     */
    public Insumo buscarPorId(int idInsumo) {
        String sql = SELECT_BASE + "WHERE id_insumo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idInsumo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el insumo.", ex);
        }
    }

    /**
     * Inserta un insumo nuevo con stock inicial cero.
     */
    public int insertar(Insumo insumo) {
        String sql = "INSERT INTO insumos "
                + "(nombre, categoria, unidad, stock_actual, stock_minimo, costo_unitario, activo) "
                + "VALUES (?, ?, ?, 0, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, insumo.getNombre());
            sentencia.setString(2, insumo.getCategoria());
            sentencia.setString(3, insumo.getUnidad());
            sentencia.setInt(4, insumo.getStockMinimo());
            sentencia.setBigDecimal(5, insumo.getCostoUnitario());
            sentencia.setBoolean(6, insumo.isActivo());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    insumo.setIdInsumo(id);
                    return id;
                }
            }
            throw new DAOException("No se generó el identificador del insumo.", null);
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException("Ya existe un insumo con ese nombre.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo registrar el insumo.", ex);
        }
    }

    /**
     * Actualiza los datos del insumo sin modificar su stock actual.
     */
    public boolean actualizar(Insumo insumo) {
        String sql = "UPDATE insumos SET nombre = ?, categoria = ?, unidad = ?, stock_minimo = ?, "
                + "costo_unitario = ?, activo = ? WHERE id_insumo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, insumo.getNombre());
            sentencia.setString(2, insumo.getCategoria());
            sentencia.setString(3, insumo.getUnidad());
            sentencia.setInt(4, insumo.getStockMinimo());
            sentencia.setBigDecimal(5, insumo.getCostoUnitario());
            sentencia.setBoolean(6, insumo.isActivo());
            sentencia.setInt(7, insumo.getIdInsumo());
            return sentencia.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException("Ya existe un insumo con ese nombre.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo actualizar el insumo.", ex);
        }
    }

    /**
     * Elimina un insumo cuando no tiene movimientos asociados.
     */
    public boolean eliminar(int idInsumo) {
        String sql = "DELETE FROM insumos WHERE id_insumo = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idInsumo);
            return sentencia.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException(
                    "No se puede eliminar el insumo porque tiene movimientos asociados. "
                    + "Puedes desactivarlo cuando ya no se utilice.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo eliminar el insumo.", ex);
        }
    }

    private Insumo mapear(ResultSet resultado) throws SQLException {
        Insumo insumo = new Insumo();
        insumo.setIdInsumo(resultado.getInt("id_insumo"));
        insumo.setNombre(resultado.getString("nombre"));
        insumo.setCategoria(resultado.getString("categoria"));
        insumo.setUnidad(resultado.getString("unidad"));
        insumo.setStockActual(resultado.getInt("stock_actual"));
        insumo.setStockMinimo(resultado.getInt("stock_minimo"));
        insumo.setCostoUnitario(resultado.getBigDecimal("costo_unitario"));
        insumo.setActivo(resultado.getBoolean("activo"));
        Timestamp creacion = resultado.getTimestamp("fecha_creacion");
        Timestamp actualizacion = resultado.getTimestamp("fecha_actualizacion");
        insumo.setFechaCreacion(creacion == null ? null : creacion.toLocalDateTime());
        insumo.setFechaActualizacion(
                actualizacion == null ? null : actualizacion.toLocalDateTime());
        return insumo;
    }
}
