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


@WebListener
public class MySQLDriverListener implements ServletContextListener {
    
    private static final Logger LOGGER = Logger.getLogger(MySQLDriverListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent event) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            LOGGER.info("MySQL JDBC Driver registered successfully");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Could not load MySQL JDBC driver", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {

        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            Driver driver = drivers.nextElement();
            try {
                DriverManager.deregisterDriver(driver);
                LOGGER.info("Deregistered JDBC driver: " + driver);
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error deregistering driver: " + driver, e);
            }
        }
    }
}

