package dao;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public final class ConnectionProvider {

    private static final String CONFIG_FILE = "config.properties";
    private static Properties fileConfig;

    private ConnectionProvider() { }

    public static Connection getCon() throws SQLException {
        String url      = setting("DB_URL", "db.url");
        String user     = setting("DB_USER", "db.user");
        String password = setting("DB_PASSWORD", "db.password");

        if (url == null || user == null || password == null) {
            throw new SQLException("Database settings are missing. Set DB_URL, DB_USER and "
                    + "DB_PASSWORD, or create " + CONFIG_FILE + " (see config.properties.example).");
        }
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String envName, String propName) {
        String fromEnv = System.getenv(envName);
        if (fromEnv != null && !fromEnv.isEmpty()) return fromEnv;
        return loadFile().getProperty(propName);
    }

    private static synchronized Properties loadFile() {
        if (fileConfig == null) {
            fileConfig = new Properties();
            try (FileInputStream in = new FileInputStream(CONFIG_FILE)) {
                fileConfig.load(in);
            } catch (IOException e) {
                // file absent or unreadable: getCon() reports the missing settings
            }
        }
        return fileConfig;
    }
}
