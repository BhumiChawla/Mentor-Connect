<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sign Up - Mentor Connect</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/login.css">
    <style>
        .form-field {
            margin-bottom: 15px;
        }
        .error-message {
            color: #f44336;
            font-size: 0.8rem;
            margin-top: 3px;
        }
        .input-group {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 15px;
        }
        .select-wrapper {
            position: relative;
            display: block;
            width: 100%;
            margin-bottom: 15px;
        }
        select {
            appearance: none;
            width: 100%;
            padding: 10px;
            border: 1px solid #ccc;
            border-radius: 4px;
            background-color: white;
            cursor: pointer;
        }
        .select-wrapper::after {
            content: "▼";
            font-size: 0.8em;
            position: absolute;
            right: 10px;
            top: 50%;
            transform: translateY(-50%);
            pointer-events: none;
        }
        .success-message {
            color: #4CAF50;
            padding: 10px;
            margin-bottom: 15px;
            background-color: #e8f5e9;
            border-radius: 4px;
        }
    </style>
</head>
<body>
    <jsp:include page="components/header.jsp" />

    <div class="auth-container">
        <div class="auth-form signup-form">
            <h2>Create Your Account</h2>
            
            <c:if test="${not empty error}">
                <div class="error-message">${error}</div>
            </c:if>
            
            <c:if test="${not empty message}">
                <div class="success-message">${message}</div>
            </c:if>
            
            <form action="${pageContext.request.contextPath}/signup" method="post">
                <div class="input-group">
                    <div class="form-field">
                        <label for="firstName">First Name</label>
                        <input type="text" id="firstName" name="firstName" value="${firstName}" required>
                        <c:if test="${not empty firstNameError}">
                            <div class="error-message">${firstNameError}</div>
                        </c:if>
                    </div>
                    
                    <div class="form-field">
                        <label for="lastName">Last Name</label>
                        <input type="text" id="lastName" name="lastName" value="${lastName}" required>
                        <c:if test="${not empty lastNameError}">
                            <div class="error-message">${lastNameError}</div>
                        </c:if>
                    </div>
                </div>
                
                <div class="form-field">
                    <label for="username">Username</label>
                    <input type="text" id="username" name="username" value="${username}" required>
                    <c:if test="${not empty usernameError}">
                        <div class="error-message">${usernameError}</div>
                    </c:if>
                </div>
                
                <div class="form-field">
                    <label for="email">Email</label>
                    <input type="email" id="email" name="email" value="${email}" required>
                    <c:if test="${not empty emailError}">
                        <div class="error-message">${emailError}</div>
                    </c:if>
                </div>
                
                <div class="form-field">
                    <label for="phone">Phone Number (Optional)</label>
                    <input type="tel" id="phone" name="phone" value="${phone}">
                </div>
                
                <div class="form-field">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" required>
                    <c:if test="${not empty passwordError}">
                        <div class="error-message">${passwordError}</div>
                    </c:if>
                </div>
                
                <div class="form-field">
                    <label for="confirmPassword">Confirm Password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" required>
                    <c:if test="${not empty confirmPasswordError}">
                        <div class="error-message">${confirmPasswordError}</div>
                    </c:if>
                </div>
                
                <div class="form-field">
                    <label for="role">I want to join as</label>
                    <div class="select-wrapper">
                        <select id="role" name="role" required>
                            <option value="">Select Role</option>
                            <option value="STUDENT" ${role eq 'STUDENT' ? 'selected' : ''}>Student</option>
                            <option value="MENTOR" ${role eq 'MENTOR' ? 'selected' : ''}>Mentor</option>
                        </select>
                    </div>
                    <c:if test="${not empty roleError}">
                        <div class="error-message">${roleError}</div>
                    </c:if>
                </div>
                
                <button type="submit">Sign Up</button>
            </form>
            
            <div class="auth-links">
                Already have an account? <a href="${pageContext.request.contextPath}/login">Log In</a>
            </div>
        </div>
    </div>
    
    <script>
        document.addEventListener('DOMContentLoaded', function() {
            // Form validation on submit
            const form = document.querySelector('form');
            form.addEventListener('submit', function(event) {
                const password = document.getElementById('password').value;
                const confirmPassword = document.getElementById('confirmPassword').value;
                
                if (password !== confirmPassword) {
                    event.preventDefault();
                    alert('Passwords do not match!');
                }
            });
        });
    </script>
</body>
</html>

