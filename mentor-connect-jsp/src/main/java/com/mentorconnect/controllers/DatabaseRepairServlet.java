package com.mentorconnect.controllers;

import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mentorconnect.utils.DatabaseRepairTool;


public class DatabaseRepairServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Database Repair Tool</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 40px; line-height: 1.6; }");
        out.println("pre { background-color: #f5f5f5; padding: 15px; border-radius: 5px; white-space: pre-wrap; }");
        out.println("h1 { color: #333; }");
        out.println(".btn { display: inline-block; background: #4CAF50; color: white; padding: 10px 15px; text-decoration: none; border-radius: 4px; margin-top: 20px; }");
        out.println(".btn:hover { background: #45a049; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h1>Database Repair Tool</h1>");
        out.println("<p>This tool will fix the 'Unknown column' error by adding missing columns to your users table.</p>");
        
        if ("repair".equals(request.getParameter("action"))) {
            out.println("<h2>Repair Results:</h2>");
            out.println("<pre>");
            out.println(DatabaseRepairTool.repairUsersTable());
            out.println("</pre>");
            out.println("<p>Repair process completed. You should now be able to sign up without the 'Unknown column' error.</p>");
        } else {
            out.println("<p>Click the button below to fix the 'Unknown column first_name' error:</p>");
            out.println("<a href=\"?action=repair\" class=\"btn\">Run Database Repair Tool</a>");
        }
        
        out.println("<p><a href=\"" + request.getContextPath() + "/login\">Return to Login Page</a></p>");
        out.println("</body>");
        out.println("</html>");
    }
}

