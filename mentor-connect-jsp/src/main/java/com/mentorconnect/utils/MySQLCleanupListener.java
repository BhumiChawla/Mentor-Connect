package com.mentorconnect.utils;

import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Enumeration;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;


@WebListener
public class MySQLCleanupListener implements ServletContextListener {
    
    private static final Logger logger = Logger.getLogger(MySQLCleanupListener.class.getName());
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Initializing MySQL cleanup listener");

        System.setProperty("com.mysql.cj.disableAbandonedConnectionCleanup", "true");
        System.setProperty("com.mysql.jdbc.disableAbandonedConnectionCleanup", "true"); // For older versions
        logger.info("Set system properties to disable MySQL abandoned connection cleanup thread");
        
        try {

            try {
                if (AbandonedConnectionCleanupThread.isAlive()) {
                    AbandonedConnectionCleanupThread.uncheckedShutdown();
                    logger.info("Shut down existing MySQL abandoned connection cleanup thread");
                }
            } catch (Throwable e) {
                logger.log(Level.WARNING, "Error checking or shutting down existing cleanup thread", e);
            }


            logger.info("Using API methods only to prevent cleanup thread creation");
        } catch (Exception e) {
            logger.log(Level.WARNING, "Could not prevent MySQL cleanup thread from starting", e);
        }

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                if (AbandonedConnectionCleanupThread.isAlive()) {
                    AbandonedConnectionCleanupThread.uncheckedShutdown();
                }
            } catch (Throwable e) {
                logger.log(Level.WARNING, "Error in shutdown hook cleanup", e);
            }
        }));
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Cleaning up MySQL resources on context destruction");

        try {
            DBUtil.resetDataSource();
            logger.info("Successfully reset DBUtil DataSource reference");
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error resetting DBUtil DataSource", e);
        }

        try {

            AbandonedConnectionCleanupThread.checkedShutdown();
            logger.info("MySQL abandoned connection cleanup thread shut down successfully via checkedShutdown");
        } catch (Throwable e) {
            logger.log(Level.WARNING, "Error during checkedShutdown of cleanup thread", e);

            try {
                AbandonedConnectionCleanupThread.uncheckedShutdown();
                logger.info("MySQL abandoned connection cleanup thread shut down via uncheckedShutdown");
            } catch (Throwable e2) {
                logger.log(Level.WARNING, "Error during uncheckedShutdown of cleanup thread", e2);
            }
        }

        try {

            if (AbandonedConnectionCleanupThread.isAlive()) {

                AbandonedConnectionCleanupThread.uncheckedShutdown();
                logger.info("Forced shutdown of MySQL abandoned connection cleanup thread");
            }
        } catch (Throwable e) {
            logger.log(Level.WARNING, "Error checking or interrupting cleanup thread", e);
        }

        try {

            Thread[] threads = new Thread[Thread.activeCount() * 2];
            int count = Thread.enumerate(threads);
            
            for (int i = 0; i < count; i++) {
                Thread thread = threads[i];
                if (thread != null && thread.getName() != null && 
                    (thread.getName().contains("mysql") || 
                     thread.getName().contains("MySQL") || 
                     thread.getName().contains("cleanup") || 
                     thread.getName().contains("abandoned"))) {
                    
                    final String threadName = thread.getName();
                    logger.info(() -> "Found potential MySQL cleanup thread: " + threadName);

                    try {
                        thread.interrupt();
                        logger.info(() -> "Successfully interrupted thread: " + threadName);
                    } catch (SecurityException se) {
                        logger.log(Level.WARNING, "Security exception when trying to interrupt thread", se);
                    }
                }
            }
        } catch (Throwable e) {
            logger.log(Level.WARNING, "Error while trying to find and interrupt MySQL-related threads", e);
        }

        logger.info("Deregistering all JDBC drivers");
        
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            final Driver driverInstance = driver;

            if (driver.getClass().getClassLoader() == cl) {
                try {
                    logger.info(() -> "Deregistering JDBC driver: " + driverInstance);
                    DriverManager.deregisterDriver(driver);
                } catch (SQLException e) {
                    logger.log(Level.WARNING, "Error deregistering JDBC driver", e);
                }
            } else {
                logger.info(() -> "Not deregistering JDBC driver " + driverInstance + 
                           " as it does not belong to this webapp's classloader");
            }
        }

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}


