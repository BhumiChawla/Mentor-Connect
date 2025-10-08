<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Enroll as Mentor - MentorConnect</title>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.10.0/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/fixed-mentor-enroll.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/error-messages.css">
</head>
<body>
    
    <jsp:include page="components/header.jsp" />    <main class="enrollment-container">
        <div class="enrollment-form-wrapper">
            <h1>Become a Mentor</h1>
            <p class="subtitle">Share your expertise and help others grow</p>
            
            <c:if test="${not empty error}">
                <div class="error-message">
                    <i class="fas fa-exclamation-circle"></i>
                    <span>${error}</span>
                </div>
            </c:if>
              <form id="mentorEnrollForm" class="enrollment-form" action="${pageContext.request.contextPath}/mentor/enroll" method="post" enctype="multipart/form-data">
                <div class="form-group">
                    <label for="mentorName">Full Name</label>
                    <input type="text" id="mentorName" name="mentorName" value="${sessionScope.user.username}" required>
                </div>
                
                <div class="form-group">
                    <label for="mentorEmail">Email</label>
                    <input type="email" id="mentorEmail" name="mentorEmail" value="${sessionScope.user.email}" required>
                </div>                <div class="form-group">
                    <label for="skillInput">Skills & Expertise</label>
                    <div class="skills-input-container">
                        <input type="text" id="skillInput" placeholder="Type a skill and press Enter">
                        <div class="skills-container" id="skillsContainer"></div>
                        <input type="hidden" id="skillsHidden" name="expertise" required>
                        <small>Type a skill and press Enter to add it to your profile</small>
                    </div>
                </div>

                <div class="form-group">
                    <label for="yearsExperience">Years of Experience</label>
                    <input type="number" id="yearsExperience" name="yearsExperience" min="0" max="50" value="0">
                </div>

                <div class="form-group">
                    <label for="education">Education</label>
                    <input type="text" id="education" name="education" placeholder="e.g., MS Computer Science, Stanford University">
                </div>
                
                <div class="form-group">
                    <label for="mentorImage">Profile Picture</label>
                    <div class="image-upload-container">
                        <input type="file" id="mentorImage" name="mentorImage" accept="image/*">
                        <div class="upload-area" id="uploadArea">
                            <i class="fas fa-cloud-upload-alt"></i>
                            <p>Click to upload or drag and drop</p>
                        </div>
                        <div id="imagePreview" class="image-preview">
                            <div class="edit-overlay">
                                <button type="button" class="edit-image-btn">Change Image</button>
                            </div>
                        </div>
                    </div>
                </div>
                
                <button type="submit" class="submit-btn">Submit Application</button>
            </form>
        </div>    </main>
    <script src="${pageContext.request.contextPath}/resources/js/mentorEnroll.js"></script>
</body>
</html>

