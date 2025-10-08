package com.mentorconnect.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.mentorconnect.models.Mentor;
import com.mentorconnect.utils.DBUtil;

public class MentorDAO {
    
    public List<Mentor> getAllMentors() {
        List<Mentor> mentors = new ArrayList<>();
        String sql = "SELECT m.*, GROUP_CONCAT(ms.skill) as skills FROM mentors m " +
                    "LEFT JOIN mentor_skills ms ON m.id = ms.mentor_id " +
                    "GROUP BY m.id";
                    
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Mentor mentor = new Mentor();
                mentor.setId(rs.getInt("id"));
                mentor.setName(rs.getString("name"));
                mentor.setEmail(rs.getString("email"));
                mentor.setImageUrl(rs.getString("image_url"));
                mentor.setRating(rs.getDouble("rating"));
                mentor.setAvailability(rs.getString("availability"));
                
                String skills = rs.getString("skills");
                if (skills != null) {
                    mentor.setSkills(skills.split(","));
                }
                
                mentors.add(mentor);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return mentors;
    }    public boolean enrollMentor(Mentor mentor) {
        String sql = "INSERT INTO mentors (name, email, image_url) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, mentor.getName());
            stmt.setString(2, mentor.getEmail());

            String imageUrl = mentor.getImageUrl();
            if (imageUrl == null || imageUrl.trim().isEmpty()) {
                imageUrl = "default-profile.jpg";
            }
            stmt.setString(3, imageUrl);
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows == 0) {
                throw new SQLException("Creating mentor failed, no rows affected.");
            }
            
            ResultSet generatedKeys = stmt.getGeneratedKeys();
            if (generatedKeys.next()) {
                int mentorId = generatedKeys.getInt(1);
                if (mentor.getSkills() != null && mentor.getSkills().length > 0) {
                    insertMentorSkills(conn, mentorId, mentor.getSkills());
                }

                return true;
            } else {
                throw new SQLException("Creating mentor failed, no ID obtained.");
            }
        } catch (SQLException e) {
            System.err.println("Error enrolling mentor: " + e.getMessage());
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    System.err.println("Error rolling back: " + ex.getMessage());
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    if (!conn.isClosed()) {
                        conn.commit(); // Commit any changes
                        System.out.println("Mentor enrollment transaction committed");
                    }
                } catch (SQLException e) {
                    System.err.println("Error committing transaction: " + e.getMessage());
                } finally {
                    DBUtil.closeQuietly(conn);
                }
            }
        }
    }
    
    private void insertMentorSkills(Connection conn, int mentorId, String[] skills) throws SQLException {
        String sql = "INSERT INTO mentor_skills (mentor_id, skill) VALUES (?, ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (String skill : skills) {
                stmt.setInt(1, mentorId);
                stmt.setString(2, skill.trim());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }
    
    public Mentor getMentorById(int mentorId) {
        String sql = "SELECT m.*, GROUP_CONCAT(ms.skill) as skills FROM mentors m " +
                    "LEFT JOIN mentor_skills ms ON m.id = ms.mentor_id " +
                    "WHERE m.id = ?";
                    
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, mentorId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                Mentor mentor = new Mentor();
                mentor.setId(rs.getInt("id"));
                mentor.setName(rs.getString("name"));
                mentor.setEmail(rs.getString("email"));
                mentor.setImageUrl(rs.getString("image_url"));
                mentor.setRating(rs.getDouble("rating"));
                mentor.setAvailability(rs.getString("availability"));
                
                String skills = rs.getString("skills");
                if (skills != null) {
                    mentor.setSkills(skills.split(","));
                }
                
                return mentor;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
}

