package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Opens a JDBC connection which the caller must close. */
public final class DatabaseConnection {
    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = requiredEnvironment("RESTAURANT_DB_URL");
        String user = requiredEnvironment("RESTAURANT_DB_USER");
        String password = requiredEnvironment("RESTAURANT_DB_PASSWORD");
        if (!url.startsWith("jdbc:mariadb://")) {
            throw new SQLException("RESTAURANT_DB_URL doit commencer par jdbc:mariadb://.");
        }

        return DriverManager.getConnection(url, user, password);
    }

    private static String requiredEnvironment(String name) throws SQLException {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            throw new SQLException("Variable d'environnement obligatoire : " + name);
        }
        return value;
    }
}
