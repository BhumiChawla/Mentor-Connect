package com.mentorconnect.utils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;


public class RoleNameFixer {
    private static final Logger logger = Logger.getLogger(RoleNameFixer.class.getName());
    private static boolean isFixed = false;    
    public static synchronized void fixRoleNames() {
        if (isFixed) {
            return;
        }

        Connection conn = null;
        try {
            logger.info("Updating role names in database for consistency...");
            
            conn = DBUtil.getConnection();
            String sql = "UPDATE users SET role = 'STUDENT' WHERE role = 'MENTEE'";
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                int rowsAffected = stmt.executeUpdate();
                logger.info("Updated " + rowsAffected + " users from legacy MENTEE role to STUDENT role");
                
                isFixed = true;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating role names in database", e);
        } finally {
            DBUtil.closeQuietly(conn);
        }
    }
}


