package com.mentorconnect.utils;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

import org.apache.log4j.Logger;


@WebListener
public class JNDIContextListener implements ServletContextListener {

    private static final Logger logger = Logger.getLogger(JNDIContextListener.class);
    private Context initialContext;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Initializing JNDI context");
        try {

            System.setProperty(Context.INITIAL_CONTEXT_FACTORY, "org.apache.naming.java.javaURLContextFactory");
            System.setProperty(Context.URL_PKG_PREFIXES, "org.apache.naming");

            initialContext = new InitialContext();

            sce.getServletContext().setAttribute("jndiContext", initialContext);
            logger.info("JNDI context successfully initialized");
        } catch (NamingException e) {
            logger.error("Failed to initialize JNDI context", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Cleaning up JNDI context");
        try {

            sce.getServletContext().removeAttribute("jndiContext");

            try {

                initialContext.removeFromEnvironment(Context.INITIAL_CONTEXT_FACTORY);
                initialContext.removeFromEnvironment(Context.URL_PKG_PREFIXES);
            } catch (Exception e) {
                logger.warn("Exception while unbinding JNDI resources", e);
            }

            if (initialContext != null) {
                initialContext.close();
                initialContext = null;
                logger.info("JNDI context successfully closed");
            }

            System.clearProperty(Context.INITIAL_CONTEXT_FACTORY);
            System.clearProperty(Context.URL_PKG_PREFIXES);
            
        } catch (NamingException e) {
            logger.error("Error closing JNDI context", e);
        }
    }
}

