package com.mentorconnect.controllers;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.mentorconnect.models.User;


@WebServlet("/db-diagnostic")
public class DBDiagnosticServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession();
        User currentUser = (User) session.getAttribute("user");
        
        if (currentUser != null && "ADMIN".equals(currentUser.getRole())) {

            request.getRequestDispatcher("/jsp/db-diagnostic.jsp").forward(request, response);
        } else {

            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}


