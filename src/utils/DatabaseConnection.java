package utils;

import java.sql.*;

/**
 * Database Connection Utility
 * Handles MySQL database connections for the Online Examination Portal
 */
public class DatabaseConnection {
    
    private static final String DATABASE_URL = "jdbc:mysql://localhost:3306/online_examination_portal";
    private static final String USERNAME = "root"; // Change as per your MySQL setup
    private static final String PASSWORD = "thumar"; // Replace with your actual MySQL root password
    
    private static Connection connection = null;
    
    /**
     * Get database connection
     * @return Connection object
     */
    public static Connection getConnection() {
        try {
            // Always create a new connection to avoid statement closed exceptions
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Create fresh connection
            Connection freshConnection = DriverManager.getConnection(DATABASE_URL, USERNAME, PASSWORD);
            System.out.println("Database connected successfully!");
            return freshConnection;
            
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Database connection failed!");
            e.printStackTrace();
        }
        
        return null;
    }
    
    /**
     * Close database connection
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection!");
            e.printStackTrace();
        }
    }
    
    /**
     * Test database connection
     * @return true if connection is successful
     */
    public static boolean testConnection() {
        try {
            Connection testConn = getConnection();
            return testConn != null && !testConn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
