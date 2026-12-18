package com.etherware.pedidos.dao;

import com.etherware.comun.util.ConexionBD;
import com.etherware.comun.util.DAOException;
import com.etherware.comun.util.Validador;
import com.etherware.pedidos.modelo.Ruta;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Administra rutas de reparto y el orden de visitas de las entregas que las componen.
 */
public class RutaDAO {

    /**
     * Lista todas las rutas con su repartidor y número de entregas.
     */
    public List<Ruta> listar() {
        String sql = "SELECT r.id_ruta, r.id_usuario, r.nombre, r.fecha, r.fecha_creacion, "
                + "u.nombre AS nombre_repartidor, "
                + "(SELECT COUNT(*) FROM entregas e WHERE e.id_ruta = r.id_ruta) AS total_entregas "
                + "FROM rutas r INNER JOIN usuarios u ON u.id_usuario = r.id_usuario "
                + "ORDER BY r.fecha DESC, r.id_ruta DESC";
        List<Ruta> rutas = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql);
                ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                rutas.add(mapear(resultado));
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar el listado de rutas.", ex);
        }
        return rutas;
    }

    /**
     * Busca una ruta por identificador.
     */
    public Ruta buscarPorId(int idRuta) {
        String sql = "SELECT r.id_ruta, r.id_usuario, r.nombre, r.fecha, r.fecha_creacion, "
                + "u.nombre AS nombre_repartidor, "
                + "(SELECT COUNT(*) FROM entregas e WHERE e.id_entrega > 0 "
                + "AND e.id_ruta = r.id_ruta) AS total_entregas "
                + "FROM rutas r INNER JOIN usuarios u ON u.id_usuario = r.id_usuario "
                + "WHERE r.id_ruta = ?";
        try (Connection conexion = ConexionBD.obtenerConexion();
                PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idRuta);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next() ? mapear(resultado) : null;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo consultar la ruta.", ex);
        }
    }

    /**
     * Crea una ruta verificando que el usuario sea un repartidor activo.
     */
    public int crearRuta(int idRepartidor, String nombre, LocalDate fecha) {
        String nombreValido = Validador.requerido(nombre, "nombre de la ruta", 100);
        if (fecha == null) {
            throw new IllegalArgumentException("La fecha de la ruta es obligatoria.");
        }
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            validarRepartidorActivo(conexion, idRepartidor);
            String sql = "INSERT INTO rutas (id_usuario, nombre, fecha) VALUES (?, ?, ?)";
            try (PreparedStatement sentencia =
                    conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                sentencia.setInt(1, idRepartidor);
                sentencia.setString(2, nombreValido);
                sentencia.setDate(3, Date.valueOf(fecha));
                sentencia.executeUpdate();
                try (ResultSet claves = sentencia.getGeneratedKeys()) {
                    if (claves.next()) {
                        return claves.getInt(1);
                    }
                }
            }
            throw new DAOException("No se generó el identificador de la ruta.", null);
        } catch (SQLException ex) {
            throw new DAOException("No se pudo crear la ruta.", ex);
        }
    }

    /**
     * Agrega entregas ASIGNADA del mismo repartidor a la ruta, numerándolas al final.
     */
    public void agregarEntregas(int idRuta, List<Integer> idsEntregas) {
        if (idsEntregas == null || idsEntregas.isEmpty()) {
            throw new IllegalArgumentException("Selecciona al menos una entrega para agregar.");
        }
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                int idRepartidor = bloquearRuta(conexion, idRuta);
                int siguiente = siguienteOrden(conexion, idRuta);
                Set<Integer> vistos = new HashSet<>();
                for (Integer idEntrega : idsEntregas) {
                    if (idEntrega == null || idEntrega <= 0 || !vistos.add(idEntrega)) {
                        throw new IllegalArgumentException("La selección de entregas no es válida.");
                    }
                    bloquearEntregaParaRuta(conexion, idEntrega, idRepartidor);
                    siguiente++;
                    actualizarEntregaEnRuta(conexion, idEntrega, idRuta, siguiente);
                }
                conexion.commit();
            } catch (SQLException ex) {
                revertir(conexion);
                throw new DAOException("No se pudieron agregar las entregas a la ruta.", ex);
            } catch (RuntimeException ex) {
                revertir(conexion);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo conectar para agregar entregas a la ruta.", ex);
        }
    }

    /**
     * Reordena las paradas de una ruta. Las entregas deben pertenecer todas a la ruta y
     * los órdenes deben ser enteros positivos únicos.
     */
    public void reordenarEntregas(int idRuta, Map<Integer, Integer> ordenes) {
        if (ordenes == null || ordenes.isEmpty()) {
            throw new IllegalArgumentException("No hay entregas para ordenar en la ruta.");
        }
        Set<Integer> ordenesVistos = new HashSet<>();
        for (Map.Entry<Integer, Integer> entrada : ordenes.entrySet()) {
            if (entrada.getKey() == null || entrada.getValue() == null
                    || entrada.getValue() <= 0 || !ordenesVistos.add(entrada.getValue())) {
                throw new IllegalArgumentException(
                        "Cada entrega debe tener un número de orden entero, positivo y distinto.");
            }
        }
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            conexion.setAutoCommit(false);
            try {
                bloquearRuta(conexion, idRuta);
                Set<Integer> actuales = obtenerIdsEntregasDeRuta(conexion, idRuta);
                if (!actuales.equals(ordenes.keySet())) {
                    throw new IllegalArgumentException(
                            "Debes asignar un orden a todas las entregas de la ruta.");
                }
                String sqlLimpiar = "UPDATE entregas SET orden_visita = NULL WHERE id_ruta = ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlLimpiar)) {
                    sentencia.setInt(1, idRuta);
                    sentencia.executeUpdate();
                }
                String sqlOrden = "UPDATE entregas SET orden_visita = ? "
                        + "WHERE id_ruta = ? AND id_entrega = ?";
                try (PreparedStatement sentencia = conexion.prepareStatement(sqlOrden)) {
                    for (Map.Entry<Integer, Integer> entrada : ordenes.entrySet()) {
                        sentencia.setInt(1, entrada.getValue());
                        sentencia.setInt(2, idRuta);
                        sentencia.setInt(3, entrada.getKey());
                        sentencia.addBatch();
                    }
                    sentencia.executeBatch();
                }
                conexion.commit();
            } catch (SQLException ex) {
                revertir(conexion);
                throw new DAOException("No se pudo reordenar la ruta.", ex);
            } catch (RuntimeException ex) {
                revertir(conexion);
                throw ex;
            }
        } catch (SQLException ex) {
            throw new DAOException("No se pudo conectar para reordenar la ruta.", ex);
        }
    }

    private int bloquearRuta(Connection conexion, int idRuta) throws SQLException {
        String sql = "SELECT id_usuario FROM rutas WHERE id_ruta = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idRuta);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return resultado.getInt("id_usuario");
                }
            }
        }
        throw new IllegalArgumentException("La ruta no existe.");
    }

    private int siguienteOrden(Connection conexion, int idRuta) throws SQLException {
        String sql = "SELECT COALESCE(MAX(orden_visita), 0) AS maximo FROM entregas "
                + "WHERE id_ruta = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idRuta);
            try (ResultSet resultado = sentencia.executeQuery()) {
                resultado.next();
                return resultado.getInt("maximo");
            }
        }
    }

    private void bloquearEntregaParaRuta(Connection conexion, int idEntrega, int idRepartidor)
            throws SQLException {
        String sql = "SELECT id_repartidor, id_ruta, estado FROM entregas "
                + "WHERE id_entrega = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idEntrega);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException("Una de las entregas no existe.");
                }
                if (!"ASIGNADA".equals(resultado.getString("estado"))) {
                    throw new IllegalArgumentException(
                            "Solo se pueden agregar a una ruta entregas en estado ASIGNADA.");
                }
                if (resultado.getInt("id_repartidor") != idRepartidor) {
                    throw new IllegalArgumentException(
                            "Todas las entregas deben pertenecer al repartidor de la ruta.");
                }
                if (resultado.getObject("id_ruta") != null) {
                    throw new IllegalArgumentException(
                            "Una de las entregas ya pertenece a otra ruta.");
                }
            }
        }
    }

    private void actualizarEntregaEnRuta(Connection conexion, int idEntrega, int idRuta,
            int orden) throws SQLException {
        String sql = "UPDATE entregas SET id_ruta = ?, orden_visita = ? WHERE id_entrega = ?";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idRuta);
            sentencia.setInt(2, orden);
            sentencia.setInt(3, idEntrega);
            sentencia.executeUpdate();
        }
    }

    private Set<Integer> obtenerIdsEntregasDeRuta(Connection conexion, int idRuta)
            throws SQLException {
        Set<Integer> ids = new HashSet<>();
        String sql = "SELECT id_entrega FROM entregas WHERE id_ruta = ? FOR UPDATE";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idRuta);
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    ids.add(resultado.getInt("id_entrega"));
                }
            }
        }
        return ids;
    }

    private void validarRepartidorActivo(Connection conexion, int idRepartidor)
            throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios WHERE id_usuario = ? AND activo = 1 "
                + "AND id_rol = 5";
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idRepartidor);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    throw new IllegalArgumentException(
                            "El repartidor seleccionado no está activo o no tiene el rol Repartidor.");
                }
            }
        }
    }

    private void revertir(Connection conexion) {
        try {
            conexion.rollback();
        } catch (SQLException ex) {
            // Se conserva la excepción original.
        }
    }

    private Ruta mapear(ResultSet resultado) throws SQLException {
        Ruta ruta = new Ruta();
        ruta.setIdRuta(resultado.getInt("id_ruta"));
        ruta.setIdUsuario(resultado.getInt("id_usuario"));
        ruta.setNombre(resultado.getString("nombre"));
        Date fecha = resultado.getDate("fecha");
        ruta.setFecha(fecha == null ? null : fecha.toLocalDate());
        Timestamp creacion = resultado.getTimestamp("fecha_creacion");
        ruta.setFechaCreacion(creacion == null ? null : creacion.toLocalDateTime());
        ruta.setNombreRepartidor(resultado.getString("nombre_repartidor"));
        ruta.setTotalEntregas(resultado.getInt("total_entregas"));
        return ruta;
    }
}
