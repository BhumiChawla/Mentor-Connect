<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Book a Meeting - Mentor Connect</title>    
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/resources/css/navbar.css">
    <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/resources/css/Booking.css">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="components/header.jsp" />    
    <main class="booking-container">
        <div class="booking-card">
            <h2>Book a Meeting with ${mentor.name}</h2>
            <p class="booking-subtitle">Please fill out the form below to schedule your mentoring session</p>
            
            <form class="booking-form" id="bookingForm" action="${pageContext.request.contextPath}/booking/create" method="post">
                <input type="hidden" name="mentorId" value="${param.mentorId}">
                
                <div class="form-row">
                    <div class="form-group half">
                        <label for="studentName">Full Name</label>
                        <input type="text" id="studentName" name="studentName" value="${sessionScope.user.username}" required>
                    </div>                    
                    <div class="form-group half">
                        <label for="email">Email Address</label>
                        <input type="email" id="email" name="email" value="${sessionScope.user.email}" required readonly>
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group half">
                        <label for="studyYear">Current Year of Study</label>
                        <select id="studyYear" name="studyYear" required>
                            <option value="">Select Year</option>
                            <option value="1">First Year</option>
                            <option value="2">Second Year</option>
                            <option value="3">Third Year</option>
                            <option value="4">Fourth Year</option>
                            <option value="5">Fifth Year</option>
                            <option value="6">Sixth Year</option>
                        </select>
                    </div>

                    <div class="form-group half">
                        <label for="course">Current Course</label>
                        <input type="text" id="course" name="course" placeholder="e.g. Computer Science" required>
                    </div>
                </div>

                <div class="form-group">
                    <label for="expertise">Skills You Want to Learn</label>
                    <div class="skills-input-container">
                        <input type="text" id="skillInput" placeholder="Type a skill and press Enter">
                        <div id="skillTags" class="skill-tags"></div>
                        <input type="hidden" id="skills" name="skills" required>
                    </div>
                </div>

                <div class="form-group">
                    <label for="meetingTime">Preferred Meeting Date & Time</label>
                    <div class="datetime-picker">
                        <input type="datetime-local" id="meetingTime" name="meetingTime" required>
                    </div>
                    <small class="form-help">Sessions are available between 9 AM and 5 PM, Monday to Friday</small>
                </div>

                <div class="form-actions">
                    <button type="submit" class="submit-btn">Schedule Meeting</button>
                    <button type="button" class="cancel-btn" onclick="history.back()">Cancel</button>
                </div>
            </form>
        </div>
    </main>

    <script src="${pageContext.request.contextPath}/resources/js/booking.js"></script>
</body>
</html>


