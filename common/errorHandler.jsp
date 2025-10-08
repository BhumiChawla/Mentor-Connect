<%@ page isErrorPage="false" %>
<%@ page import="java.io.StringWriter, java.io.PrintWriter, java.util.logging.Logger, java.util.logging.Level" %>
<%!
    // Logger for error handling
    private static final Logger logger = Logger.getLogger("ErrorHandler");
%>
<%
    // Method to log exceptions
    public void logException(Throwable t) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        t.printStackTrace(pw);
        logger.log(Level.SEVERE, "An error occurred: " + sw.toString());
    }
%>
