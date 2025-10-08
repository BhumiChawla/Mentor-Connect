<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="context-path" content="${pageContext.request.contextPath}">
    <title>Dashboard - MentorConnect</title>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.10.0/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/mentor-dashboard.css?v=2.0">
</head>
<body>
    
    <jsp:include page="components/header.jsp" />

    <main class="dashboard-container">
        <div class="mentor-header">
            <h1>Mentor Dashboard</h1>
        </div>
        
        <div class="stats-container">
            <div class="stat-card">
                <h3>Pending Requests</h3>
                <p class="stat-number">1</p>
            </div>
            <div class="stat-card">
                <h3>Upcoming Sessions</h3>
                <p class="stat-number">1</p>
            </div>
            <div class="stat-card">
                <h3>Total Sessions</h3>
                <p class="stat-number">15</p>
            </div>
        </div>

        <div class="booking-requests">
            <h2>Booking Requests</h2>
            
            <div class="request-card">
                <div class="request-info">
                    <p class="request-name">John Smith</p>
                    <div class="request-details">
                        <p class="request-detail">Requested for: April 25, 2025</p>
                        <p class="request-detail">Time: 2:00 PM - 3:00 PM</p>
                        <p class="request-detail">Topic: Web Development</p>
                    </div>
                </div>
                <div class="request-actions">
                    <button class="btn-accept" style="background-color: #4CAF50; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;">Accept</button>
                    <button class="btn-reject" style="background-color: #f44336; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;">Reject</button>
                </div>
            </div>
            
            <c:forEach items="${bookingRequests}" var="request">
                <div class="request-card">
                    <div class="request-info">
                        <p class="request-name">${request.studentFullName}</p>
                        <div class="request-details">
                            <p class="request-detail">Requested for: ${request.formattedDate}</p>
                            <p class="request-detail">Time: ${request.startTime} - ${request.endTime}</p>
                            <p class="request-detail">Topic: ${request.topic}</p>
                        </div>
                    </div>
                    <div class="request-actions">
                        <button class="btn-accept" style="background-color: #4CAF50; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;" data-request-id="${request.id}">Accept</button>
                        <button class="btn-reject" style="background-color: #f44336; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;" data-request-id="${request.id}">Reject</button>
                    </div>
                </div>
            </c:forEach>
        </div>

        <div class="upcoming-sessions">
            <h2>Upcoming Sessions</h2>
            
            <div class="session-card">
                <div class="session-info">
                    <p class="session-name">Alice Johnson</p>
                    <div class="session-details">
                        <p class="session-detail">Date: April 23, 2025</p>
                        <p class="session-detail">Time: 10:00 AM - 11:00 AM</p>
                        <p class="session-detail">Topic: Data Science Basics</p>
                    </div>
                </div>
                <div class="session-actions">
                    <button class="btn-join" style="background-color: #4CAF50; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;">Join Meeting</button>
                    <button class="btn-reschedule" style="background-color: #2196F3; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;">Reschedule</button>
                </div>
            </div>
            
            <c:forEach items="${upcomingSessions}" var="session">
                <div class="session-card" data-session-id="${session.id}">
                    <div class="session-info">
                        <p class="session-name">${session.studentFullName}</p>
                        <div class="session-details">
                            <p class="session-detail">Date: ${session.formattedDate}</p>
                            <p class="session-detail">Time: ${session.startTime} - ${session.endTime}</p>
                            <p class="session-detail">Topic: ${session.topic}</p>
                        </div>
                    </div>
                    <div class="session-actions">
                        <button class="btn-join" style="background-color: #4CAF50; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;" data-session-id="${session.id}">Join Meeting</button>
                        <button class="btn-reschedule" style="background-color: #2196F3; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;" data-session-id="${session.id}">Reschedule</button>
                    </div>
                </div>
            </c:forEach>
        </div>
    </main>
    <script src="${pageContext.request.contextPath}/resources/js/mentorDashboard.js"></script>
</body>
</html>

