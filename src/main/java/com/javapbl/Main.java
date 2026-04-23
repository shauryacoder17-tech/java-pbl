package com.javapbl;

import com.javapbl.db.DatabaseManager;
import com.javapbl.db.DatabaseSeeder;
import com.javapbl.ui.MainApp;
import javafx.application.Application;

/**
 * Application Entry Point.
 *
 * Initializes the SQLite database and seeds initial data before launching
 * the JavaFX UI. The DB is kept open for the application lifetime and
 * closed gracefully on exit via a shutdown hook.
 */
public class Main {

    public static void main(String[] args) {
        // ── DB setup ───────────────────────────────────────────────────────────
        try {
            DatabaseManager.initialize();         // Create tables (if not exist)
            new DatabaseSeeder().seedIfEmpty();   // Populate with sample data
        } catch (Exception e) {
            System.err.println("[Startup] DB init failed: " + e.getMessage());
            // App continues — UI will show empty state gracefully
        }

        // ── Graceful shutdown hook ─────────────────────────────────────────────
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            DatabaseManager.close();
            System.out.println("[Shutdown] Database closed.");
        }, "ShutdownHook"));

        // ── Launch JavaFX ──────────────────────────────────────────────────────
        Application.launch(MainApp.class, args);
    }
}
