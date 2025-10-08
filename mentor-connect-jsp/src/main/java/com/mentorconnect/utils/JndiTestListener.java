package com.mentorconnect.utils;

import java.sql.Connection;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import javax.sql.DataSource;


@WebListener
public class JndiTestListener implements ServletContextListener {
    private static final Logger logger = Logger.getLogger(JndiTestListener.class.getName());
    
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("============= JNDI TEST STARTING =============");
        logger.info("Servlet context path: " + sce.getServletContext().getContextPath());
        
        try {
            logger.info("Testing JNDI lookup...");

            System.setProperty(Context.INITIAL_CONTEXT_FACTORY, 
                              "org.apache.naming.java.javaURLContextFactory");
            System.setProperty(Context.URL_PKG_PREFIXES, 
                              "org.apache.naming");

            InitialContext initContext = new InitialContext();
            logger.info("InitialContext created: " + initContext);

            try {
                DataSource ds = (DataSource) initContext.lookup("java:comp/env/jdbc/MentorConnectDB");
                logger.info("Direct JNDI lookup successful: " + ds);

                try (Connection conn = ds.getConnection()) {
                    logger.info("Database connection established successfully: " + 
                               conn.getMetaData().getURL());
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Connection test failed", e);
                }
            } catch (NamingException e) {
                logger.log(Level.WARNING, "Direct JNDI lookup failed, trying two-step approach", e);
                
                try {

                    Context envContext = (Context) initContext.lookup("java:comp/env");
                    logger.info("Environment context obtained: " + envContext);
                    
                    try {
                        logger.info("Listing available JNDI resources in java:comp/env:");
                        javax.naming.NamingEnumeration<javax.naming.NameClassPair> list = envContext.list("");
                        while (list.hasMore()) {
                            javax.naming.NameClassPair entry = list.next();
                            logger.info(" - " + entry.getName() + " [" + entry.getClassName() + "]");
                        }
                    } catch (Exception e1) {
                        logger.log(Level.WARNING, "Failed to list JNDI resources", e1);
                    }

                    DataSource ds = (DataSource) envContext.lookup("jdbc/MentorConnectDB");
                    logger.info("Two-step JNDI lookup successful: " + ds);

                    try (Connection conn = ds.getConnection()) {
                        logger.info("Database connection established successfully: " + 
                                   conn.getMetaData().getURL());
                    } catch (Exception e2) {
                        logger.log(Level.SEVERE, "Connection test failed", e2);
                    }
                } catch (NamingException ne) {
                    logger.log(Level.SEVERE, "All JNDI lookups failed", ne);
                }
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "JNDI initialization error", e);
        }
        logger.info("============= JNDI TEST COMPLETE =============");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {

    }
}

