package com.mentorconnect.util;

import java.io.IOException;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class MentorConnectLogger {
    private static final Logger LOGGER = Logger.getLogger("MentorConnect");
    private static boolean isInitialized = false;
    
    public static synchronized void init() {
        if (!isInitialized) {
            try {
                // Configure the logger with a file handler
                FileHandler fileHandler = new FileHandler("mentorconnect.log", true);
                fileHandler.setFormatter(new SimpleFormatter());
                LOGGER.addHandler(fileHandler);
                LOGGER.setLevel(Level.ALL);
                isInitialized = true;
            } catch (IOException e) {
                System.err.println("Failed to initialize logger: " + e.getMessage());
            }
        }
    }
    
    public static void severe(String message) {
        init();
        LOGGER.severe(message);
    }
    
    public static void severe(String message, Throwable thrown) {
        init();
        LOGGER.log(Level.SEVERE, message, thrown);
    }
    
    public static void warning(String message) {
        init();
        LOGGER.warning(message);
    }
    
    public static void info(String message) {
        init();
        LOGGER.info(message);
    }
}
