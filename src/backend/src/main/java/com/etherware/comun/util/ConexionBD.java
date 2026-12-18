package com.etherware.comun.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centraliza la creación de conexiones JDBC hacia la base de datos de Etherware.
 * Las credenciales se leen de variables de entorno o propiedades del sistema para
 * evitar almacenarlas en el código fuente.
 */
public final class ConexionBD {

    private static final String URL_POR_DEFECTO =
            "jdbc:mariadb://127.0.0.1:3306/etherware?useUnicode=true&characterEncoding=utf8";
    private static final String USUARIO_POR_DEFECTO = "";
    private static final String CLAVE_POR_DEFECTO = "";

    static {
        try {
            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new ExceptionInInitializerError(
                    "No se encontró el controlador JDBC de MariaDB: " + ex.getMessage());
        }
    }

    private ConexionBD() {
        // Clase utilitaria.
    }

    /**
     * Abre una conexión JDBC configurada por variables de entorno.
     *
     * @return conexión lista para usar
     * @throws SQLException si no se puede conectar o faltan credenciales
     */
    public static Connection obtenerConexion() throws SQLException {
        String url = valorConfiguracion("etherware.db.url", "ETHERWARE_DB_URL", URL_POR_DEFECTO);
        String usuario = valorConfiguracion(
                "etherware.db.user", "ETHERWARE_DB_USER", USUARIO_POR_DEFECTO);
        String clave = valorConfiguracion(
                "etherware.db.password", "ETHERWARE_DB_PASSWORD", CLAVE_POR_DEFECTO);

        if (usuario.isBlank()) {
            throw new SQLException(
                    "Configure la variable ETHERWARE_DB_USER para acceder a la base de datos.");
        }

        Properties propiedades = new Properties();
        propiedades.setProperty("user", usuario);
        propiedades.setProperty("password", clave);
        return DriverManager.getConnection(url, propiedades);
    }

    private static String valorConfiguracion(String propiedad, String variable, String defecto) {
        String valor = System.getProperty(propiedad);
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variable);
        }
        return valor == null || valor.isBlank() ? defecto : valor.trim();
    }
}
