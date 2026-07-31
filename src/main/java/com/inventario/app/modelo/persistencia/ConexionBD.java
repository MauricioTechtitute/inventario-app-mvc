package com.inventario.app.modelo.persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Punto unico para obtener conexiones JDBC hacia MySQL (XAMPP).
 * Tema: Building Database Applications with JDBC.
 */
public class ConexionBD {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IllegalStateException("No se encontro config.properties en el classpath");
            }
            CONFIG.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer config.properties", e);
        }
    }

    private ConexionBD() {
    }

    /** Abre una nueva conexion. El llamador es responsable de cerrarla (try-with-resources). */
    public static Connection obtenerConexion() throws SQLException {
        String url = CONFIG.getProperty("db.url");
        String usuario = CONFIG.getProperty("db.usuario");
        String clave = CONFIG.getProperty("db.clave");
        return DriverManager.getConnection(url, usuario, clave);
    }
}
