<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page import="java.sql.Connection"%>
<%@ page import="java.sql.SQLException"%>
<%@ page import="java.sql.Statement"%>
<%@ page import="java.sql.ResultSet"%>
<%@ page import="java.util.logging.Level"%>
<%@ page import="java.util.logging.Logger"%>
<%@ page import="java.util.Date"%>
<%@ page import="java.text.SimpleDateFormat"%>
<%@ page import="com.mentorconnect.utils.DBUtil"%>
<%@ page import="com.mysql.cj.jdbc.AbandonedConnectionCleanupThread"%>
<%@ page import="java.lang.management.ManagementFactory"%>
<%@ page import="java.lang.management.ThreadMXBean"%>
<%@ page import="java.lang.management.ThreadInfo"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>MySQL Connection Cleanup Thread Test</title>
    <style>
        body { font-family: Arial, sans-serif; margin: 20px; }
        .success { color: green; }
        .warning { color: orange; }
        .error { color: red; }
        pre { background: #f5f5f5; padding: 10px; border-radius: 5px; overflow-x: auto; }
        .container { max-width: 800px; margin: 0 auto; }
        .test-section { margin-bottom: 20px; border: 1px solid #ddd; padding: 15px; border-radius: 5px; }
        h2 { margin-top: 0; }
    </style>
</head>
<body>
    <div class="container">
        <h1>MySQL Connection Cleanup Thread Test</h1>
          <div class="test-section">
            <h2>1. Check if AbandonedConnectionCleanupThread is running</h2>
            <% 
            try {
                boolean isAlive = AbandonedConnectionCleanupThread.isAlive();
                if (isAlive) {
                    %>
                    <div class="warning">
                        <strong>Warning:</strong> MySQL AbandonedConnectionCleanupThread is still alive. 
                        This might indicate that our prevention mechanisms are not fully effective.
                    </div>
                    <p>The thread should be disabled by:</p>
                    <ul>
                        <li>System properties set in <code>DBUtil</code> and <code>MySQLCleanupListener</code></li>
                        <li>JDBC URL parameter <code>disableAbandonedConnectionCleanup=true</code></li>
                        <li>Shutdown mechanisms in <code>MySQLCleanupListener</code></li>
                    </ul>
                    <%
                } else {
                    %>
                    <div class="success">
                        <strong>Success:</strong> MySQL AbandonedConnectionCleanupThread is not running.
                    </div>
                    <p>This confirms that our prevention mechanisms are working correctly.</p>
                    <%
                }
            } catch (Exception e) {
                %>
                <div class="error">
                    <strong>Error:</strong> Failed to check AbandonedConnectionCleanupThread status: <%= e.getMessage() %>
                </div>
                <pre><%= getStackTrace(e) %></pre>
                <%
            }
            %>
        </div>
        
        <div class="test-section">
            <h2>2. Test Database Connection</h2>
            <% 
            Connection conn = null;
            try {
                conn = DBUtil.getConnection();
                %>
                <div class="success">
                    <strong>Success:</strong> Connected to database successfully.
                </div>
                <%
            } catch (SQLException e) {
                %>
                <div class="error">
                    <strong>Error:</strong> Failed to connect to database: <%= e.getMessage() %>
                </div>
                <pre><%= getStackTrace(e) %></pre>
                <%
            } finally {
                if (conn != null) {
                    try {
                        DBUtil.commitAndClose(conn);
                        %>
                        <div class="success">
                            <strong>Success:</strong> Database connection closed properly.
                        </div>
                        <%
                    } catch (Exception e) {
                        %>
                        <div class="error">
                            <strong>Error:</strong> Failed to close database connection: <%= e.getMessage() %>
                        </div>
                        <pre><%= getStackTrace(e) %></pre>
                        <%
                    }
                }
            }
            %>
        </div>
        
        <div class="test-section">
            <h2>3. System Properties Check</h2>
            <table border="1" style="border-collapse: collapse; width: 100%;">
                <tr>
                    <th style="padding: 8px; text-align: left;">Property</th>
                    <th style="padding: 8px; text-align: left;">Value</th>
                </tr>
                <tr>
                    <td style="padding: 8px;">com.mysql.cj.disableAbandonedConnectionCleanup</td>
                    <td style="padding: 8px;"><%= System.getProperty("com.mysql.cj.disableAbandonedConnectionCleanup", "not set") %></td>
                </tr>
                <tr>
                    <td style="padding: 8px;">com.mysql.jdbc.disableAbandonedConnectionCleanup</td>
                    <td style="padding: 8px;"><%= System.getProperty("com.mysql.jdbc.disableAbandonedConnectionCleanup", "not set") %></td>
                </tr>
                <tr>
                    <td style="padding: 8px;">JDBC URL</td>
                    <td style="padding: 8px;">Check DBUtil.java for 'disableAbandonedConnectionCleanup=true'</td>
                </tr>
            </table>
        </div>
          <div class="test-section">
            <h2>4. Force MySQL Cleanup Thread Test</h2>
            <p>This test will try to manually trigger and then shut down the thread.</p>
            
            <form action="mysql-cleanup-test.jsp" method="post">
                <input type="hidden" name="action" value="force-test">
                <button type="submit">Run Force Test</button>
            </form>
            
            <% 
            if ("force-test".equals(request.getParameter("action"))) {
                %>
                <h3>Force Test Results:</h3>
                <%
                try {
                    // Check initial state
                    boolean initialState = AbandonedConnectionCleanupThread.isAlive();
                    %>
                    <p>Initial thread state: <%= initialState ? "Running" : "Not running" %></p>
                    <%
                    
                    // Try to shut it down
                    AbandonedConnectionCleanupThread.checkedShutdown();
                    %>
                    <p>Attempted checkedShutdown</p>
                    <%
                    
                    // Check final state
                    boolean finalState = AbandonedConnectionCleanupThread.isAlive();
                    %>
                    <p>Final thread state: <span class="<%= finalState ? "warning" : "success" %>">
                        <%= finalState ? "Still running" : "Successfully stopped" %>
                    </span></p>
                    <%
                } catch (Exception e) {
                    %>
                    <div class="error">
                        <strong>Error during force test:</strong> <%= e.getMessage() %>
                    </div>
                    <pre><%= getStackTrace(e) %></pre>
                    <%
                }
            }
            %>
        </div>
        
        <div class="test-section">
            <h2>5. Thread Analysis</h2>
            <p>This test will analyze all running threads in the JVM to identify any related to MySQL or connection cleanup.</p>
            
            <form action="mysql-cleanup-test.jsp" method="post">
                <input type="hidden" name="action" value="thread-analysis">
                <button type="submit">Analyze Threads</button>
            </form>
            
            <% 
            if ("thread-analysis".equals(request.getParameter("action"))) {
                %>
                <h3>Thread Analysis Results:</h3>
                <table border="1" style="border-collapse: collapse; width: 100%;">
                    <tr>
                        <th style="padding: 8px; text-align: left;">Thread ID</th>
                        <th style="padding: 8px; text-align: left;">Thread Name</th>
                        <th style="padding: 8px; text-align: left;">State</th>
                        <th style="padding: 8px; text-align: left;">Type</th>
                    </tr>
                <%
                try {
                    ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
                    long[] threadIds = threadBean.getAllThreadIds();
                    ThreadInfo[] threadInfos = threadBean.getThreadInfo(threadIds);
                    
                    int mysqlThreads = 0;
                    int cleanupThreads = 0;
                    
                    for (ThreadInfo info : threadInfos) {
                        if (info != null) {
                            String threadName = info.getThreadName();
                            String threadType = "Normal";
                            
                            if (threadName != null) {
                                if (threadName.toLowerCase().contains("mysql")) {
                                    threadType = "MySQL";
                                    mysqlThreads++;
                                } else if (threadName.toLowerCase().contains("cleanup") || 
                                           threadName.toLowerCase().contains("abandoned")) {
                                    threadType = "Cleanup";
                                    cleanupThreads++;
                                }
                            }
                            
                            String rowClass = threadType.equals("Normal") ? "" : 
                                              (threadType.equals("MySQL") ? "warning" : "error");
                            %>
                            <tr class="<%= rowClass %>">
                                <td style="padding: 8px;"><%= info.getThreadId() %></td>
                                <td style="padding: 8px;"><%= threadName != null ? threadName : "N/A" %></td>
                                <td style="padding: 8px;"><%= info.getThreadState() %></td>
                                <td style="padding: 8px;"><%= threadType %></td>
                            </tr>
                            <%
                        }
                    }
                    %>
                    </table>
                    
                    <h4>Summary:</h4>
                    <ul>
                        <li>MySQL-related threads: <span class="<%= mysqlThreads > 0 ? "warning" : "success" %>"><%= mysqlThreads %></span></li>
                        <li>Cleanup-related threads: <span class="<%= cleanupThreads > 0 ? "warning" : "success" %>"><%= cleanupThreads %></span></li>
                    </ul>
                    <%
                } catch (Exception e) {
                    %>
                    </table>
                    <div class="error">
                        <strong>Error during thread analysis:</strong> <%= e.getMessage() %>
                    </div>
                    <pre><%= getStackTrace(e) %></pre>
                    <%
                }
            }
            %>
        </div>
        
        <div class="test-section">
            <h2>6. Connection Pool Test</h2>
            <p>This test will verify the database connection pool is working properly.</p>
            
            <form action="mysql-cleanup-test.jsp" method="post">
                <input type="hidden" name="action" value="connection-pool-test">
                <label for="numConnections">Number of connections to test:</label>
                <input type="number" id="numConnections" name="numConnections" value="5" min="1" max="20">
                <button type="submit">Test Connection Pool</button>
            </form>
            
            <% 
            if ("connection-pool-test".equals(request.getParameter("action"))) {
                int numConnections = 5; // Default
                try {
                    numConnections = Integer.parseInt(request.getParameter("numConnections"));
                } catch (Exception e) {
                    // Use default if parameter is missing or invalid
                }
                
                %>
                <h3>Connection Pool Test Results:</h3>
                <p>Testing <%= numConnections %> simultaneous connections</p>
                <table border="1" style="border-collapse: collapse; width: 100%;">
                    <tr>
                        <th style="padding: 8px; text-align: left;">Connection #</th>
                        <th style="padding: 8px; text-align: left;">Connection Object</th>
                        <th style="padding: 8px; text-align: left;">Status</th>
                        <th style="padding: 8px; text-align: left;">Query Result</th>
                    </tr>
                <%
                Connection[] connections = new Connection[numConnections];
                long startTime = System.currentTimeMillis();
                
                try {
                    // Open multiple connections
                    for (int i = 0; i < numConnections; i++) {
                        try {
                            connections[i] = DBUtil.getConnection();
                            String connObj = connections[i].toString();
                            boolean valid = connections[i].isValid(5);
                            
                            // Run a simple query to verify connection works
                            Statement stmt = null;
                            ResultSet rs = null;
                            String queryResult = "N/A";
                            
                            try {
                                stmt = connections[i].createStatement();
                                rs = stmt.executeQuery("SELECT 'Connection is working' AS result");
                                if (rs.next()) {
                                    queryResult = rs.getString("result");
                                }
                            } finally {
                                if (rs != null) try { rs.close(); } catch (SQLException e) {}
                                if (stmt != null) try { stmt.close(); } catch (SQLException e) {}
                            }
                            %>
                            <tr>
                                <td style="padding: 8px;"><%= i + 1 %></td>
                                <td style="padding: 8px;"><%= connObj %></td>
                                <td style="padding: 8px;"><span class="<%= valid ? "success" : "error" %>">
                                    <%= valid ? "Valid" : "Invalid" %>
                                </span></td>
                                <td style="padding: 8px;"><%= queryResult %></td>
                            </tr>
                            <%
                        } catch (SQLException e) {
                            %>
                            <tr>
                                <td style="padding: 8px;"><%= i + 1 %></td>
                                <td style="padding: 8px;">N/A</td>
                                <td style="padding: 8px;"><span class="error">Error</span></td>
                                <td style="padding: 8px;"><%= e.getMessage() %></td>
                            </tr>
                            <%
                        }
                    }
                } finally {
                    // Close all connections
                    for (int i = 0; i < numConnections; i++) {
                        if (connections[i] != null) {
                            try {
                                DBUtil.commitAndClose(connections[i]);
                            } catch (SQLException e) {
                                // Ignore, we're just cleaning up
                            }
                        }
                    }
                }
                
                long endTime = System.currentTimeMillis();
                long duration = endTime - startTime;
                %>
                </table>
                
                <h4>Performance:</h4>
                <ul>
                    <li>Total time: <%= duration %> ms</li>
                    <li>Average time per connection: <%= duration / numConnections %> ms</li>
                </ul>
                
                <div class="success">
                    <strong>Connection pool test completed.</strong> All connections have been closed.
                </div>
                <%
            }
            %>
        </div>
        
        <div class="test-section">
            <h2>7. System Information</h2>
            <p>Basic system and environment information that may be relevant to the MySQL memory leak issue.</p>
            
            <table border="1" style="border-collapse: collapse; width: 100%;">
                <tr>
                    <th style="padding: 8px; text-align: left;">Property</th>
                    <th style="padding: 8px; text-align: left;">Value</th>
                </tr>
                <tr>
                    <td style="padding: 8px;">Java Version</td>
                    <td style="padding: 8px;"><%= System.getProperty("java.version") %></td>
                </tr>
                <tr>
                    <td style="padding: 8px;">JVM Vendor</td>
                    <td style="padding: 8px;"><%= System.getProperty("java.vm.vendor") %></td>
                </tr>
                <tr>
                    <td style="padding: 8px;">Operating System</td>
                    <td style="padding: 8px;"><%= System.getProperty("os.name") + " " + System.getProperty("os.version") %></td>
                </tr>
                <tr>
                    <td style="padding: 8px;">Server Info</td>
                    <td style="padding: 8px;"><%= application.getServerInfo() %></td>
                </tr>
                <tr>
                    <td style="padding: 8px;">Current Date/Time</td>
                    <td style="padding: 8px;"><%= new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()) %></td>
                </tr>
                <tr>
                    <td style="padding: 8px;">JVM Uptime</td>
                    <td style="padding: 8px;"><%= formatDuration(ManagementFactory.getRuntimeMXBean().getUptime()) %></td>
                </tr>
                <tr>
                    <td style="padding: 8px;">Total Memory</td>
                    <td style="padding: 8px;"><%= Runtime.getRuntime().totalMemory() / (1024*1024) %> MB</td>
                </tr>
                <tr>
                    <td style="padding: 8px;">Free Memory</td>
                    <td style="padding: 8px;"><%= Runtime.getRuntime().freeMemory() / (1024*1024) %> MB</td>
                </tr>
                <tr>
                    <td style="padding: 8px;">Max Memory</td>
                    <td style="padding: 8px;"><%= Runtime.getRuntime().maxMemory() / (1024*1024) %> MB</td>
                </tr>
            </table>
        </div>
    </div>
    
    <div class="container" style="margin-top: 20px; text-align: center;">
        <p>
            <a href="mysql-cleanup-test.jsp" style="margin-right: 15px;">Refresh Page</a>
            <a href="<%= request.getContextPath() %>/">Return to Home</a>
        </p>
        <p style="font-size: 0.8em; color: #666;">
            MySQL Cleanup Thread Test - Last updated: 2025-05-13
        </p>
    </div>
</body>
</html>

<%!
// Helper function to get stack trace as a string
private String getStackTrace(Throwable t) {
    java.io.StringWriter sw = new java.io.StringWriter();
    java.io.PrintWriter pw = new java.io.PrintWriter(sw);
    t.printStackTrace(pw);
    return sw.toString();
}

// Helper function to format duration in ms to a readable string
private String formatDuration(long millis) {
    long seconds = millis / 1000;
    long minutes = seconds / 60;
    long hours = minutes / 60;
    long days = hours / 24;
    
    return String.format("%d days, %d hours, %d minutes, %d seconds", 
                         days, hours % 24, minutes % 60, seconds % 60);
}
%>

<%!
// Helper function to get stack trace as a string
private String getStackTrace(Throwable t) {
    java.io.StringWriter sw = new java.io.StringWriter();
    java.io.PrintWriter pw = new java.io.PrintWriter(sw);
    t.printStackTrace(pw);
    return sw.toString();
}
%>


