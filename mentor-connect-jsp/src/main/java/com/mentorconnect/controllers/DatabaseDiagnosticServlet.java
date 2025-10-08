package com.mentorconnect.controllers;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.mentorconnect.utils.DBUtil;


@WebServlet("/admin/db-diagnostic")
public class DatabaseDiagnosticServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(DatabaseDiagnosticServlet.class.getName());
    
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        out.println("<html><head><title>Database Diagnostic Results</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
        out.println("h1 { color: #333; }");
        out.println(".success { color: green; }");
        out.println(".error { color: red; }");
        out.println("table { border-collapse: collapse; margin-top: 20px; }");
        out.println("table, th, td { border: 1px solid #ddd; }");
        out.println("th, td { padding: 10px; text-align: left; }");
        out.println("th { background-color: #f2f2f2; }");
        out.println("</style></head><body>");
        
        out.println("<h1>Database Diagnostic Results</h1>");
        
        Connection conn = null;
        try {

            conn = DBUtil.getConnection();
            out.println("<p class='success'>✓ Successfully connected to database</p>");

            DatabaseMetaData metaData = conn.getMetaData();
            out.println("<p>Database: " + metaData.getDatabaseProductName() + " " + 
                      metaData.getDatabaseProductVersion() + "</p>");
            out.println("<p>Driver: " + metaData.getDriverName() + " " + 
                      metaData.getDriverVersion() + "</p>");
            out.println("<p>Auto-commit mode: " + conn.getAutoCommit() + "</p>");

            ResultSet tables = metaData.getTables(null, null, "mentor_data", null);
            if (tables.next()) {
                out.println("<p class='success'>✓ mentor_data table exists</p>");

                ResultSet columns = metaData.getColumns(null, null, "mentor_data", null);
                out.println("<h2>mentor_data Table Structure</h2>");
                out.println("<table><tr><th>Column</th><th>Type</th><th>Size</th><th>Nullable</th></tr>");
                
                while (columns.next()) {
                    out.println("<tr>");
                    out.println("<td>" + columns.getString("COLUMN_NAME") + "</td>");
                    out.println("<td>" + columns.getString("TYPE_NAME") + "</td>");
                    out.println("<td>" + columns.getInt("COLUMN_SIZE") + "</td>");
                    out.println("<td>" + (columns.getInt("NULLABLE") == 1 ? "Yes" : "No") + "</td>");
                    out.println("</tr>");
                }
                out.println("</table>");

                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM mentor_data LIMIT 10");
                ResultSet rs = stmt.executeQuery();
                
                ResultSetMetaData rsMetaData = rs.getMetaData();
                int columnCount = rsMetaData.getColumnCount();
                
                out.println("<h2>Sample Data (First 10 rows)</h2>");
                if (!rs.isBeforeFirst()) {
                    out.println("<p>No data found in mentor_data table</p>");
                } else {
                    out.println("<table><tr>");

                    for (int i = 1; i <= columnCount; i++) {
                        out.println("<th>" + rsMetaData.getColumnName(i) + "</th>");
                    }
                    out.println("</tr>");

                    while (rs.next()) {
                        out.println("<tr>");
                        for (int i = 1; i <= columnCount; i++) {
                            out.println("<td>" + rs.getString(i) + "</td>");
                        }
                        out.println("</tr>");
                    }
                    out.println("</table>");
                }
                
                rs.close();
                stmt.close();
            } else {
                out.println("<p class='error'>✗ ERROR: mentor_data table does not exist!</p>");

                out.println("<h2>SQL to Create mentor_data Table</h2>");
                out.println("<pre>");
                out.println("CREATE TABLE mentor_data (");
                out.println("  id INT AUTO_INCREMENT PRIMARY KEY,");
                out.println("  user_id INT NOT NULL,");
                out.println("  name VARCHAR(100) NOT NULL,");
                out.println("  email VARCHAR(100) NOT NULL,");
                out.println("  profile_image VARCHAR(255),");
                out.println("  expertise VARCHAR(255),");
                out.println("  bio TEXT,");
                out.println("  years_experience INT,");
                out.println("  education VARCHAR(255),");
                out.println("  status VARCHAR(20) NOT NULL DEFAULT 'PENDING',");
                out.println("  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,");
                out.println("  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,");
                out.println("  FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE");
                out.println(");");
                out.println("</pre>");
            }

            out.println("<h2>Run SQL Query</h2>");
            out.println("<form method='post'>");
            out.println("  <textarea name='sql' rows='5' cols='80' placeholder='Enter SQL query here...'></textarea><br>");
            out.println("  <input type='submit' value='Execute'>");
            out.println("</form>");
            
        } catch (SQLException e) {
            out.println("<p class='error'>Database connection error: " + e.getMessage() + "</p>");
            logger.log(Level.SEVERE, "Database diagnostic error", e);

            out.println("<h2>Error Details</h2>");
            out.println("<pre>");
            e.printStackTrace(out);
            out.println("</pre>");
        } finally {
            if (conn != null) {
                try {
                    conn.rollback(); // Don't commit anything from this diagnostic
                    DBUtil.closeQuietly(conn);
                } catch (SQLException e) {
                    logger.log(Level.WARNING, "Error during connection cleanup", e);
                }
            }
        }
        
        out.println("</body></html>");
    }
    
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String sql = request.getParameter("sql");
        
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        
        out.println("<html><head><title>SQL Query Results</title>");
        out.println("<style>");
        out.println("body { font-family: Arial, sans-serif; margin: 20px; }");
        out.println("h1 { color: #333; }");
        out.println(".success { color: green; }");
        out.println(".error { color: red; }");
        out.println("table { border-collapse: collapse; margin-top: 20px; }");
        out.println("table, th, td { border: 1px solid #ddd; }");
        out.println("th, td { padding: 10px; text-align: left; }");
        out.println("th { background-color: #f2f2f2; }");
        out.println("</style></head><body>");
        
        out.println("<h1>SQL Query Results</h1>");
        out.println("<p>Executed: <code>" + sql + "</code></p>");
        
        Connection conn = null;
        try {
            conn = DBUtil.getConnection();
            
            boolean isQuery = sql.trim().toLowerCase().startsWith("select");
            
            if (isQuery) {

                PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery();
                
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                out.println("<table><tr>");

                for (int i = 1; i <= columnCount; i++) {
                    out.println("<th>" + metaData.getColumnName(i) + "</th>");
                }
                out.println("</tr>");

                int rowCount = 0;
                while (rs.next()) {
                    rowCount++;
                    out.println("<tr>");
                    for (int i = 1; i <= columnCount; i++) {
                        out.println("<td>" + rs.getString(i) + "</td>");
                    }
                    out.println("</tr>");
                }
                out.println("</table>");
                
                out.println("<p>" + rowCount + " rows returned</p>");
                
                rs.close();
                stmt.close();
            } else {

                PreparedStatement stmt = conn.prepareStatement(sql);
                int rowsAffected = stmt.executeUpdate();
                
                out.println("<p class='success'>" + rowsAffected + " rows affected</p>");
                
                stmt.close();
            }
            
        } catch (SQLException e) {
            out.println("<p class='error'>SQL Error: " + e.getMessage() + "</p>");
            logger.log(Level.SEVERE, "SQL execution error", e);
        } finally {
            if (conn != null) {
                try {
                    conn.rollback(); // Don't commit anything from this diagnostic
                    DBUtil.closeQuietly(conn);
                } catch (SQLException e) {
                    logger.log(Level.WARNING, "Error during connection cleanup", e);
                }
            }
        }
        
        out.println("<p><a href='db-diagnostic'>Back to Diagnostics</a></p>");
        out.println("</body></html>");
    }
}


