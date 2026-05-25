package com.expensetracker.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection Utility Class
 * --------------------------
 * Provides a single static method to get a MySQL database connection.
 * Uses JDBC DriverManager to establish the connection.
 *
 * Pattern: Utility/Helper class (not Singleton, keeps it simple & beginner-friendly)
 * Security: Credentials can be externalized to a properties file in production.
 */
public class DBConnection {

    // ── Database connection parameters ──────────────────────────────────────
    private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";
    private static final String URL      = "jdbc:mysql://localhost:3306/expense_tracker"
                                           + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String DB_USER  = "root";          // Change to your MySQL username
    private static final String PASSWORD = "root";          // Change to your MySQL password

    /**
     * Returns a new JDBC Connection to the expense_tracker database.
     * Caller is responsible for closing the connection after use.
     *
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Load the MySQL JDBC driver class
            Class.forName(DRIVER);
            // Create and return the connection
            return DriverManager.getConnection(URL, DB_USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. "
                    + "Make sure mysql-connector-java is in your classpath.", e);
        }
    }

    /**
     * Quietly closes a Connection without throwing exceptions.
     * Useful in finally blocks.
     *
     * @param conn Connection to close (can be null)
     */
    public static void close(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("[DBConnection] Error closing connection: " + e.getMessage());
            }
        }
    }
}
