<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.*" %>
<%@ page import="com.mentorconnect.utils.DBUtil" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Database Diagnostics</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        h1 { color: #333; }
        table { border-collapse: collapse; width: 100%; margin-top: 20px; }
        th, td { padding: 8px; text-align: left; border-bottom: 1px solid #ddd; }
        th { background-color: #f2f2f2; }
        .success { color: green; }
        .error { color: red; }
        .container { max-width: 1200px; margin: 0 auto; }
    </style>
</head>
<body>
    <div class="container">
        <h1>Mentor Connect Database Diagnostics</h1>
        
        <h2>Database Connection Test</h2>
        <%
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            if(conn != null && !conn.isClosed()) {
                out.println("<p class='success'>✓ Successfully connected to database</p>");
                
                // Get database metadata
                DatabaseMetaData metaData = conn.getMetaData();
                out.println("<p>Database: " + metaData.getDatabaseProductName() + " " + 
                          metaData.getDatabaseProductVersion() + "</p>");
            }
        } catch(Exception e) {
            out.println("<p class='error'>× Database connection failed: " + e.getMessage() + "</p>");
        }
        %>
        
        <h2>Mentor Data Table Structure</h2>
        <%
        try {
            if(conn != null && !conn.isClosed()) {
                DatabaseMetaData dbMetaData = conn.getMetaData();
                ResultSet columns = dbMetaData.getColumns(null, null, "mentor_data", null);
                
                out.println("<table>");
                out.println("<tr><th>Column Name</th><th>Type</th><th>Size</th><th>Nullable</th></tr>");
                
                while(columns.next()) {
                    out.println("<tr>");
                    out.println("<td>" + columns.getString("COLUMN_NAME") + "</td>");
                    out.println("<td>" + columns.getString("TYPE_NAME") + "</td>");
                    out.println("<td>" + columns.getInt("COLUMN_SIZE") + "</td>");
                    out.println("<td>" + (columns.getInt("NULLABLE") == 1 ? "Yes" : "No") + "</td>");
                    out.println("</tr>");
                }
                out.println("</table>");
            }
        } catch(Exception e) {
            out.println("<p class='error'>× Error retrieving table structure: " + e.getMessage() + "</p>");
        }
        %>
        
        <h2>Mentor Data Records</h2>
        <%
        try {
            if(conn != null && !conn.isClosed()) {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM mentor_data ORDER BY created_at DESC");
                ResultSetMetaData rsMetaData = rs.getMetaData();
                int columnCount = rsMetaData.getColumnCount();
                
                out.println("<table>");
                
                // Table header
                out.println("<tr>");
                for (int i = 1; i <= columnCount; i++) {
                    out.println("<th>" + rsMetaData.getColumnName(i) + "</th>");
                }
                out.println("</tr>");
                
                // Table data
                int rowCount = 0;
                while(rs.next()) {
                    rowCount++;
                    out.println("<tr>");
                    for (int i = 1; i <= columnCount; i++) {
                        out.println("<td>" + rs.getString(i) + "</td>");
                    }
                    out.println("</tr>");
                }
                
                if (rowCount == 0) {
                    out.println("<tr><td colspan='" + columnCount + "'>No records found</td></tr>");
                }
                
                out.println("</table>");
                
                out.println("<p>Total records: " + rowCount + "</p>");
            }
        } catch(Exception e) {
            out.println("<p class='error'>× Error retrieving mentor data: " + e.getMessage() + "</p>");
        } finally {
            try {
                if(conn != null) {
                    conn.close();
                }
            } catch(Exception e) {
                // Ignore
            }
        }
        %>
        
        <h2>SQL Commands to Check Data in MySQL</h2>
        <pre>
-- Connect to your database
USE mentorconnect;

-- View all tables
SHOW TABLES;

-- Check mentor_data structure
DESCRIBE mentor_data;

-- View all mentor data records
SELECT * FROM mentor_data;
        </pre>
    </div>
</body>
</html>


