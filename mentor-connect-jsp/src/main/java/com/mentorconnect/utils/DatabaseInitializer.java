package com.mentorconnect.utils;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


public class DatabaseInitializer {
    private static final Logger logger = Logger.getLogger(DatabaseInitializer.class.getName());
    private static boolean isInitialized = false;
    
        public static synchronized void initializeDatabase() {
        if (isInitialized) {
            return;
        }
        
        Connection conn = null;
        try {
            logger.info("Initializing database schema...");

            List<String> statements = readSqlStatements();

            conn = DBUtil.getConnection();
            try (Statement stmt = conn.createStatement()) {
                for (String sql : statements) {
                    if (!sql.trim().isEmpty()) {
                        try {
                            logger.info("Executing SQL: " + sql.substring(0, Math.min(50, sql.length())) + "...");
                            stmt.execute(sql);
                        } catch (SQLException e) {

                            logger.log(Level.WARNING, "SQL statement failed: " + e.getMessage(), e);
                        }
                    }
                }
                
                conn.commit();
                logger.info("Database schema initialization completed successfully");

                RoleNameFixer.fixRoleNames();
                
                isInitialized = true;
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to initialize database schema", e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    logger.log(Level.SEVERE, "Failed to rollback transaction", rollbackEx);
                }
            }
        } finally {
            DBUtil.closeQuietly(conn);
        }
    }
    
    
    private static List<String> readSqlStatements() throws IOException {
        List<String> statements = new ArrayList<>();
        StringBuilder currentStatement = new StringBuilder();
        
        try (InputStream is = DatabaseInitializer.class.getClassLoader().getResourceAsStream("schema.sql");
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            
            String line;
            while ((line = reader.readLine()) != null) {

                line = line.trim();
                if (line.isEmpty() || line.startsWith("--")) {
                    continue;
                }
                
                currentStatement.append(line).append(" ");

                if (line.endsWith(";")) {
                    statements.add(currentStatement.toString());
                    currentStatement = new StringBuilder();
                }
            }

            if (currentStatement.length() > 0) {
                statements.add(currentStatement.toString());
            }
        }
        
        return statements;
    }
}


