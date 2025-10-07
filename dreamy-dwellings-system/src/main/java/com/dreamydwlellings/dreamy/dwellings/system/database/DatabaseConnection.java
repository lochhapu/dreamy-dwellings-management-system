package com.dreamydwlellings.dreamy.dwellings.system.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Database connection utility class
 */
public class DatabaseConnection {
    
    private static final Logger logger = Logger.getLogger(DatabaseConnection.class.getName());
    
    // Database credentials
    private static final String URL = "jdbc:mysql://localhost:3306/dreamydwellingsdb";
    private static final String USER = "root"; // MySQL username
    private static final String PASSWORD = "12345"; // MySQL password
    
    // Private constructor to prevent instantiation
    private DatabaseConnection() {
    }
    
    /**
     * Get a database connection
     * @return Connection object
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Establish connection
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            logger.log(Level.INFO, "Database connection established successfully");
            
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "MySQL JDBC Driver not found", e);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to establish database connection", e);
        }
        
        return conn;
    }
    
    /**
     * Close database connection
     * @param conn Connection to close
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
                logger.log(Level.INFO, "Database connection closed");
            } catch (SQLException e) {
                logger.log(Level.SEVERE, "Error closing database connection", e);
            }
        }
    }
    
    /**
     * Test the database connection
     * @return true if connection is successful
     */
    public static boolean testConnection() {
        Connection conn = getConnection();
        boolean isConnected = (conn != null);
        closeConnection(conn);
        return isConnected;
    }
}