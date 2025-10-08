package com.mentorconnect.utils;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.sql.DataSource;

import org.apache.log4j.Logger;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;


public class MySQLConnectionCleanupListener implements ServletContextListener {

    private static final Logger logger = Logger.getLogger(MySQLConnectionCleanupListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        logger.info("MySQL connection cleanup listener initialized");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {

        logger.info("Cleaning up database connections and deregistering JDBC drivers");

        try {
            Context initContext = new InitialContext();
            Context envContext = (Context) initContext.lookup("java:/comp/env");
            DataSource ds = (DataSource) envContext.lookup("jdbc/MentorConnectDB");
            
            if (ds instanceof AutoCloseable) {
                try {
                    ((AutoCloseable) ds).close();
                    logger.info("Successfully closed DataSource");
                } catch (Exception e) {
                    logger.error("Error closing DataSource", e);
                }
            }
        } catch (NamingException e) {
            logger.warn("Could not perform DataSource cleanup: " + e.getMessage());
        }

        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            try {
                DriverManager.deregisterDriver(driver);
                logger.info("Deregistered JDBC driver: " + driver);
            } catch (SQLException e) {
                logger.error("Error deregistering JDBC driver " + driver, e);
            }
        }

        try {
            AbandonedConnectionCleanupThread.checkedShutdown();
            logger.info("AbandonedConnectionCleanupThread shutdown successfully");
        } catch (Exception e) {
            logger.error("Error shutting down AbandonedConnectionCleanupThread", e);
        }
    }
}


