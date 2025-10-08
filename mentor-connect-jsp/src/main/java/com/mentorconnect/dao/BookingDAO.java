package com.mentorconnect.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.mentorconnect.models.Booking;
import com.mentorconnect.utils.DBUtil;

public class BookingDAO {
    private static final Logger logger = Logger.getLogger(BookingDAO.class.getName());
    
    public boolean createBooking(Booking booking) {
        String sql = "INSERT INTO bookings (mentor_id, student_name, student_email, study_year, " +
                    "course, skill, meeting_time, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
                    
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, booking.getMentorId());
            stmt.setString(2, booking.getStudentName());
            stmt.setString(3, booking.getStudentEmail());
            stmt.setInt(4, booking.getStudyYear());
            stmt.setString(5, booking.getCourse());
            stmt.setString(6, booking.getSkill());
            stmt.setString(7, booking.getMeetingTime());
            stmt.setString(8, booking.getStatus());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Booking> getBookingsByMentorId(int mentorId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE mentor_id = ? ORDER BY meeting_time";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, mentorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bookings.add(buildBookingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    public boolean updateBookingStatus(int bookingId, String status) {
        String sql = "UPDATE bookings SET status = ? WHERE id = ?";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            stmt.setInt(2, bookingId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Booking> getPendingBookings(int mentorId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE mentor_id = ? AND status = 'PENDING' ORDER BY meeting_time";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, mentorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bookings.add(buildBookingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
    
    
    public List<Booking> getUpcomingSessionsForMentor(int mentorId) {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT * FROM bookings WHERE mentor_id = ? AND status = 'ACCEPTED' " +
                     "AND meeting_time > NOW() ORDER BY meeting_time";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, mentorId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                bookings.add(buildBookingFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
      
    public List<Booking> getUpcomingSessionsForStudent(int studentId) {
        List<Booking> bookings = new ArrayList<>();
        
        try {

            String emailSql = "SELECT email FROM users WHERE id = ?";
            String studentEmail = null;
            
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement emailStmt = conn.prepareStatement(emailSql)) {
                
                emailStmt.setInt(1, studentId);
                ResultSet emailRs = emailStmt.executeQuery();
                
                if (emailRs.next()) {
                    studentEmail = emailRs.getString("email");
                } else {

                    return bookings;
                }
            }

            String sql = "SELECT b.*, m.name as mentor_name FROM bookings b " +
                         "JOIN mentors m ON b.mentor_id = m.id " +
                         "WHERE b.student_email = ? AND b.status = 'ACCEPTED' " +
                         "AND b.meeting_time > NOW() ORDER BY b.meeting_time";
            
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, studentEmail);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    bookings.add(buildBookingFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return bookings;
    }
          
    public List<Booking> getPendingBookingsForStudent(int studentId) {
        List<Booking> bookings = new ArrayList<>();
        
        try {

            String emailSql = "SELECT email FROM users WHERE id = ?";
            String studentEmail = null;
            
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement emailStmt = conn.prepareStatement(emailSql)) {
                
                emailStmt.setInt(1, studentId);
                ResultSet emailRs = emailStmt.executeQuery();
                
                if (emailRs.next()) {
                    studentEmail = emailRs.getString("email");
                } else {

                    return bookings;
                }
            }

            String sql = "SELECT b.*, m.name as mentor_name FROM bookings b " +
                         "JOIN mentors m ON b.mentor_id = m.id " +
                         "WHERE b.student_email = ? " +
                         "AND b.status = 'PENDING' ORDER BY b.meeting_time";
            
            try (Connection conn = DBUtil.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql)) {
                
                stmt.setString(1, studentEmail);
                ResultSet rs = stmt.executeQuery();
                
                while (rs.next()) {
                    bookings.add(buildBookingFromResultSet(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return bookings;
    }
    
        private Booking buildBookingFromResultSet(ResultSet rs) throws SQLException {
        Booking booking = new Booking();
        
        try {
            booking.setId(rs.getInt("id"));
            booking.setMentorId(rs.getInt("mentor_id"));
            booking.setStudentName(rs.getString("student_name"));
            booking.setStudentEmail(rs.getString("student_email"));
            booking.setStudyYear(rs.getInt("study_year"));
            booking.setCourse(rs.getString("course"));
            booking.setSkill(rs.getString("skill"));
            booking.setMeetingTime(rs.getString("meeting_time"));
            booking.setStatus(rs.getString("status"));

            booking.setStudentFullName(rs.getString("student_name"));
            booking.setTopic(rs.getString("skill"));
        } catch (SQLException e) {

            Logger logger = Logger.getLogger(BookingDAO.class.getName());
            logger.log(Level.WARNING, "Error retrieving basic booking data: " + e.getMessage());
        }

        try {
            booking.setMentorName(rs.getString("mentor_name"));
        } catch (SQLException e) {

        }

        try {
            if (rs.getString("meeting_time") != null) {
                String meetingTime = rs.getString("meeting_time");

                String[] parts = meetingTime.split(" ");
                if (parts.length >= 2) {
                    booking.setFormattedDate(parts[0]);
                    booking.setStartTime(parts[1]);

                    booking.setEndTime(""); // Would need to calculate based on start time
                }
            }
        } catch (SQLException e) {

        }
        
        return booking;
    }
    
    public int getCompletedSessionsCount(int userId) {
        String sql = "SELECT COUNT(*) FROM bookings b " +
                    "JOIN users u ON b.student_email = u.email " +
                    "WHERE u.id = ? AND b.status = 'COMPLETED'";
        
        try (Connection conn = DBUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            logger.log(Level.WARNING, "Error getting completed sessions count", e);
        }
        
        return 0;
    }
}

