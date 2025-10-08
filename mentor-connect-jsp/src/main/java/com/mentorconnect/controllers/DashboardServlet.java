package com.mentorconnect.controllers;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.mentorconnect.dao.BookingDAO;
import com.mentorconnect.dao.MentorDataDAO;
import com.mentorconnect.models.Booking;
import com.mentorconnect.models.MentorData;
import com.mentorconnect.models.User;

public class DashboardServlet extends HttpServlet {
    private BookingDAO bookingDAO;
    private MentorDataDAO mentorDataDAO;
    private static final Logger logger = Logger.getLogger(DashboardServlet.class.getName());

    @Override
    public void init() throws ServletException {
        try {
            bookingDAO = new BookingDAO();
            mentorDataDAO = new MentorDataDAO();
            logger.info("DashboardServlet initialized with BookingDAO and MentorDataDAO");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error initializing DAOs", e);
            bookingDAO = null;
            mentorDataDAO = null;
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        try {
            HttpSession session = request.getSession(false);
            
            if (session == null || session.getAttribute("user") == null) {
                logger.info("User not logged in, redirecting to login page");
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            User user = (User) session.getAttribute("user");
            String userRole = user.getRole();
            logger.info("User role detected: " + userRole);

            if ("mentor".equalsIgnoreCase(userRole) || "MENTOR".equalsIgnoreCase(userRole)) {
                handleMentorDashboard(request, response, user);
            } else if ("student".equalsIgnoreCase(userRole) || "STUDENT".equalsIgnoreCase(userRole)) {
                handleStudentDashboard(request, response, user);
            } else {
                logger.warning("Unknown role: " + userRole + " for user: " + user.getId());
                handleStudentDashboard(request, response, user);
            }
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error loading dashboard", e);
            request.setAttribute("error", "An error occurred loading the dashboard.");
            request.getRequestDispatcher("/jsp/error/500.jsp").forward(request, response);
        }
    }
    
    private void handleMentorDashboard(HttpServletRequest request, HttpServletResponse response, User user) 
            throws ServletException, IOException {
        try {
            logger.info("Loading mentor dashboard for user: " + user.getId());
            
            if (bookingDAO != null) {
                try {
                    List<Booking> upcomingSessions = bookingDAO.getUpcomingSessionsForMentor(user.getId());
                    request.setAttribute("upcomingSessions", upcomingSessions);
                    logger.info("Loaded " + (upcomingSessions == null ? 0 : upcomingSessions.size()) + " upcoming sessions for mentor");
                } catch (Exception e) {
                    logger.log(Level.WARNING, "Error loading upcoming sessions for mentor", e);
                    request.setAttribute("upcomingSessions", new ArrayList<Booking>());
                }
                
                try {
                    List<Booking> pendingRequests = bookingDAO.getPendingBookings(user.getId());
                    request.setAttribute("pendingRequests", pendingRequests);
                    logger.info("Loaded " + (pendingRequests == null ? 0 : pendingRequests.size()) + " pending requests for mentor");
                } catch (Exception e) {
                    logger.log(Level.WARNING, "Error loading pending requests for mentor", e);
                    request.setAttribute("pendingRequests", new ArrayList<Booking>());
                }
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error preparing mentor dashboard data", e);
        }
        request.setAttribute("user", user);
        request.getRequestDispatcher("/jsp/role/mentor-dashboard.jsp").forward(request, response);
    }
    
    private void handleStudentDashboard(HttpServletRequest request, HttpServletResponse response, User user) 
            throws ServletException, IOException {
        try {
            logger.info("Loading student dashboard for user: " + user.getId());
            
            List<Booking> upcomingSessions = new ArrayList<>();
            List<Booking> pendingBookings = new ArrayList<>();
            
            List<MentorData> allMentors = new ArrayList<>();
            if (mentorDataDAO != null) {
                try {
                    allMentors = mentorDataDAO.getAllApprovedMentors();
                    logger.info("Loaded " + allMentors.size() + " approved mentors");
                } catch (Exception e) {
                    logger.log(Level.WARNING, "Error loading approved mentors", e);
                }
            }
            
            if (bookingDAO != null) {
                try {
                    upcomingSessions = bookingDAO.getUpcomingSessionsForStudent(user.getId());
                    logger.info("Loaded " + upcomingSessions.size() + " upcoming sessions for student");
                } catch (Exception e) {
                    logger.log(Level.WARNING, "Error loading upcoming sessions for student", e);
                }
                
                try {
                    pendingBookings = bookingDAO.getPendingBookingsForStudent(user.getId());
                    logger.info("Loaded " + pendingBookings.size() + " pending bookings for student");
                } catch (Exception e) {
                    logger.log(Level.WARNING, "Error loading pending bookings for student", e);
                }
            } else {
                logger.warning("BookingDAO is null, cannot load student booking data");
            }
            request.setAttribute("upcomingSessions", upcomingSessions);
            request.setAttribute("pendingBookings", pendingBookings);
            request.setAttribute("mentors", allMentors);
            request.setAttribute("totalLearningHours", getTotalLearningHours(upcomingSessions));
            request.setAttribute("completedSessions", getCompletedSessions(user.getId()));
            
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error preparing student dashboard data", e);
        }
        
        request.setAttribute("user", user);
        request.getRequestDispatcher("/jsp/student-dashboard.jsp").forward(request, response);
    }
    
    private int getTotalLearningHours(List<Booking> sessions) {
        return sessions != null ? sessions.size() : 0;
    }

    private int getCompletedSessions(int userId) {
        if (bookingDAO != null) {
            try {
                return bookingDAO.getCompletedSessionsCount(userId);
            } catch (Exception e) {
                logger.log(Level.WARNING, "Error getting completed sessions count", e);
            }
        }
        return 0;
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String pathInfo = request.getPathInfo();
            if (pathInfo != null && pathInfo.startsWith("/requests/")) {
                String[] pathParts = pathInfo.split("/");
                if (pathParts.length >= 4) {
                    int bookingId = Integer.parseInt(pathParts[2]);
                    String action = pathParts[3];
                    
                    boolean success = bookingDAO.updateBookingStatus(bookingId, 
                        "accept".equals(action) ? "ACCEPTED" : "REJECTED");
                    
                    response.setContentType("application/json");
                    response.getWriter().write("{\"success\": " + success + "}");
                    return;
                }
            }
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error processing booking action", e);
            response.setContentType("application/json");
            response.getWriter().write("{\"success\": false, \"error\": \"Server error\"}");
        }
    }
}

