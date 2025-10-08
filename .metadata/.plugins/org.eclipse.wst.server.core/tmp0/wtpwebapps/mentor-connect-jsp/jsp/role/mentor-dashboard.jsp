<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="context-path" content="${pageContext.request.contextPath}">
    <title>Mentor Dashboard - MentorConnect</title>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.10.0/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/mentor-dashboard.css?v=2.0">
</head>
<body>
    
    <jsp:include page="../components/header.jsp" />

    <main class="dashboard-container">
        <div class="mentor-header">
            <h1>Mentor Dashboard</h1>
            <p>Welcome, ${user.firstName} ${user.lastName}! You are making a difference.</p>
        </div>
        
        <div class="stats-container">
            <div class="stat-card">
                <h3>Pending Requests</h3>
                <p class="stat-number">${pendingRequests.size() > 0 ? pendingRequests.size() : 0}</p>
            </div>
            <div class="stat-card">
                <h3>Upcoming Sessions</h3>
                <p class="stat-number">${upcomingSessions.size() > 0 ? upcomingSessions.size() : 0}</p>
            </div>
            <div class="stat-card">
                <h3>Total Sessions</h3>
                <p class="stat-number">${totalSessions > 0 ? totalSessions : 0}</p>
            </div>
        </div>

        <div class="mentor-actions">
            <h2>Quick Actions</h2>
            <div class="action-buttons">
                <a href="#" class="action-button" id="viewPendingRequests">
                    <i class="fas fa-tasks"></i>
                    <span>Pending Requests</span>
                </a>
                <a href="#" class="action-button" id="viewUpcomingSessions">
                    <i class="fas fa-calendar-alt"></i>
                    <span>Upcoming Sessions</span>
                </a>
                <a href="${pageContext.request.contextPath}/jsp/mentor-enroll.jsp" class="action-button">
                    <i class="fas fa-edit"></i>
                    <span>Update Profile</span>
                </a>
            </div>
        </div>

        <div id="pendingRequestsSection" class="dashboard-section">
            <h2>Pending Session Requests</h2>
            
            <c:if test="${empty pendingRequests}">
                <div class="no-items-message">
                    <p>You have no pending session requests at this time.</p>
                </div>
            </c:if>
            
            <c:forEach items="${pendingRequests}" var="request">
                <div class="request-card" data-request-id="${request.id}">
                    <div class="request-info">
                        <h3>Request from ${request.studentName}</h3>
                        <div class="request-details">
                            <p><strong>Date/Time:</strong> ${request.meetingTime}</p>
                            <p><strong>Topic:</strong> ${request.skill}</p>
                            <p><strong>Course:</strong> ${request.course}</p>
                            <p><strong>Student Year:</strong> ${request.studyYear}</p>
                            <p><strong>Email:</strong> ${request.studentEmail}</p>
                        </div>
                    </div>
                    <div class="request-actions">
                        <button class="btn-accept" data-request-id="${request.id}">Accept</button>
                        <button class="btn-decline" data-request-id="${request.id}">Decline</button>
                    </div>
                </div>
            </c:forEach>
        </div>

        <div id="upcomingSessionsSection" class="dashboard-section" style="display:none;">
            <h2>Upcoming Sessions</h2>
            
            <c:if test="${empty upcomingSessions}">
                <div class="no-items-message">
                    <p>You have no upcoming sessions scheduled.</p>
                </div>
            </c:if>
            
            <c:forEach items="${upcomingSessions}" var="session">
                <div class="session-card" data-session-id="${session.id}">
                    <div class="session-info">
                        <h3>Session with ${session.studentName}</h3>
                        <div class="session-details">
                            <p><strong>Date/Time:</strong> ${session.meetingTime}</p>
                            <p><strong>Topic:</strong> ${session.skill}</p>
                            <p><strong>Course:</strong> ${session.course}</p>
                            <p><strong>Email:</strong> ${session.studentEmail}</p>
                        </div>
                    </div>
                    <div class="session-actions">
                        <button class="btn-start" data-session-id="${session.id}">Start Session</button>
                        <button class="btn-reschedule" data-session-id="${session.id}">Reschedule</button>
                        <button class="btn-cancel" data-session-id="${session.id}">Cancel</button>
                    </div>
                </div>
            </c:forEach>
        </div>
    </main>
    <script src="${pageContext.request.contextPath}/resources/js/mentorDashboard.js"></script>
</body>
</html>

