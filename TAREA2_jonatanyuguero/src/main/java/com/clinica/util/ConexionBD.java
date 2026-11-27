package com.clinica.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexionBD {

    private static Connection conexion = null;
    private static Properties propiedades = new Properties();

    static {
        try (InputStream input = ConexionBD.class.getClassLoader().getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("No se encontró el fichero application.properties");
            }
            propiedades.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Error al cargar application.properties: " + e.getMessage(), e);
        }
    }

    private ConexionBD() {
    }

    public static Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            String url = propiedades.getProperty("db.url");
            String user = propiedades.getProperty("db.user");
            String password = propiedades.getProperty("db.password");
            conexion = DriverManager.getConnection(url, user, password);
        }
        return conexion;
    }

    public static void cerrarConexion() {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) {
                    conexion.close();
                }
            } catch (SQLException e) {
                System.err.println("Error al cerrar la conexión con la BD: " + e.getMessage());
            }
        }
    }

    public static String getPropiedad(String clave) {
        return propiedades.getProperty(clave);
    }
}
