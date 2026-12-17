package library.db;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Opens JDBC connections from config/db.properties.
 * The working directory must be the project folder (compile.bat and run.bat do this).
 */
public final class DatabaseConnection {
    private static final String DEFAULT_URL =
            "jdbc:mysql://localhost:3306/library_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata";
    private static final String DEFAULT_USER = "root";
    private static final String DEFAULT_PASSWORD = "";

    private static String url = DEFAULT_URL;
    private static String user = DEFAULT_USER;
    private static String password = DEFAULT_PASSWORD;
    private static boolean loaded;

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        loadProperties();
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException(
                    "MySQL JDBC driver not found. Place mysql-connector-j-8.0.33.jar in the lib folder and run compile.bat again.",
                    ex);
        }
        return DriverManager.getConnection(url, user, password);
    }

    public static boolean testConnection() throws SQLException {
        try (Connection connection = getConnection()) {
            return connection.isValid(3);
        }
    }

    private static void loadProperties() {
        if (loaded) {
            return;
        }
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream("config/db.properties")) {
            properties.load(input);
            url = properties.getProperty("db.url", DEFAULT_URL).trim();
            user = properties.getProperty("db.user", DEFAULT_USER).trim();
            password = properties.getProperty("db.password", DEFAULT_PASSWORD);
        } catch (IOException ex) {
            url = DEFAULT_URL;
            user = DEFAULT_USER;
            password = DEFAULT_PASSWORD;
        }
        loaded = true;
    }
}
