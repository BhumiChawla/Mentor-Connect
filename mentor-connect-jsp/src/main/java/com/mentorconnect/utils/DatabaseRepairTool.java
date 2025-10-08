package com.mentorconnect.utils;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


public class DatabaseRepairTool {
    private static final Logger logger = Logger.getLogger(DatabaseRepairTool.class.getName());
    
    
    public static String repairUsersTable() {
        StringBuilder result = new StringBuilder();
        Connection conn = null;
        
        try {
            result.append("Starting database repair process...\n");
            conn = DBUtil.getConnection();

            if (!tableExists(conn, "users")) {
                result.append("Users table does not exist. Creating it...\n");
                createUsersTable(conn);
                result.append("Users table created successfully.\n");
                return result.toString();
            }

            List<String> columns = getTableColumns(conn, "users");
            result.append("Current columns in users table: " + String.join(", ", columns) + "\n");

            if (columns.contains("first_name")) {
                result.append("Removing obsolete column: first_name\n");
                removeColumn(conn, "users", "first_name");
            }
            
            if (columns.contains("last_name")) {
                result.append("Removing obsolete column: last_name\n");
                removeColumn(conn, "users", "last_name");
            }
            
            if (columns.contains("phone")) {
                result.append("Removing obsolete column: phone\n");
                removeColumn(conn, "users", "phone");
            }

            if (!columns.contains("created_at")) {
                result.append("Adding missing column: created_at\n");
                addColumn(conn, "users", "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            }

            columns = getTableColumns(conn, "users");
            result.append("Final columns in users table: " + String.join(", ", columns) + "\n");
            
            if (!columns.contains("first_name") && !columns.contains("last_name") && 
                !columns.contains("phone") && columns.contains("username") && 
                columns.contains("email") && columns.contains("password") && 
                columns.contains("role") && columns.contains("created_at")) {
                result.append("Repair completed successfully! The users table now has the correct structure.\n");
            } else {
                result.append("Warning: Table structure may still have issues. Please check your MySQL permissions.\n");
            }

            conn.commit();
            
            return result.toString();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error repairing database: " + e.getMessage(), e);
            result.append("Error repairing database: ").append(e.getMessage()).append("\n");

            if (conn != null) {
                try {
                    conn.rollback();
                    result.append("Changes rolled back due to error.\n");
                } catch (SQLException rollbackEx) {
                    logger.log(Level.SEVERE, "Error rolling back transaction", rollbackEx);
                }
            }
            
            return result.toString();
        } finally {
            DBUtil.closeQuietly(conn);
        }
    }
    
    
    private static boolean tableExists(Connection conn, String tableName) throws SQLException {
        ResultSet rs = conn.getMetaData().getTables(null, null, tableName, null);
        boolean exists = rs.next();
        rs.close();
        return exists;
    }
    
    
    private static List<String> getTableColumns(Connection conn, String tableName) throws SQLException {
        List<String> columns = new ArrayList<>();
        ResultSet rs = conn.getMetaData().getColumns(null, null, tableName, null);
        while (rs.next()) {
            columns.add(rs.getString("COLUMN_NAME").toLowerCase());
        }
        rs.close();
        return columns;
    }
    
    
    private static void addColumn(Connection conn, String tableName, String columnDefinition) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            String sql = "ALTER TABLE " + tableName + " ADD COLUMN " + columnDefinition;
            stmt.executeUpdate(sql);
            logger.info("Added column to " + tableName + ": " + columnDefinition);
        }
    }
    
    
    private static void removeColumn(Connection conn, String tableName, String columnName) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            String sql = "ALTER TABLE " + tableName + " DROP COLUMN " + columnName;
            stmt.executeUpdate(sql);
            logger.info("Removed column from " + tableName + ": " + columnName);
        }
    }
    
    
    private static void createUsersTable(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(
                "CREATE TABLE users (" +
                "id INT PRIMARY KEY AUTO_INCREMENT, " +
                "username VARCHAR(50) NOT NULL UNIQUE, " +
                "password VARCHAR(255) NOT NULL, " +
                "email VARCHAR(100) NOT NULL UNIQUE, " +
                "role VARCHAR(20) NOT NULL, " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
            );
        }
    }
}

