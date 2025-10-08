package com.mentorconnect.utils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public class DatabaseConnectionTest {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/mentorconnect?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Chandigarh1436@";
    
    public static String testConnection() {
        StringWriter sw = new StringWriter();
        PrintWriter output = new PrintWriter(sw);
        
        try {

            output.println("Step 1: Testing MySQL JDBC driver...");
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                output.println("SUCCESS: MySQL JDBC driver is properly loaded.");
            } catch (ClassNotFoundException e) {
                output.println("ERROR: MySQL JDBC driver not found. Error: " + e.getMessage());
                output.println("Please make sure mysql-connector-java is in your classpath.");
                return sw.toString();
            }

            output.println("\nStep 2: Testing connection to MySQL server...");
            try (Connection conn = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    DB_USER, DB_PASSWORD)) {
                output.println("SUCCESS: Connected to MySQL server successfully.");
            } catch (SQLException e) {
                output.println("ERROR: Could not connect to MySQL server. Error: " + e.getMessage());
                output.println("Please make sure MySQL is running and credentials are correct.");
                return sw.toString();
            }

            output.println("\nStep 3: Testing connection to 'mentorconnect' database...");
            Connection conn = null;
            try {
                conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                output.println("SUCCESS: Connected to 'mentorconnect' database successfully.");
            } catch (SQLException e) {
                output.println("ERROR: Could not connect to 'mentorconnect' database. Error: " + e.getMessage());
                
                if (e.getMessage().contains("Unknown database")) {
                    output.println("The database 'mentorconnect' does not exist. Attempting to create it...");
                    try {

                        try (Connection tempConn = DriverManager.getConnection(
                                "jdbc:mysql://localhost:3306?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                                DB_USER, DB_PASSWORD);
                             Statement stmt = tempConn.createStatement()) {
                            
                            stmt.execute("CREATE DATABASE IF NOT EXISTS mentorconnect");
                            output.println("SUCCESS: Created 'mentorconnect' database.");

                            conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                            output.println("SUCCESS: Connected to newly created 'mentorconnect' database.");
                        }
                    } catch (SQLException createEx) {
                        output.println("ERROR: Failed to create 'mentorconnect' database: " + createEx.getMessage());
                        return sw.toString();
                    }
                } else {
                    return sw.toString();
                }
            }

            output.println("\nStep 4: Testing if 'users' table exists...");
            try (Statement stmt = conn.createStatement()) {
                stmt.executeQuery("SELECT 1 FROM users LIMIT 1");
                output.println("SUCCESS: 'users' table exists.");
            } catch (SQLException e) {
                output.println("ERROR: 'users' table does not exist or cannot be accessed. Error: " + e.getMessage());
                output.println("Attempting to create 'users' table...");
                
                try (Statement stmt = conn.createStatement()) {
                    stmt.execute(
                        "CREATE TABLE IF NOT EXISTS users (" +
                        "id INT PRIMARY KEY AUTO_INCREMENT, " +
                        "username VARCHAR(50) NOT NULL UNIQUE, " +
                        "password VARCHAR(255) NOT NULL, " +
                        "email VARCHAR(100) NOT NULL UNIQUE, " +
                        "role VARCHAR(20) NOT NULL, " +
                        "first_name VARCHAR(50) DEFAULT NULL, " +
                        "last_name VARCHAR(50) DEFAULT NULL, " +
                        "phone VARCHAR(20) DEFAULT NULL, " +
                        "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
                    );
                    output.println("SUCCESS: Created 'users' table.");
                } catch (SQLException createEx) {
                    output.println("ERROR: Failed to create 'users' table: " + createEx.getMessage());
                }
            } finally {
                if (conn != null) {
                    try {
                        conn.close();
                    } catch (SQLException e) {
                        output.println("Warning: Error closing connection: " + e.getMessage());
                    }
                }
            }

            output.println("\nStep 5: Testing DBUtil.getConnection()...");
            try (Connection dbUtilConn = DBUtil.getConnection()) {
                output.println("SUCCESS: DBUtil.getConnection() works properly.");
            } catch (SQLException e) {
                output.println("ERROR: DBUtil.getConnection() failed. Error: " + e.getMessage());
                output.println("This is likely the source of your 'Database error' message.");
            }
            
            output.println("\nDiagnosis complete. If any errors were reported above, fix them to resolve your database connection issues.");
            
            return sw.toString();
        } finally {
            output.close();
        }
    }
}

