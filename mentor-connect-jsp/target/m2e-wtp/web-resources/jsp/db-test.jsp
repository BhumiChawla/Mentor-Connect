<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*" %>
<%@ page import="javax.naming.*" %>
<%@ page import="javax.sql.*" %>
<%@ page import="java.io.*" %>
<!DOCTYPE html>
<html>
<head>
    <title>Database Test</title>
</head>
<body>
    <h2>Database Connection Test</h2>
    <div style="white-space: pre-wrap; font-family: monospace;">
    <%    try {
        out.println("Step 1: Getting Initial Context...");
        Context initContext = new InitialContext();
        out.println("Step 2: Looking up java:comp/env...");
        Context envContext = (Context) initContext.lookup("java:comp/env");
        out.println("Step 3: Looking up jdbc/MentorConnectDB...");
        DataSource ds = (DataSource) envContext.lookup("jdbc/MentorConnectDB");
        
        try (Connection conn = ds.getConnection()) {
            out.println("<p style='color: green;'>Successfully connected to the database!</p>");
            
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SHOW TABLES")) {
                out.println("<h3>Tables in database:</h3>");
                out.println("<ul>");
                while (rs.next()) {
                    out.println("<li>" + rs.getString(1) + "</li>");
                }
                out.println("</ul>");
            }
        }    } catch (Exception e) {
        out.println("\nError occurred: " + e.getMessage());
        out.println("\nStack trace:");
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        out.println(sw.toString());
        
        if (e instanceof NamingException) {
            out.println("\nNaming Exception Details:");
            NamingException ne = (NamingException) e;
            out.println("Remaining Name: " + ne.getRemainingName());
            out.println("Resolved Name: " + ne.getResolvedName());
        }
    }
    %>
    </div>
</body>
</html>


