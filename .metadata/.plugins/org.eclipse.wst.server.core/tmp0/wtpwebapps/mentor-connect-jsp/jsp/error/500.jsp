<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Server Error - Mentor Connect</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <style>
        .error-container {
            text-align: center;
            padding: 100px 20px;
            max-width: 600px;
            margin: 0 auto;
        }
        .error-container h1 {
            font-size: 72px;
            color: #2c3e50;
            margin-bottom: 20px;
        }
        .error-details {
            color: #e74c3c;
            margin-bottom: 30px;
        }
        .error-actions {
            margin-top: 30px;
        }
        .button {
            display: inline-block;
            padding: 10px 20px;
            background-color: #007bff;
            color: white;
            text-decoration: none;
            border-radius: 4px;
            margin: 0 10px;
        }
        .button.secondary {
            background-color: #6c757d;
        }
        .admin-error-details {
            margin-top: 50px;
            border-top: 1px solid #ddd;
            padding-top: 20px;
            text-align: left;
            max-width: 800px;
            margin-left: auto;
            margin-right: auto;
        }
    </style>
</head>
<body>
    <div class="error-container">
        <h1>Server Error</h1>
        <p>We apologize, but something went wrong on our end.</p>
        
        <% if (exception != null && exception.getMessage() != null) { %>
            <% 
                String errorMessage = exception.getMessage();
                if (errorMessage.contains("Communications link failure") || 
                    errorMessage.contains("Connection refused")) {
            %>
                <p class="error-details">Unable to connect to the database. Please try again later.</p>
            <% } else if (errorMessage.contains("Access denied")) { %>
                <p class="error-details">Database authentication error. Please contact support.</p>
            <% } else { %>
                <p class="error-details">An unexpected error occurred. Our team has been notified.</p>
            <% } %>
        <% } %>
        
        <div class="error-actions">
            <a href="${pageContext.request.contextPath}/" class="button">Return to Home</a>
            <a href="javascript:history.back()" class="button secondary">Go Back</a>
        </div>
    </div>
    
    <% if (request.getRemoteUser() != null && request.isUserInRole("ADMIN")) { %>
        <div class="admin-error-details">
            <h3>Technical Details (Admin Only):</h3>
            <pre>
                <% if (exception != null) { %>
                    <%= exception.getClass().getName() %>: <%= exception.getMessage() %>
                <% } %>
            </pre>
        </div>
    <% } %>
</body>
</html>

