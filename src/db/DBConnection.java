package com.example.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Simple MySQL connection helper.
// Defaults: host=localhost, port=3306, database=eventhub.
// Credentials resolution order:
//  1. Environment variables EVENTHUB_DB_USER / EVENTHUB_DB_PASS
//  2. Fallback to root / password (as per TODO comment; change ASAP!)
public class DBConnection {
    private static final String HOST = System.getenv().getOrDefault("EVENTHUB_DB_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("EVENTHUB_DB_PORT", "3306");
    private static final String DB   = System.getenv().getOrDefault("EVENTHUB_DB_NAME", "eventhub");
    private static final String USER = System.getenv().getOrDefault("EVENTHUB_DB_USER", "root");
    private static final String PASS = System.getenv().getOrDefault("EVENTHUB_DB_PASS", "password");

    private static final String URL = String.format("jdbc:mysql://%s:%s/%s?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true", HOST, PORT, DB);

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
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
