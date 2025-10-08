<%@ page isErrorPage="true" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <title>Internal Server Error</title>
    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 40px;
            line-height: 1.6;
        }
        .error-container {
            border: 1px solid #ddd;
            padding: 20px;
            border-radius: 5px;
            background-color: #f8f8f8;
        }
        .error-heading {
            color: #d9534f;
        }
        .error-details {
            margin-top: 20px;
            background-color: #f1f1f1;
            padding: 15px;
            border-radius: 4px;
        }
        .go-back {
            margin-top: 20px;
        }
    </style>
</head>
<body>
    <div class="error-container">
        <h1 class="error-heading">Internal Server Error</h1>
        <p>We're sorry, but something went wrong on our server.</p>
        
        <div class="error-details">
            <h3>Error Details</h3>
            <% if (exception != null) { %>
                <p><strong>Error Type:</strong> <%= exception.getClass().getName() %></p>
                <p><strong>Message:</strong> <%= exception.getMessage() %></p>
            <% } else { %>
                <p>No specific error details available.</p>
            <% } %>
        </div>
        
        <div class="go-back">
            <a href="<%= request.getContextPath() %>/">Return to Home Page</a>
        </div>
    </div>
</body>
</html>
