package com.mentorconnect.controllers;

import java.io.IOException;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.sql.DataSource;

import com.mentorconnect.utils.DBUtil;

public class TestJndiServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(TestJndiServlet.class.getName());
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        
        try (var out = response.getWriter()) {
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Database Connection Test</title>");
            out.println("<style>");
            out.println("body { font-family: Arial, sans-serif; margin: 40px; }");
            out.println(".success { color: green; }");
            out.println(".error { color: red; }");
            out.println(".section { margin-bottom: 20px; padding: 15px; border: 1px solid #ddd; }");
            out.println("h2 { color: #333; }");
            out.println("</style>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Database Connection Test</h1>");

            out.println("<div class='section'>");
            out.println("<h2>Test 1: Direct Connection with DBUtil</h2>");
            try (Connection conn = DBUtil.getConnection()) {
                if (conn != null) {
                    out.println("<p class='success'>SUCCESS: Direct connection established successfully!</p>");

                    try (Statement stmt = conn.createStatement();
                         ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                        if (rs.next()) {
                            out.println("<p>User count: " + rs.getInt(1) + "</p>");
                        }
                    }
                }
            } catch (SQLException e) {
                out.println("<p class='error'>ERROR: Failed to establish direct connection.</p>");
                out.println("<p class='error'>" + e.getMessage() + "</p>");
                logger.log(Level.SEVERE, "Direct connection test failed", e);
            }
            out.println("</div>");

            out.println("<div class='section'>");
            out.println("<h2>Test 2: JNDI Connection</h2>");
            try {
                Context initContext = new InitialContext();
                Context envContext = (Context) initContext.lookup("java:comp/env");
                DataSource ds = (DataSource) envContext.lookup("jdbc/MentorConnectDB");
                
                try (Connection conn = ds.getConnection()) {
                    if (conn != null) {
                        out.println("<p class='success'>SUCCESS: JNDI connection established successfully!</p>");

                        try (Statement stmt = conn.createStatement();
                             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users")) {
                            if (rs.next()) {
                                out.println("<p>User count: " + rs.getInt(1) + "</p>");
                            }
                        }
                    }
                }
            } catch (NamingException | SQLException e) {
                out.println("<p class='error'>ERROR: Failed to establish JNDI connection.</p>");
                out.println("<p class='error'>" + e.getMessage() + "</p>");
                logger.log(Level.SEVERE, "JNDI connection test failed", e);
            }
            out.println("</div>");
            
            out.println("<p><a href='" + request.getContextPath() + "/home'>Back to Home</a></p>");
            out.println("</body>");
            out.println("</html>");
        }
    }
}

