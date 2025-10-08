package com.mentorconnect.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.mentorconnect.models.User;
import com.mentorconnect.utils.DBUtil;

public class UserDAO {
    private static final Logger logger = Logger.getLogger(UserDAO.class.getName());

    
    private User buildUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setEmail(rs.getString("email"));
        user.setRole(rs.getString("role"));
        
        java.sql.Timestamp timestamp = rs.getTimestamp("created_at");
        if (timestamp != null) {
            user.setCreatedAt(timestamp.toLocalDateTime());
        }
        
        return user;
    }

    public User authenticate(String username, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        Connection conn = null;
        
        try {
            conn = DBUtil.getConnection();


            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                stmt.setString(2, password);
                
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        User user = buildUserFromResultSet(rs);

                        if ("MENTEE".equals(user.getRole())) {
                            String oldUsername = user.getUsername();
                            user.setRole("STUDENT");
                            logger.info(() -> "Converted legacy MENTEE role to STUDENT for user: " + oldUsername);
                        }
                        
                        return user;
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error during authentication", e);
            throw e;
        } finally {

            DBUtil.closeQuietly(conn);
        }
    }
    
    
    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        Connection conn = null;
        
        try {
            conn = DBUtil.getConnection();
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, email);
                
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return buildUserFromResultSet(rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error when finding user by email", e);
            throw e;
        } finally {

            DBUtil.commitAndClose(conn);
        }
    }
    
    
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = null;
        
        try {
            conn = DBUtil.getConnection();
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, username);
                
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) {
                        return buildUserFromResultSet(rs);
                    }
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Database error when finding user by username", e);
            throw e;
        } finally {

            DBUtil.commitAndClose(conn);
        }
    }
    
    
    public boolean registerUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, email, password, role) VALUES (?, ?, ?, ?)";
        Connection conn = null;
        
        try {
            conn = DBUtil.getConnection();

            try (Statement testStmt = conn.createStatement()) {
                testStmt.execute("SELECT 1");
            }
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, user.getUsername());
                stmt.setString(2, user.getEmail());
                stmt.setString(3, user.getPassword());
                stmt.setString(4, user.getRole());
                
                int affectedRows = stmt.executeUpdate();

                conn.commit();
                
                return affectedRows > 0;
            }
        } catch (SQLException e) {

            DBUtil.rollbackAndClose(conn);

            logger.log(Level.SEVERE, 
                    "Database error during user registration: {0}, SQL State: {1}, Error Code: {2}", 
                    new Object[]{e.getMessage(), e.getSQLState(), e.getErrorCode()});
            throw e;
        } finally {

            DBUtil.commitAndClose(conn);
        }
    }
}

