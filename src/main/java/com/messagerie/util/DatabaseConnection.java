package com.messagerie.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Utility class for database connection management
 * Uses Singleton pattern to manage database connections
 */
public class DatabaseConnection {
    
    private static DatabaseConnection instance;
    private String url;
    private String username;
    private String password;
    private String driver;
    
    private DatabaseConnection() {
        loadProperties();
    }
    
    /**
     * Get singleton instance
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
    
    /**
     * Load database properties from database.properties file
     */
    private void loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (input == null) {
                // Default values if properties file not found
                url = "jdbc:mysql://localhost:3306/messagerie_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
                username = "root";
                password = "";
                driver = "com.mysql.cj.jdbc.Driver";
            } else {
                props.load(input);
                url = props.getProperty("db.url", "jdbc:mysql://localhost:3306/messagerie_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true");
                username = props.getProperty("db.username", "root");
                password = props.getProperty("db.password", "");
                driver = props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver");
            }
            
            // Load JDBC driver
            try {
                Class.forName(driver);
            } catch (ClassNotFoundException e) {
                throw new RuntimeException(
                    "MySQL JDBC Driver not found in classpath!\n" +
                    "Please ensure mysql-connector-java-8.0.33.jar is in the lib/ folder\n" +
                    "and included in the classpath when running the application.\n" +
                    "Run download_mysql_driver.bat to download it automatically.", e);
            }
        } catch (IOException e) {
            throw new RuntimeException("Error loading database properties file", e);
        }
    }
    
    /**
     * Get a new database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
    
    /**
     * Test database connection
     * @return true if connection successful
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}

