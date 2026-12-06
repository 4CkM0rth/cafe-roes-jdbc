package com.caferoes.jdbc.config;

import com.caferoes.jdbc.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Se encarga de abrir conexiones JDBC con la base de datos MySQL de Café Roes.
 *
 * <p>Los datos de conexión se leen primero de las variables de entorno
 * (DB_URL, DB_USER, DB_PASSWORD) y, si no existen, del archivo db.properties.
 * Así la contraseña no queda escrita dentro del código.</p>
 */
public final class DatabaseConnection {

    private static final String PROPERTIES_FILE = "db.properties";

    private final String url;
    private final String user;
    private final String password;

    /**
     * Crea la configuración leyendo variables de entorno y db.properties.
     */
    public DatabaseConnection() {
        Properties properties = loadProperties();
        this.url = readValue("DB_URL", properties.getProperty("db.url"));
        this.user = readValue("DB_USER", properties.getProperty("db.user"));
        this.password = readValue("DB_PASSWORD", properties.getProperty("db.password", ""));
    }

    /**
     * Crea la configuración con valores explícitos (útil para pruebas).
     *
     * @param url      URL JDBC de la base de datos
     * @param user     usuario de la base de datos
     * @param password contraseña del usuario
     */
    public DatabaseConnection(String url, String user, String password) {
        this.url = url;
        this.user = user;
        this.password = password;
    }

    /**
     * Abre una nueva conexión. Quien la pide debe cerrarla (try-with-resources).
     *
     * @return conexión abierta con la base de datos
     * @throws DataAccessException si no es posible conectarse
     */
    public Connection getConnection() {
        try {
            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            throw new DataAccessException("No fue posible conectarse a la base de datos: " + e.getMessage(), e);
        }
    }

    public String getUrl() {
        return url;
    }

    private Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConnection.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input != null) {
                properties.load(input);
            }
        } catch (IOException e) {
            throw new DataAccessException("No se pudo leer el archivo " + PROPERTIES_FILE, e);
        }
        return properties;
    }

    private String readValue(String environmentKey, String defaultValue) {
        String environmentValue = System.getenv(environmentKey);
        return (environmentValue != null && !environmentValue.isBlank()) ? environmentValue : defaultValue;
    }
}
