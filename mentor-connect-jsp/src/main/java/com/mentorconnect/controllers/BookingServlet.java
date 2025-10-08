package com.mentorconnect.controllers;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mentorconnect.dao.BookingDAO;
import com.mentorconnect.dao.MentorDAO;
import com.mentorconnect.models.Booking;

public class BookingServlet extends HttpServlet {
    private BookingDAO bookingDAO;
    private MentorDAO mentorDAO;

    @Override
    public void init() throws ServletException {
        bookingDAO = new BookingDAO();
        mentorDAO = new MentorDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.getRequestDispatcher("/jsp/booking.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (request.getServletPath().equals("/booking/create")) {
            Booking booking = new Booking();
            booking.setMentorId(Integer.parseInt(request.getParameter("mentorId")));
            booking.setStudentName(request.getParameter("firstName"));
            booking.setStudentEmail(request.getParameter("email"));
            booking.setStudyYear(Integer.parseInt(request.getParameter("studyYear")));
            booking.setCourse(request.getParameter("course"));
            booking.setSkill(request.getParameter("skill"));
            booking.setMeetingTime(request.getParameter("meetingTime"));
            
            boolean success = bookingDAO.createBooking(booking);
            if (success) {
                response.sendRedirect(request.getContextPath() + "/dashboard?message=bookingSuccess");
            } else {
                request.setAttribute("error", "Failed to create booking");
                request.setAttribute("booking", booking);
                request.getRequestDispatcher("/jsp/booking.jsp").forward(request, response);
            }
        }
    }
}

