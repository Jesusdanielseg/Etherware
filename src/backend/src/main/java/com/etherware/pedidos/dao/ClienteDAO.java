package com.etherware.pedidos.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.pedidos.modelo.Cliente;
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
 * Operaciones CRUD de clientes sobre la tabla clientes.
 */
public class ClienteDAO {

    private static final String SELECT_BASE =
            "SELECT id_cliente, nombre, telefono, direccion, email, fecha_creacion, "
            + "fecha_actualizacion FROM clientes ";

    /**
     * Lista todos los clientes ordenados por nombre.
     */
    public List<Cliente> listar() {
        List<Cliente> clientes = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY nombre";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                clientes.add(mapear(resultado));
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de clientes.", ex);
        }
        return clientes;
    }

    /**
     * Busca un cliente por identificador.
     */
    public Cliente buscarPorId(int idCliente) {
        String sql = SELECT_BASE + "WHERE id_cliente = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idCliente);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el cliente.", ex);
        }
    }

    /**
     * Busca un cliente por número de teléfono normalizado.
     */
    public Cliente buscarPorTelefono(String telefono) {
        String sql = SELECT_BASE + "WHERE telefono = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, telefono);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el cliente por teléfono.", ex);
        }
    }

    /**
     * Inserta un cliente nuevo.
     */
    public int insertar(Cliente cliente) {
        String sql = "INSERT INTO clientes (nombre, telefono, direccion, email) VALUES (?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getTelefono());
            sentencia.setString(3, cliente.getDireccion());
            sentencia.setString(4, cliente.getEmail());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    cliente.setIdCliente(id);
                    return id;
                }
            }
            throw new DAOException("No se generó el identificador del cliente.", null);
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException(
                    "Ya existe un cliente registrado con ese número de teléfono.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo registrar el cliente.", ex);
        }
    }

    /**
     * Actualiza los datos de contacto y entrega de un cliente.
     */
    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE clientes SET nombre = ?, telefono = ?, direccion = ?, email = ? "
                + "WHERE id_cliente = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, cliente.getNombre());
            sentencia.setString(2, cliente.getTelefono());
            sentencia.setString(3, cliente.getDireccion());
            sentencia.setString(4, cliente.getEmail());
            sentencia.setInt(5, cliente.getIdCliente());
            return sentencia.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException(
                    "Ya existe un cliente registrado con ese número de teléfono.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo actualizar el cliente.", ex);
        }
    }

    private Cliente mapear(ResultSet resultado) throws SQLException {
        Cliente cliente = new Cliente();
        cliente.setIdCliente(resultado.getInt("id_cliente"));
        cliente.setNombre(resultado.getString("nombre"));
        cliente.setTelefono(resultado.getString("telefono"));
        cliente.setDireccion(resultado.getString("direccion"));
        cliente.setEmail(resultado.getString("email"));
        Timestamp creacion = resultado.getTimestamp("fecha_creacion");
        Timestamp actualizacion = resultado.getTimestamp("fecha_actualizacion");
        cliente.setFechaCreacion(creacion == null ? null : creacion.toLocalDateTime());
        cliente.setFechaActualizacion(
                actualizacion == null ? null : actualizacion.toLocalDateTime());
        return cliente;
    }
}
