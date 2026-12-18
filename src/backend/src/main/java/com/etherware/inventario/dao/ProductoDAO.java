package com.etherware.inventario.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.inventario.modelo.Producto;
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
 * Operaciones CRUD y consultas de productos mediante JDBC.
 */
public class ProductoDAO {

    private static final String SELECT_BASE =
            "SELECT id_producto, nombre, categoria, unidad, stock_actual, stock_minimo, "
            + "precio, imagen_url, activo, fecha_creacion, fecha_actualizacion FROM productos ";

    /**
     * Lista productos con filtros opcionales de búsqueda, categoría, alerta y estado.
     */
    public List<Producto> listar(
            String busqueda, String categoria, boolean soloAlerta, boolean soloActivos) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        agregarFiltros(sql, parametros, busqueda, categoria, soloAlerta, soloActivos);
        sql.append("ORDER BY nombre");

        List<Producto> productos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    productos.add(mapear(resultado));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de productos.", ex);
        }
        return productos;
    }

    /**
     * Lista los productos activos para el catálogo público.
     */
    public List<Producto> listarCatalogo(String busqueda, String categoria) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE activo = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (busqueda != null && !busqueda.isBlank()) {
            sql.append("AND nombre LIKE ? ");
            parametros.add("%" + busqueda.trim() + "%");
        }
        if (categoria != null && !categoria.isBlank()) {
            sql.append("AND categoria = ? ");
            parametros.add(categoria.trim());
        }
        sql.append("ORDER BY (stock_actual > 0) DESC, nombre");

        List<Producto> productos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            asignarParametros(sentencia, parametros);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    productos.add(mapear(resultado));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el catálogo de productos.", ex);
        }
        return productos;
    }

    /**
     * Obtiene las categorías distintas usadas por los productos.
     */
    public List<String> listarCategorias() {
        return listarValoresDistintos("SELECT DISTINCT categoria FROM productos ORDER BY categoria");
    }

    /**
     * Obtiene las categorías distintas usadas por los insumos en el catálogo administrativo.
     */
    public List<String> listarCategoriasInsumos() {
        return listarValoresDistintos("SELECT DISTINCT categoria FROM insumos ORDER BY categoria");
    }

    private List<String> listarValoresDistintos(String sql) {
        List<String> valores = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                valores.add(resultado.getString(1));
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudieron consultar las categorías.", ex);
        }
        return valores;
    }

    /**
     * Busca un producto por identificador.
     */
    public Producto buscarPorId(int idProducto) {
        String sql = SELECT_BASE + "WHERE id_producto = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idProducto);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el producto.", ex);
        }
    }

    /**
     * Inserta un producto nuevo con stock inicial cero.
     */
    public int insertar(Producto producto) {
        String sql = "INSERT INTO productos "
                + "(nombre, categoria, unidad, stock_actual, stock_minimo, precio, imagen_url, activo) "
                + "VALUES (?, ?, ?, 0, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getCategoria());
            sentencia.setString(3, producto.getUnidad());
            sentencia.setInt(4, producto.getStockMinimo());
            sentencia.setBigDecimal(5, producto.getPrecio());
            sentencia.setString(6, producto.getImagenUrl());
            sentencia.setBoolean(7, producto.isActivo());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    producto.setIdProducto(id);
                    return id;
                }
            }
            throw new DAOException("No se generó el identificador del producto.", null);
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException("Ya existe un producto con ese nombre.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo registrar el producto.", ex);
        }
    }

    /**
     * Actualiza los datos comerciales del producto sin tocar el stock actual.
     */
    public boolean actualizar(Producto producto) {
        String sql = "UPDATE productos SET nombre = ?, categoria = ?, unidad = ?, stock_minimo = ?, "
                + "precio = ?, imagen_url = ?, activo = ? WHERE id_producto = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, producto.getNombre());
            sentencia.setString(2, producto.getCategoria());
            sentencia.setString(3, producto.getUnidad());
            sentencia.setInt(4, producto.getStockMinimo());
            sentencia.setBigDecimal(5, producto.getPrecio());
            sentencia.setString(6, producto.getImagenUrl());
            sentencia.setBoolean(7, producto.isActivo());
            sentencia.setInt(8, producto.getIdProducto());
            return sentencia.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException("Ya existe un producto con ese nombre.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo actualizar el producto.", ex);
        }
    }

    /**
     * Elimina un producto cuando no tiene pedidos ni movimientos asociados.
     */
    public boolean eliminar(int idProducto) {
        String sql = "DELETE FROM productos WHERE id_producto = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idProducto);
            return sentencia.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException(
                    "No se puede eliminar el producto porque tiene movimientos o pedidos asociados. "
                    + "Puedes desactivarlo para retirarlo del catálogo.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo eliminar el producto.", ex);
        }
    }

    private void agregarFiltros(StringBuilder sql, List<Object> parametros, String busqueda,
            String categoria, boolean soloAlerta, boolean soloActivos) {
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
    }

    private void asignarParametros(PreparedStatement sentencia, List<Object> parametros)
            throws SQLException {
        for (int i = 0; i < parametros.size(); i++) {
            sentencia.setObject(i + 1, parametros.get(i));
        }
    }

    private Producto mapear(ResultSet resultado) throws SQLException {
        Producto producto = new Producto();
        producto.setIdProducto(resultado.getInt("id_producto"));
        producto.setNombre(resultado.getString("nombre"));
        producto.setCategoria(resultado.getString("categoria"));
        producto.setUnidad(resultado.getString("unidad"));
        producto.setStockActual(resultado.getInt("stock_actual"));
        producto.setStockMinimo(resultado.getInt("stock_minimo"));
        producto.setPrecio(resultado.getBigDecimal("precio"));
        producto.setImagenUrl(resultado.getString("imagen_url"));
        producto.setActivo(resultado.getBoolean("activo"));
        Timestamp creacion = resultado.getTimestamp("fecha_creacion");
        Timestamp actualizacion = resultado.getTimestamp("fecha_actualizacion");
        producto.setFechaCreacion(creacion == null ? null : creacion.toLocalDateTime());
        producto.setFechaActualizacion(
                actualizacion == null ? null : actualizacion.toLocalDateTime());
        return producto;
    }
}
