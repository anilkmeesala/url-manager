package com.anil.utilapps.urlmanager.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * DatabaseHelper class for managing SQLite database connections and initialization.
 * Connects to "urls.db" database and creates the necessary tables.
 */
public class DatabaseHelper {
    private static final String DATABASE_URL = "jdbc:sqlite:urls.db";
    private static DatabaseHelper instance;
    private Connection connection;

    private DatabaseHelper() {
        try {
            initializeDatabase();
        } catch (SQLException e) {
            System.err.println("Failed to initialize database: " + e.getMessage());
            throw new RuntimeException("Database initialization failed", e);
        }
    }

    /**
     * Get singleton instance of DatabaseHelper
     * @return DatabaseHelper instance
     */
    public static synchronized DatabaseHelper getInstance() {
        if (instance == null) {
            instance = new DatabaseHelper();
        }
        return instance;
    }

    /**
     * Establishes connection to the SQLite database
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(DATABASE_URL);
                System.out.println("Connected to SQLite database: urls.db");
            }
        } catch (SQLException e) {
            System.err.println("Error establishing database connection: " + e.getMessage());
            throw new SQLException("Failed to connect to database", e);
        }
        return connection;
    }

    /**
     * Initializes the database by creating necessary tables
     * @throws SQLException if table creation fails
     */
    public void initializeDatabase() throws SQLException {
        String createURLTableSQL = """
            CREATE TABLE IF NOT EXISTS urls (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                url TEXT NOT NULL,
                title TEXT,
                description TEXT,
                tags TEXT,
                date_added DATETIME DEFAULT CURRENT_TIMESTAMP
            );
            """;

        try (Connection conn = getConnection();
             Statement statement = conn.createStatement()) {
            
            statement.execute(createURLTableSQL);
            System.out.println("Database initialized successfully. URLs table ready.");
            
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            throw new SQLException("Failed to initialize database tables", e);
        }
    }

    /**
     * Closes the database connection
     */
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed successfully.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }

    /**
     * Check if database connection is valid
     * @return true if connection is valid, false otherwise
     */
    public boolean isConnectionValid() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(5);
        } catch (SQLException e) {
            System.err.println("Error checking connection validity: " + e.getMessage());
            return false;
        }
    }
}