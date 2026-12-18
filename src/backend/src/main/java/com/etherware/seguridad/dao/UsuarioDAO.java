package com.etherware.seguridad.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.seguridad.modelo.RolSistema;
import com.etherware.seguridad.modelo.Usuario;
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
 * Acceso JDBC a la tabla usuarios, uniendo el nombre del rol para mostrarlo en el portal.
 */
public class UsuarioDAO {

    private static final String SELECT_BASE =
            "SELECT u.id_usuario, u.id_rol, r.nombre AS rol_nombre, u.nombre, u.email, "
            + "u.contrasena_hash, u.activo, u.fecha_creacion, u.fecha_actualizacion "
            + "FROM usuarios u INNER JOIN roles r ON r.id_rol = u.id_rol ";

    /**
     * Lista todos los usuarios ordenados por nombre.
     */
    public List<Usuario> listar() {
        String sql = SELECT_BASE + "ORDER BY u.nombre";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                usuarios.add(mapear(resultado));
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de usuarios.", ex);
        }
        return usuarios;
    }

    /**
     * Busca un usuario por su correo electrónico.
     */
    public Usuario buscarPorEmail(String email) {
        String sql = SELECT_BASE + "WHERE u.email = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, email);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el usuario.", ex);
        }
    }

    /**
     * Busca un usuario por su identificador.
     */
    public Usuario buscarPorId(int idUsuario) {
        String sql = SELECT_BASE + "WHERE u.id_usuario = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idUsuario);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el usuario.", ex);
        }
    }

    /**
     * Inserta un usuario con su contraseña ya cifrada.
     */
    public int insertar(Usuario usuario, String contrasenaHash) {
        String sql = "INSERT INTO usuarios (id_rol, nombre, email, contrasena_hash, activo) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, usuario.getIdRol());
            sentencia.setString(2, usuario.getNombre());
            sentencia.setString(3, usuario.getEmail());
            sentencia.setString(4, contrasenaHash);
            sentencia.setBoolean(5, usuario.isActivo());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    usuario.setIdUsuario(id);
                    return id;
                }
            }
            throw new DAOException("No se generó el identificador del usuario.", null);
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo electrónico.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo registrar el usuario.", ex);
        }
    }

    /**
     * Actualiza los datos del usuario. Si nuevoHash es null conserva la contraseña actual.
     */
    public boolean actualizar(Usuario usuario, String nuevoHash) {
        String sql = nuevoHash == null
                ? "UPDATE usuarios SET id_rol = ?, nombre = ?, email = ?, activo = ? "
                        + "WHERE id_usuario = ?"
                : "UPDATE usuarios SET id_rol = ?, nombre = ?, email = ?, activo = ?, "
                        + "contrasena_hash = ? WHERE id_usuario = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, usuario.getIdRol());
            sentencia.setString(2, usuario.getNombre());
            sentencia.setString(3, usuario.getEmail());
            sentencia.setBoolean(4, usuario.isActivo());
            if (nuevoHash == null) {
                sentencia.setInt(5, usuario.getIdUsuario());
            } else {
                sentencia.setString(5, nuevoHash);
                sentencia.setInt(6, usuario.getIdUsuario());
            }
            return sentencia.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException("Ya existe un usuario con ese correo electrónico.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo actualizar el usuario.", ex);
        }
    }

    /**
     * Activa o desactiva un usuario sin modificar sus datos personales.
     */
    public boolean cambiarActivo(int idUsuario, boolean activo) {
        String sql = "UPDATE usuarios SET activo = ? WHERE id_usuario = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setBoolean(1, activo);
            sentencia.setInt(2, idUsuario);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("No se pudo cambiar el estado del usuario.", ex);
        }
    }

    /**
     * Lista los usuarios activos que tienen el rol Repartidor.
     */
    public List<Usuario> listarRepartidoresActivos() {
        String sql = SELECT_BASE + "WHERE u.activo = 1 AND u.id_rol = ? ORDER BY u.nombre";
        List<Usuario> usuarios = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, RolSistema.REPARTIDOR.getIdRol());
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    usuarios.add(mapear(resultado));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de repartidores.", ex);
        }
        return usuarios;
    }

    /**
     * Obtiene un vendedor o administrador activo para asociarlo a una pre-orden del catálogo.
     */
    public Usuario buscarVendedorActivo() {
        String sql = SELECT_BASE
                + "WHERE u.activo = 1 AND u.id_rol IN (?, ?) "
                + "ORDER BY CASE WHEN u.id_rol = ? THEN 0 ELSE 1 END, u.id_usuario LIMIT 1";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, RolSistema.VENDEDOR.getIdRol());
            sentencia.setInt(2, RolSistema.ADMINISTRADOR.getIdRol());
            sentencia.setInt(3, RolSistema.VENDEDOR.getIdRol());
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar un vendedor activo.", ex);
        }
    }

    private Usuario mapear(ResultSet resultado) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setIdUsuario(resultado.getInt("id_usuario"));
        usuario.setIdRol(resultado.getInt("id_rol"));
        usuario.setNombreRol(resultado.getString("rol_nombre"));
        usuario.setNombre(resultado.getString("nombre"));
        usuario.setEmail(resultado.getString("email"));
        usuario.setContrasenaHash(resultado.getString("contrasena_hash"));
        usuario.setActivo(resultado.getBoolean("activo"));
        Timestamp creacion = resultado.getTimestamp("fecha_creacion");
        Timestamp actualizacion = resultado.getTimestamp("fecha_actualizacion");
        usuario.setFechaCreacion(creacion == null ? null : creacion.toLocalDateTime());
        usuario.setFechaActualizacion(actualizacion == null ? null : actualizacion.toLocalDateTime());
        return usuario;
    }
}
