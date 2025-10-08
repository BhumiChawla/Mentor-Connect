package com.mentorconnect.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;


public class DBUtil {
    private static final Logger logger = Logger.getLogger(DBUtil.class.getName());
    private static volatile DataSource dataSource = null;
    private static volatile boolean jndiLookupFailed = false;
    private static volatile ConnectionPool connectionPool = null;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/mentorconnect?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&disableAbandonedConnectionCleanup=true";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Chandigarh1436@";

    static {
        try {

            Class.forName("com.mysql.cj.jdbc.Driver");
            logger.info("MySQL JDBC Driver registered successfully in DBUtil");

            System.setProperty("com.mysql.cj.disableAbandonedConnectionCleanup", "true");
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "MySQL JDBC Driver not found", e);
        }
    }

    
    public static Connection getConnection() throws SQLException {
        Connection conn = null;

        try {
            if (connectionPool == null) {

                connectionPool = ConnectionPool.getInstance();
            }
            conn = connectionPool.getConnection();
            return conn;
        } catch (Exception e) {
            logger.log(Level.WARNING, "Failed to get connection from pool", e);

        }

        if (!jndiLookupFailed) {
            conn = getJndiConnection();
            if (conn != null) {
                return conn;
            }
        }

        return getDirectConnection();
    }
    
    
    private static synchronized Connection getJndiConnection() {
        if (jndiLookupFailed) {
            return null;
        }
        
        try {
            if (dataSource == null) {
                try {
                    Context initContext = new InitialContext();
                    Context envContext = (Context) initContext.lookup("java:comp/env");
                    dataSource = (DataSource) envContext.lookup("jdbc/MentorConnectDB");
                    logger.info("JNDI DataSource initialized successfully");
                } catch (NamingException e) {
                    jndiLookupFailed = true;
                    logger.log(Level.WARNING, "JNDI resource lookup failed - will use direct connections", e);
                    return null;
                }
            }
            
            if (dataSource != null) {
                try {
                    Connection conn = dataSource.getConnection();
                    logger.info("Got connection from JNDI DataSource");
                    return conn;
                } catch (SQLException e) {
                    logger.log(Level.WARNING, "Failed to get connection from JNDI DataSource", e);

                }
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Unexpected error getting JNDI connection", e);
        }
        
        return null;
    }
    
    
    private static Connection getDirectConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
            logger.info("Got direct database connection");
            return conn;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Failed to get direct database connection", e);
            throw e;
        }
    }

    
    public static void closeQuietly(AutoCloseable resource) {
        try {
            if (resource != null) {
                resource.close();
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error closing resource", e);
        }
    }

    
    public static void commitAndClose(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    try {
                        if (!conn.getAutoCommit()) {
                            conn.commit();
                        }
                    } catch (SQLException e) {
                        logger.log(Level.WARNING, "Error committing transaction", e);
                        try {
                            conn.rollback();
                        } catch (SQLException re) {
                            logger.log(Level.SEVERE, "Error rolling back transaction", re);
                        }
                    }
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Error checking connection state", e);
            } finally {
                closeQuietly(conn);
            }
        }
    }

    
    public static void rollbackAndClose(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    try {
                        conn.rollback();
                    } catch (SQLException e) {
                        logger.log(Level.WARNING, "Error rolling back transaction", e);
                    }
                }
            } catch (SQLException e) {
                logger.log(Level.WARNING, "Error checking connection state", e);
            } finally {
                closeQuietly(conn);
            }
        }
    }
}

