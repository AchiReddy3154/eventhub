package com.example.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.InputStream;
import java.util.Properties;

// MySQL connection helper with layered configuration.
// Resolution order for each field (first non-blank wins):
//  1. Environment variable EVENTHUB_DB_* (HOST, PORT, NAME, USER, PASS)
//  2. Properties file eventhub-db.properties on classpath (db.host, db.port, db.name, db.user, db.pass)
//  3. Hardcoded safe-ish defaults (NOT root).
public class DBConnection {
    private static final Properties PROPS = new Properties();
    private static final String PROP_FILE = "eventhub-db.properties";

    static {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(PROP_FILE)) {
            if (in != null) {
                PROPS.load(in);
            }
        } catch (Exception ignore) {
        }
    }

    private static String cfg(String envKey, String propKey, String defVal) {
        String env = System.getenv(envKey);
        if (env != null && !env.isBlank()) return env.trim();
        String prop = PROPS.getProperty(propKey);
        if (prop != null && !prop.isBlank()) return prop.trim();
        return defVal;
    }

    private static final String HOST = cfg("EVENTHUB_DB_HOST", "db.host", "localhost");
    private static final String PORT = cfg("EVENTHUB_DB_PORT", "db.port", "3306");
    private static final String DB   = cfg("EVENTHUB_DB_NAME", "db.name", "eventhub");
    private static final String USER = cfg("EVENTHUB_DB_USER", "db.user", "eventhub_user");
    private static final String PASS = cfg("EVENTHUB_DB_PASS", "db.pass", "CHANGE_ME");

    private static final String URL = String.format(
            "jdbc:mysql://%s:%s/%s?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true",
            HOST, PORT, DB);

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        if ("CHANGE_ME".equals(PASS)) {
            throw new SQLException("Database password not configured. Set EVENTHUB_DB_PASS env var or db.pass in " + PROP_FILE);
        }
    // Lightweight debug logging (no password) to help diagnose access issues.
    // Remove or guard with a system property in production.
    System.out.println("[DB] Attempting connect user=" + USER + " url=" + URL);
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // Lightweight manual test: run `java db.DBConnection` after compiling.
    public static void main(String[] args) {
        try (Connection c = getConnection()) {
            System.out.println("[DB] Connected OK to " + URL + " as " + USER);
        } catch (Exception e) {
            System.err.println("[DB] Connection FAILED: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
}
