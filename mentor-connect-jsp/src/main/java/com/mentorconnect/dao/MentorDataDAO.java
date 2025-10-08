package com.mentorconnect.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.mentorconnect.models.MentorData;
import com.mentorconnect.utils.DBUtil;

public class MentorDataDAO {
    private static final Logger logger = Logger.getLogger(MentorDataDAO.class.getName());
          public boolean saveMentorData(MentorData mentorData) {
        String sql = "INSERT INTO mentor_data (user_id, name, email, profile_image, expertise, years_experience, education, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            
            stmt.setInt(1, mentorData.getUserId());
            stmt.setString(2, mentorData.getName());
            stmt.setString(3, mentorData.getEmail());
            stmt.setString(4, mentorData.getProfileImage());
            stmt.setString(5, mentorData.getExpertise());
            stmt.setInt(6, mentorData.getYearsExperience());
              if (mentorData.getEducation() != null) {
                stmt.setString(7, mentorData.getEducation());
            } else {
                stmt.setNull(7, java.sql.Types.VARCHAR);
            }
              stmt.setString(8, mentorData.getStatus());
              logger.info("About to execute SQL insert into mentor_data table");
            logger.log(Level.INFO, "Parameters: userId={0}, name={1}, email={2}, profile={3}, expertise={4}, yearsExp={5}, edu={6}, status={7}", 
                new Object[]{mentorData.getUserId(), mentorData.getName(), mentorData.getEmail(), 
                             mentorData.getProfileImage(), mentorData.getExpertise(), 
                             mentorData.getYearsExperience(), mentorData.getEducation(), mentorData.getStatus()});
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {                if (generatedKeys.next()) {                        mentorData.setId(generatedKeys.getInt(1));
                        logger.log(Level.INFO, "Saved mentor data with ID: {0}", mentorData.getId());

                        return true;
                    }
                }
            }
            
            return false;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error saving mentor data: " + e.getMessage(), e);
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Error rolling back transaction", ex);
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    if (!conn.isClosed()) {
                        conn.commit(); // Commit any changes
                        logger.info("Transaction committed");
                    }
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Error committing transaction", e);
                } finally {
                    DBUtil.closeQuietly(conn); // Close connection
                }
            }
        }
    }
      
    public List<MentorData> getAllApprovedMentors() {
        List<MentorData> mentorDataList = new ArrayList<>();
        String sql = "SELECT * FROM mentor_data WHERE status = 'APPROVED' ORDER BY created_at DESC";
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
             
            while (rs.next()) {
                mentorDataList.add(buildMentorDataFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching approved mentors", e);
        } finally {
            DBUtil.closeQuietly(conn);
        }
        
        return mentorDataList;
    }
      
    public MentorData getMentorDataByUserId(int userId) {
        String sql = "SELECT * FROM mentor_data WHERE user_id = ?";
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setInt(1, userId);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return buildMentorDataFromResultSet(rs);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error fetching mentor data by user ID", e);
        } finally {
            DBUtil.closeQuietly(conn);
        }
        
        return null;
    }
      
    public boolean updateMentorStatus(int mentorDataId, String status) {
        String sql = "UPDATE mentor_data SET status = ? WHERE id = ?";
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            
            stmt.setString(1, status);
            stmt.setInt(2, mentorDataId);
              int affectedRows = stmt.executeUpdate();

            return affectedRows > 0;
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating mentor status: " + e.getMessage(), e);
            if (conn != null) {
                try {
                    conn.rollback(); // Rollback on error
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Error rolling back transaction", ex);
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    if (!conn.isClosed()) {
                        conn.commit(); // Commit any changes
                        logger.info("Status update transaction committed");
                    }
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Error committing transaction", e);
                } finally {
                    DBUtil.closeQuietly(conn); // Close connection
                }
            }
        }
    }
    
        private MentorData buildMentorDataFromResultSet(ResultSet rs) throws SQLException {
        MentorData mentorData = new MentorData();
        mentorData.setId(rs.getInt("id"));
        mentorData.setUserId(rs.getInt("user_id"));        mentorData.setName(rs.getString("name"));
        mentorData.setEmail(rs.getString("email"));
        mentorData.setProfileImage(rs.getString("profile_image"));
        mentorData.setExpertise(rs.getString("expertise"));
        mentorData.setYearsExperience(rs.getInt("years_experience"));
        mentorData.setEducation(rs.getString("education"));
        mentorData.setStatus(rs.getString("status"));
        mentorData.setCreatedAt(rs.getTimestamp("created_at"));
        mentorData.setUpdatedAt(rs.getTimestamp("updated_at"));
        
        return mentorData;
    }

    
    public int getApprovedMentorCount() {
        String sql = "SELECT COUNT(*) FROM mentor_data WHERE status = 'APPROVED'";
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting approved mentor count", e);
        } finally {
            DBUtil.closeQuietly(conn);
        }
        
        return 0;
    }
}


