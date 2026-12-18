package com.etherware.crm.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.crm.modelo.Lead;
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
 * Acceso JDBC a los leads del CRM, con filtros de segmentación y seguimiento.
 */
public class LeadDAO {

    private static final String SELECT_BASE =
            "SELECT l.id_lead, l.id_usuario, l.nombre, l.telefono, l.origen, l.zona, "
            + "l.temperatura, l.estado, l.ultimo_contacto, l.id_usuario_actualizacion, "
            + "l.fecha_creacion, l.fecha_actualizacion, "
            + "u.nombre AS nombre_usuario, ua.nombre AS nombre_usuario_actualizacion "
            + "FROM leads l INNER JOIN usuarios u ON u.id_usuario = l.id_usuario "
            + "LEFT JOIN usuarios ua ON ua.id_usuario = l.id_usuario_actualizacion ";

    /**
     * Lista leads aplicando filtros opcionales de texto, zona, temperatura y estado.
     */
    public List<Lead> listar(String busqueda, String zona, String temperatura, String estado) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append("WHERE 1 = 1 ");
        List<Object> parametros = new ArrayList<>();
        if (busqueda != null && !busqueda.isBlank()) {
            String patron = "%" + busqueda.trim() + "%";
            sql.append("AND (l.nombre LIKE ? OR l.telefono LIKE ? OR l.origen LIKE ?) ");
            parametros.add(patron);
            parametros.add(patron);
            parametros.add(patron);
        }
        if (zona != null && !zona.isBlank()) {
            sql.append("AND l.zona = ? ");
            parametros.add(zona.trim());
        }
        if (temperatura != null && !temperatura.isBlank()) {
            sql.append("AND l.temperatura = ? ");
            parametros.add(temperatura.trim());
        }
        if (estado != null && !estado.isBlank()) {
            sql.append("AND l.estado = ? ");
            parametros.add(estado.trim());
        }
        sql.append("ORDER BY l.fecha_actualizacion DESC, l.id_lead DESC");

        List<Lead> leads = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql.toString())) {
            for (int i = 0; i < parametros.size(); i++) {
                sentencia.setObject(i + 1, parametros.get(i));
            }
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    leads.add(mapear(resultado));
                }
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de leads.", ex);
        }
        return leads;
    }

    /**
     * Busca un lead por identificador.
     */
    public Lead buscarPorId(int idLead) {
        String sql = SELECT_BASE + "WHERE l.id_lead = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idLead);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el lead.", ex);
        }
    }

    /**
     * Registra un lead nuevo asociado al usuario creador.
     */
    public int insertar(Lead lead) {
        String sql = "INSERT INTO leads (id_usuario, nombre, telefono, origen, zona, temperatura, "
                + "estado, id_usuario_actualizacion) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia =
                        conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, lead.getIdUsuario());
            sentencia.setString(2, lead.getNombre());
            sentencia.setString(3, lead.getTelefono());
            sentencia.setString(4, lead.getOrigen());
            sentencia.setString(5, lead.getZona());
            sentencia.setString(6, lead.getTemperatura());
            sentencia.setString(7, lead.getEstado());
            if (lead.getIdUsuarioActualizacion() == null) {
                sentencia.setNull(8, java.sql.Types.INTEGER);
            } else {
                sentencia.setInt(8, lead.getIdUsuarioActualizacion());
            }
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    int id = claves.getInt(1);
                    lead.setIdLead(id);
                    return id;
                }
            }
            throw new DAOException("No se generó el identificador del lead.", null);
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException(
                    "Ya existe un lead registrado con ese número de teléfono.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo registrar el lead.", ex);
        }
    }

    /**
     * Actualiza los datos y la segmentación de un lead, registrando quién lo modificó.
     */
    public boolean actualizar(Lead lead) {
        String sql = "UPDATE leads SET nombre = ?, telefono = ?, origen = ?, zona = ?, "
                + "temperatura = ?, estado = ?, id_usuario_actualizacion = ? "
                + "WHERE id_lead = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, lead.getNombre());
            sentencia.setString(2, lead.getTelefono());
            sentencia.setString(3, lead.getOrigen());
            sentencia.setString(4, lead.getZona());
            sentencia.setString(5, lead.getTemperatura());
            sentencia.setString(6, lead.getEstado());
            if (lead.getIdUsuarioActualizacion() == null) {
                sentencia.setNull(7, java.sql.Types.INTEGER);
            } else {
                sentencia.setInt(7, lead.getIdUsuarioActualizacion());
            }
            sentencia.setInt(8, lead.getIdLead());
            return sentencia.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalArgumentException(
                    "Ya existe un lead registrado con ese número de teléfono.");
        } catch (SQLException ex) {
            throw new DAOException("No se pudo actualizar el lead.", ex);
        }
    }

    /**
     * Elimina un lead. Los pedidos asociados conservan su registro con id_lead en null.
     */
    public boolean eliminar(int idLead) {
        String sql = "DELETE FROM leads WHERE id_lead = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idLead);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("No se pudo eliminar el lead.", ex);
        }
    }

    /**
     * Actualiza la fecha del último contacto y el usuario que realizó el seguimiento.
     */
    public boolean actualizarContacto(int idLead, int idUsuario) {
        String sql = "UPDATE leads SET ultimo_contacto = NOW(), id_usuario_actualizacion = ? "
                + "WHERE id_lead = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idUsuario);
            sentencia.setInt(2, idLead);
            return sentencia.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("No se pudo registrar el contacto del lead.", ex);
        }
    }

    private Lead mapear(ResultSet resultado) throws SQLException {
        Lead lead = new Lead();
        lead.setIdLead(resultado.getInt("id_lead"));
        lead.setIdUsuario(resultado.getInt("id_usuario"));
        lead.setNombreUsuario(resultado.getString("nombre_usuario"));
        lead.setNombre(resultado.getString("nombre"));
        lead.setTelefono(resultado.getString("telefono"));
        lead.setOrigen(resultado.getString("origen"));
        lead.setZona(resultado.getString("zona"));
        lead.setTemperatura(resultado.getString("temperatura"));
        lead.setEstado(resultado.getString("estado"));
        Timestamp ultimo = resultado.getTimestamp("ultimo_contacto");
        lead.setUltimoContacto(ultimo == null ? null : ultimo.toLocalDateTime());
        int idActualizacion = resultado.getInt("id_usuario_actualizacion");
        lead.setIdUsuarioActualizacion(resultado.wasNull() ? null : idActualizacion);
        lead.setNombreUsuarioActualizacion(
                resultado.getString("nombre_usuario_actualizacion"));
        Timestamp creacion = resultado.getTimestamp("fecha_creacion");
        Timestamp actualizacion = resultado.getTimestamp("fecha_actualizacion");
        lead.setFechaCreacion(creacion == null ? null : creacion.toLocalDateTime());
        lead.setFechaActualizacion(
                actualizacion == null ? null : actualizacion.toLocalDateTime());
        return lead;
    }
}
