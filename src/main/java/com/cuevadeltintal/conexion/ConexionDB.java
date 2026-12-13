package com.cuevadeltintal.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Administra la conexion JDBC con la base de datos MySQL "cueva_tintal".
 * Los datos de conexion se leen del archivo configuracion.properties.
 */
public final class ConexionDB {

    private static final String ARCHIVO_CONFIGURACION = "/configuracion.properties";
    private static final Properties CONFIGURACION = cargarConfiguracion();

    private ConexionDB() {
    }

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(
                CONFIGURACION.getProperty("db.url"),
                CONFIGURACION.getProperty("db.usuario"),
                CONFIGURACION.getProperty("db.contrasena"));
    }

    public static boolean probarConexion() {
        try (Connection conexion = obtenerConexion()) {
            return conexion.isValid(2);
        } catch (SQLException e) {
            System.err.println("Error de conexion: " + e.getMessage());
            return false;
        }
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionDB.class.getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada == null) {
                throw new IllegalStateException("No se encontro el archivo " + ARCHIVO_CONFIGURACION);
            }
            propiedades.load(entrada);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la configuracion de la base de datos", e);
        }
        return propiedades;
    }
}
