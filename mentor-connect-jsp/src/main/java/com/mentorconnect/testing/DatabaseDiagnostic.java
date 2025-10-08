package com.mentorconnect.testing;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Logger;

import com.mentorconnect.models.MentorData;
import com.mentorconnect.utils.DBUtil;


public class DatabaseDiagnostic {
    private static final Logger logger = Logger.getLogger(DatabaseDiagnostic.class.getName());

    public static void main(String[] args) {
        System.out.println("Starting database diagnostics...");
        boolean success = runDiagnostics();
        System.out.println("Diagnostics completed with " + (success ? "SUCCESS" : "FAILURE"));
    }

    public static boolean runDiagnostics() {
        Connection conn = null;
        try {

            conn = DBUtil.getConnection();
            System.out.println("✓ Successfully connected to database");

            System.out.println("Auto-commit mode: " + conn.getAutoCommit());

            DatabaseMetaData metaData = conn.getMetaData();
            System.out.println("Database: " + metaData.getDatabaseProductName() + " " + metaData.getDatabaseProductVersion());

            ResultSet tables = metaData.getTables(null, null, "mentor_data", null);
            if (tables.next()) {
                System.out.println("✓ mentor_data table exists");

                ResultSet columns = metaData.getColumns(null, null, "mentor_data", null);
                System.out.println("\nmentor_data table columns:");
                while (columns.next()) {
                    System.out.println("  - " + columns.getString("COLUMN_NAME") + 
                                     " (" + columns.getString("TYPE_NAME") + ")");
                }
            } else {
                System.out.println("✗ ERROR: mentor_data table does not exist!");
                return false;
            }

            System.out.println("\nTesting data insertion...");
            MentorData testData = new MentorData(1, "Test Mentor", "test@example.com", "test-image.jpg", "Java,Testing");
            testData.setYearsExperience(5);
            testData.setEducation("BS Computer Science");
            testData.setStatus("PENDING");
            
            int insertedId = insertTestData(conn, testData);
            if (insertedId > 0) {
                System.out.println("✓ Successfully inserted test record with ID: " + insertedId);

                MentorData retrievedData = retrieveTestData(conn, insertedId);
                if (retrievedData != null) {
                    System.out.println("✓ Successfully retrieved test record: " + retrievedData.getName());

                    if (deleteTestData(conn, insertedId)) {
                        System.out.println("✓ Successfully cleaned up test record");
                    } else {
                        System.out.println("✗ Failed to clean up test record");
                    }
                } else {
                    System.out.println("✗ Failed to retrieve test record");
                }
            } else {
                System.out.println("✗ Failed to insert test record");
            }

            return true;
        } catch (SQLException e) {
            System.err.println("Database diagnostic error: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    if (!conn.isClosed()) {
                        conn.commit();  // Make sure to commit any pending transactions
                    }
                } catch (SQLException e) {
                    System.err.println("Error committing transaction: " + e.getMessage());
                } finally {
                    DBUtil.closeQuietly(conn);
                }
            }
        }
    }
    
    
    private static int insertTestData(Connection conn, MentorData data) throws SQLException {
        String sql = "INSERT INTO mentor_data (user_id, name, email, profile_image, expertise, bio, years_experience, education, status) " +
                     "VALUES (?, ?, ?, ?, ?, NULL, ?, ?, ?)";
                     
        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, data.getUserId());
            stmt.setString(2, data.getName());
            stmt.setString(3, data.getEmail());
            stmt.setString(4, data.getProfileImage());
            stmt.setString(5, data.getExpertise());
            stmt.setInt(6, data.getYearsExperience());
            stmt.setString(7, data.getEducation());
            stmt.setString(8, data.getStatus());
            
            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    return generatedKeys.getInt(1);
                }
            }
        }
        
        return -1;
    }
    
    
    private static MentorData retrieveTestData(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM mentor_data WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                MentorData data = new MentorData();
                data.setId(rs.getInt("id"));
                data.setUserId(rs.getInt("user_id"));
                data.setName(rs.getString("name"));
                data.setEmail(rs.getString("email"));
                data.setProfileImage(rs.getString("profile_image"));
                data.setExpertise(rs.getString("expertise"));

                data.setYearsExperience(rs.getInt("years_experience"));
                data.setEducation(rs.getString("education"));
                data.setStatus(rs.getString("status"));
                data.setCreatedAt(rs.getTimestamp("created_at"));
                data.setUpdatedAt(rs.getTimestamp("updated_at"));
                return data;
            }
        }
        
        return null;
    }
    
    
    private static boolean deleteTestData(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM mentor_data WHERE id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            
            int affectedRows = stmt.executeUpdate();
            return affectedRows > 0;
        }
    }
}


