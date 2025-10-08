package com.mentorconnect.util;

public class MentorConnectLogger {
    
    public static void severe(String message) {
        System.err.println("[SEVERE] " + message);
    }
    
    public static void severe(String message, Throwable thrown) {
        System.err.println("[SEVERE] " + message);
        thrown.printStackTrace();
    }
    
    public static void warning(String message) {
        System.err.println("[WARNING] " + message);
    }
    
    public static void info(String message) {
        System.out.println("[INFO] " + message);
    }
}
