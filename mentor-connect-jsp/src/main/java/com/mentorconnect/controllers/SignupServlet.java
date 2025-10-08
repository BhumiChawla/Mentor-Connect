package com.mentorconnect.controllers;

import java.io.IOException;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mentorconnect.dao.UserDAO;
import com.mentorconnect.models.User;

public class SignupServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(SignupServlet.class.getName());
    private UserDAO userDAO;

    @Override
    public void init() throws ServletException {
        userDAO = new UserDAO();
        logger.info("SignupServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        request.setAttribute("showSignupForm", true);
        request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {

            String username = request.getParameter("username");
            String email = request.getParameter("email");
            String password = request.getParameter("password");
            String confirmPassword = request.getParameter("confirmPassword");
            String role = request.getParameter("role");

            if (validateSimpleSignupData(request, username, email, password, confirmPassword, role)) {
                processRegistration(request, response, username, email, password, role);
            } else {

                request.setAttribute("showSignupForm", true);
                request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
            }
        } catch (SQLException e) {
            handleError(request, response, "Database error during user registration", e, "Database error. Please try again later.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            handleError(request, response, "Validation error during user registration", e, "Invalid input data. Please check your entries.");
        } catch (RuntimeException e) {
            handleError(request, response, "Unexpected error during user registration", e, "An unexpected error occurred. Please try again later.");
        }
    }
    
    
    private void processRegistration(HttpServletRequest request, HttpServletResponse response, 
                                    String username, String email, String password, 
                                    String role) 
                                    throws SQLException, ServletException, IOException {

        if (userDAO.findByUsername(username) != null) {
            request.setAttribute("error", "Username already exists.");
            request.setAttribute("showSignupForm", true);
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
            return;
        }

        if (userDAO.findByEmail(email) != null) {
            request.setAttribute("error", "Email already registered.");
            request.setAttribute("showSignupForm", true);
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
            return;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);  // In a real app, you'd hash this password
        user.setRole(role);

        if (userDAO.registerUser(user)) {

            request.setAttribute("message", "Registration successful! Please log in.");
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
        } else {
            request.setAttribute("error", "Failed to register user. Please try again.");
            request.setAttribute("showSignupForm", true);
            request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
        }
    }
    
    
    private void handleError(HttpServletRequest request, HttpServletResponse response, 
                            String logMessage, Exception e, String userMessage) 
                            throws ServletException, IOException {
        logger.log(Level.SEVERE, logMessage, e);

        String detailedMessage = userMessage + " Error details: " + e.getMessage();
        request.setAttribute("error", detailedMessage);

        request.setAttribute("showTestDatabaseLink", true);
        request.setAttribute("showSignupForm", true);
        request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
    }
    
    
    private boolean validateSimpleSignupData(HttpServletRequest request, String username, String email, 
                                           String password, String confirmPassword, String role) {
        boolean isValid = true;
        
        if (username == null || username.trim().length() < 3) {
            request.setAttribute("error", "Username must be at least 3 characters.");
            isValid = false;
        }
        
        if (email == null || !email.contains("@") || !email.contains(".")) {
            request.setAttribute("error", "Please enter a valid email address.");
            isValid = false;
        }
        
        if (password == null || password.length() < 6) {
            request.setAttribute("error", "Password must be at least 6 characters.");
            isValid = false;
        }
        
        if (confirmPassword == null || !confirmPassword.equals(password)) {
            request.setAttribute("error", "Passwords do not match.");
            isValid = false;
        }
        
        if (role == null || role.trim().isEmpty()) {
            request.setAttribute("error", "Please select whether you want to join as a Mentor or Student.");
            isValid = false;
        }
        
        return isValid;
    }
}

