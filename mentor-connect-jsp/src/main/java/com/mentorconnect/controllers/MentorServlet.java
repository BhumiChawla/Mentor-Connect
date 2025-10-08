package com.mentorconnect.controllers;

import java.io.IOException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

import com.mentorconnect.dao.MentorDAO;
import com.mentorconnect.dao.MentorDataDAO;
import com.mentorconnect.models.Mentor;
import com.mentorconnect.models.MentorData;
import com.mentorconnect.models.User;

@javax.servlet.annotation.MultipartConfig(
    fileSizeThreshold = 1024 * 1024, // 1 MB
    maxFileSize = 1024 * 1024 * 10,  // 10 MB
    maxRequestSize = 1024 * 1024 * 50 // 50 MB
)
public class MentorServlet extends HttpServlet {
    private MentorDAO mentorDAO;
    private MentorDataDAO mentorDataDAO;
    private static final Logger logger = Logger.getLogger(MentorServlet.class.getName());

    @Override
    public void init() throws ServletException {
        mentorDAO = new MentorDAO();
        mentorDataDAO = new MentorDataDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        
        if ("/mentors".equals(path)) {

            List<MentorData> mentorDataList = mentorDataDAO.getAllApprovedMentors();
            request.setAttribute("mentors", mentorDataList);
            request.getRequestDispatcher("/jsp/mentors.jsp").forward(request, response);
        } else if ("/mentor/enroll".equals(path)) {
            request.getRequestDispatcher("/jsp/mentor-enroll.jsp").forward(request, response);
        } else {
            response.getWriter().println("Mentor Servlet is working");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getServletPath();
        
        if ("/mentor/enroll".equals(path)) {
            try {
                logger.info("Processing mentor enrollment form submission");

                String name = request.getParameter("mentorName");
                String email = request.getParameter("mentorEmail");
                String expertise = request.getParameter("expertise");
                int yearsExperience = 0;
                
                try {
                    String yearsStr = request.getParameter("yearsExperience");
                    if (yearsStr != null && !yearsStr.isEmpty()) {
                        yearsExperience = Integer.parseInt(yearsStr);
                    }
                } catch (NumberFormatException e) {
                    logger.log(Level.WARNING, "Invalid years of experience value {0}", request.getParameter("yearsExperience"));
                }
                
                String education = request.getParameter("education");
                
                logger.log(Level.INFO, "Enrollment data: name={0}, email={1}, expertise={2}", new Object[]{name, email, expertise});

                HttpSession session = request.getSession();
                User currentUser = (User) session.getAttribute("user");
                
                if (currentUser == null) {
                    request.setAttribute("error", "User session expired. Please log in again.");
                    request.getRequestDispatcher("/jsp/login.jsp").forward(request, response);
                    return;
                }

                String imageFileName = "default-mentor-image.jpg"; // Default image
                try {
                    Part filePart = request.getPart("mentorImage");
                    if (filePart != null && filePart.getSize() > 0) {
                        imageFileName = System.currentTimeMillis() + "_" + filePart.getSubmittedFileName();
                        
                        String uploadDir = request.getServletContext().getRealPath("/resources/Images/");
                        String filePath = uploadDir + imageFileName;

                        filePart.write(filePath);
                        logger.log(Level.INFO, "File uploaded to: {0}", filePath);
                    }
                } catch (IOException | ServletException e) {
                    logger.log(Level.WARNING, "Failed to process file upload, using default image", e);
                }

                MentorData mentorData = new MentorData(currentUser.getId(), name, email, imageFileName, expertise);
                mentorData.setYearsExperience(yearsExperience);
                mentorData.setEducation(education);
                mentorData.setStatus("APPROVED");

                boolean success = mentorDataDAO.saveMentorData(mentorData);
                logger.log(Level.INFO, "MentorData save result: {0}", success ? "SUCCESS" : "FAILED");

                Mentor mentor = new Mentor();
                mentor.setName(name);
                mentor.setEmail(email);
                mentor.setImageUrl(imageFileName);
                
                if (expertise != null && !expertise.isEmpty()) {
                    mentor.setSkills(expertise.split(","));
                } else {
                    mentor.setSkills(new String[]{"General Mentoring"});
                }
                
                boolean mentorSuccess = mentorDAO.enrollMentor(mentor);
                logger.log(Level.INFO, "Original Mentor table save result: {0}", mentorSuccess ? "SUCCESS" : "FAILED");
                
                if (success) {

                    currentUser.setRole("mentor");
                    session.setAttribute("user", currentUser);

                    logger.info("Enrollment successful, redirecting to mentor dashboard");
                    request.setAttribute("success", "You have successfully enrolled as a mentor!");
                    response.sendRedirect(request.getContextPath() + "/dashboard");
                } else {

                    logger.warning("Failed to enroll mentor, returning to form with error message");
                    request.setAttribute("error", "Failed to enroll as mentor. Please try again.");
                    request.getRequestDispatcher("/jsp/mentor-enroll.jsp").forward(request, response);
                }
            } catch (SecurityException | IOException | ServletException e) {
                logger.log(Level.SEVERE, "Error processing mentor enrollment", e);
                request.setAttribute("error", "An unexpected error occurred while processing your enrollment. Please try again.");
                request.getRequestDispatcher("/jsp/mentor-enroll.jsp").forward(request, response);
            }
        }
    }
}


