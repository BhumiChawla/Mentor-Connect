<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>MentorConnect - Login/Signup</title>
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/resources/css/login.css">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0/css/all.min.css">
    <style>
      .error { 
        color: #f44336; 
        margin: 5px 0;
        font-size: 14px;
      }
      .success-message {
        color: #4CAF50;
        margin: 5px 0;
        font-size: 14px;
      }
    </style>
</head>
<body class="login-page">
    <div class="container" id="container">
        <div class="sign-up">
          <form action="${pageContext.request.contextPath}/signup" method="post" id="signupForm">
            <h1>Create Account</h1>
            <div class="icons">
              <a href="https://www.facebook.com/" class="icon"><i class="fa-brands fa-facebook"></i></a>
              <a href="https://www.instagram.com/" class="icon"><i class="fa-brands fa-instagram"></i></a>
              <a href="https://www.google.com/" class="icon"><i class="fa-brands fa-google"></i></a>
              <a href="https://github.com/" class="icon"><i class="fa-brands fa-github"></i></a>
            </div>
            
            <c:if test="${not empty error && showSignupForm}">
                <div class="error">${error}</div>
                <c:if test="${showTestDatabaseLink}">
                    <div style="margin-top: 10px;">
                        <a href="${pageContext.request.contextPath}/test-database" style="color: #1565C0;">Diagnose Database Connection Issues</a>
                    </div>
                </c:if>
            </c:if>
            
            <div class="role-selection" style="margin: 10px 0;">
              <label style="margin-right: 20px;">
                <input type="radio" name="role" value="MENTOR" required> Mentor
              </label>
              <label>
                <input type="radio" name="role" value="STUDENT" required> Student
              </label>
            </div>
            <input type="text" name="username" placeholder="Name" required minlength="3"/>
            <input type="email" name="email" placeholder="Email" required/>
            <input type="password" id="password" name="password" placeholder="Password" required minlength="6"/>
            <input type="password" id="confirmPassword" name="confirmPassword" placeholder="Confirm Password" required/>
            <span id="passwordError" style="color: red; display: none;">Passwords do not match!</span>
            <button type="submit">Sign Up</button>
          </form>
        </div>
        
        <div class="sign-in">
          <form action="${pageContext.request.contextPath}/login" method="post">
            <h1>Sign In</h1>
            <div class="icons">
              <a href="https://www.facebook.com/" class="icon"><i class="fa-brands fa-facebook"></i></a>
              <a href="https://www.instagram.com/" class="icon"><i class="fa-brands fa-instagram"></i></a>
              <a href="https://www.google.com/" class="icon"><i class="fa-brands fa-google"></i></a>
              <a href="https://github.com/" class="icon"><i class="fa-brands fa-github"></i></a>
            </div>
            
            <c:if test="${not empty error && not showSignupForm}">
                <div class="error">${error}</div>
                <c:if test="${showTestDatabaseLink || error.contains('Unknown column')}">
                    <div style="margin-top: 10px;">
                        <a href="${pageContext.request.contextPath}/repair-database" style="color: #1565C0;">Fix Database Error</a>
                    </div>
                </c:if>
            </c:if>
            
            <c:if test="${not empty message}">
                <div class="success-message">${message}</div>
            </c:if>
            
            <input type="text" name="username" placeholder="Email or Username" required/>
            <input type="password" name="password" placeholder="Password" required/>
            <a href="#">Forgot password</a>
            <button type="submit">Sign In</button>
            <c:if test="${not empty error}">
                <p class="error">${error}</p>
            </c:if>
          </form>
        </div>
        
        <div class="toggle-container">
          <div class="toggle">
            <div class="toggle-panel toggle-left">
              <h1>Welcome User!</h1>
              <p>If you already have an account</p>
              <button class="hidden" id="login">Sign In</button>
            </div>
            <div class="toggle-panel toggle-right">
              <h1>Hello, User!</h1>
              <p>If you don't have an account</p>
              <button class="hidden" id="register">Sign Up</button>
            </div>
          </div>
        </div>
      </div>
      
      <script>
      document.addEventListener("DOMContentLoaded", function() {
        // Check if we should show signup form based on the showSignupForm attribute
        const showSignupForm = ${showSignupForm == true};
        const container = document.getElementById('container');
        
        // Default to showing login form unless showSignupForm is explicitly set to true
        if (showSignupForm) {
          container.classList.add('active');
        } else {
          container.classList.remove('active');
        }
        
        // Password validation for signup form
        const signupForm = document.getElementById('signupForm');
        const passwordError = document.getElementById('passwordError');
        
        if (signupForm) {
          signupForm.addEventListener('submit', function(event) {
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            
            if (password !== confirmPassword) {
              event.preventDefault();
              passwordError.style.display = 'block';
            } else {
              passwordError.style.display = 'none';
            }
          });
        }
      });
      </script>
      
      <script src="${pageContext.request.contextPath}/resources/js/login.js"></script>
</body>
</html>

