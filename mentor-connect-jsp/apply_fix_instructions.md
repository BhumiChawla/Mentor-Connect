# Instructions to Apply MySQL Memory Leak Fix

## Overview
This document provides step-by-step instructions to apply the MySQL memory leak fix to the mentor-connect-jsp web application. 
The fix addresses the issue where the MySQL JDBC driver's `AbandonedConnectionCleanupThread` was causing a memory leak
that manifested as `NoSuchFieldException: cleanupThread` errors.

## Step 1: Apply Code Changes

The necessary code changes have already been applied to:
- Removed reflection-based access in `MySQLCleanupListener.java`
- Updated imports to remove unused references
- Improved documentation

## Step 2: Restart the Application

1. In Eclipse, right-click on the project and select **Refresh** (or press F5)
2. Go to the **Servers** view
   - If not visible, go to Window → Show View → Servers
3. Right-click on the Tomcat server and select **Stop**
4. Wait for the server to stop completely
5. Right-click on the Tomcat server and select **Clean...**
6. Right-click on the Tomcat server and select **Start**

## Step 3: Verify the Fix

1. Once the server has started, open a browser and navigate to:
   http://localhost:8080/mentor-connect-jsp/mysql-cleanup-test.jsp

2. Check the test results:
   - Verify that "MySQL AbandonedConnectionCleanupThread is not running" appears with a green success message
   - Ensure database connections work properly
   - Confirm system properties are set correctly

3. Click the "Run Force Test" button to verify the thread management functionality

## Step 4: Monitor for Issues

1. Monitor the application logs for any MySQL-related errors
2. Check for memory usage in the Eclipse Memory Analyzer or through Tomcat/JVM monitoring
3. Verify that redeployments and restarts work correctly without memory leaks

## Troubleshooting

If you encounter issues after applying the fix:

1. Check Tomcat logs for any exceptions related to MySQL or thread management
2. Verify the MySQL driver version is compatible (currently using 8.0.27/28)
3. Ensure that the application is correctly configured in Eclipse:
   - Right-click on the project → Properties → Deployment Assembly
   - Confirm that all required dependencies are included

## Additional Resources

- Review `mysql_leak_fix_summary.md` for detailed information about the fix
- Consult the `fix_summary.md` for all changes made to address the issue
- See the test page at `mysql-cleanup-test.jsp` for diagnostic capabilities
