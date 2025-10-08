package com.mentorconnect.utils;

import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;


@WebListener
public class DatabaseInitListener implements ServletContextListener {
    private static final Logger logger = Logger.getLogger(DatabaseInitListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Initializing database schema at application startup");
        try {
            DatabaseInitializer.initializeDatabase();
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error initializing database schema", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Application context destroyed, performing cleanup");
        try {

            Class.forName("com.mysql.cj.jdbc.Driver");

            ThreadGroup root = Thread.currentThread().getThreadGroup().getParent();
            while (root.getParent() != null) {
                root = root.getParent();
            }

            Thread[] threads = new Thread[root.activeCount()];
            root.enumerate(threads);
            for (Thread thread : threads) {
                if (thread != null && thread.getName().contains("Abandoned connection cleanup thread")) {
                    thread.interrupt();
                    logger.info("Successfully interrupted MySQL cleanup thread");
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error during MySQL cleanup thread shutdown", e);
        }
    }
}

