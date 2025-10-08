package com.mentorconnect.controllers;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mentorconnect.utils.DatabaseConnectionTest;

public class DatabaseTestServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Database Connection Test</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }");
        out.println("pre { background-color: #f5f5f5; padding: 15px; border-radius: 5px; white-space: pre-wrap; }");
        out.println("h1 { color: #333; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Database Connection Diagnostic Results</h1>");
        out.println("<p>This tool will help diagnose why you're seeing the 'Database error' message.</p>");
        
        out.println("<pre>");
        out.println(DatabaseConnectionTest.testConnection());
        out.println("</pre>");
        
        out.println("<p><a href=\"" + request.getContextPath() + "/login\">Return to Login Page</a></p>");
        out.println("</body>");
        out.println("</html>");
    }
}

