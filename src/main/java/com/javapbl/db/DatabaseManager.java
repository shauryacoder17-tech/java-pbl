package com.javapbl.db;

import java.sql.*;

/**
 * DB: Manages the SQLite connection and schema initialization.
 *
 * Uses a single persistent connection for the app's lifetime.
 * The database file `finrisk.db` is created in the working directory.
 */
public class DatabaseManager {

    private static final String DB_URL = "jdbc:sqlite:finrisk.db";
    private static Connection connection;

    // ── DDL: Table definitions ────────────────────────────────────────────────

    private static final String CREATE_USERS = """
        CREATE TABLE IF NOT EXISTS users (
            id           INTEGER PRIMARY KEY AUTOINCREMENT,
            name         TEXT    NOT NULL,
            income       REAL    NOT NULL,
            credit_score INTEGER NOT NULL,
            loan_amount  REAL    NOT NULL
        )
        """;

    private static final String CREATE_INVESTMENTS = """
        CREATE TABLE IF NOT EXISTS investments (
            id             INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id        INTEGER NOT NULL,
            name           TEXT    NOT NULL,
            type           TEXT    NOT NULL,
            symbol         TEXT,
            api_type       TEXT    NOT NULL DEFAULT 'none',
            amount         REAL    NOT NULL,
            purchase_price REAL    NOT NULL DEFAULT 0,
            quantity       REAL    NOT NULL DEFAULT 0,
            risk_level     TEXT    NOT NULL,
            FOREIGN KEY (user_id) REFERENCES users(id)
        )
        """;

    /**
     * Returns the shared SQLite connection, creating it if necessary.
     */
    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            // Explicitly register the SQLite driver (required when not using ServiceLoader)
            try { Class.forName("org.sqlite.JDBC"); }
            catch (ClassNotFoundException e) { throw new SQLException("SQLite driver not found", e); }
            connection = DriverManager.getConnection(DB_URL);
            // Enable WAL mode for better concurrent read performance
            try (Statement s = connection.createStatement()) {
                s.execute("PRAGMA journal_mode=WAL;");
                s.execute("PRAGMA foreign_keys=ON;");
            }
        }
        return connection;
    }

    /**
     * Creates schema tables if they do not already exist.
     * Safe to call on every startup.
     */
    public static void initialize() throws SQLException {
        try (Statement stmt = getConnection().createStatement()) {
            stmt.executeUpdate(CREATE_USERS);
            stmt.executeUpdate(CREATE_INVESTMENTS);
        }
        System.out.println("[DB] Schema initialized → finrisk.db");
    }

    /** Closes the connection gracefully on app shutdown. */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Close error: " + e.getMessage());
        }
    }
}
