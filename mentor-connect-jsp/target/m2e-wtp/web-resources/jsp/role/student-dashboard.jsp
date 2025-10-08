<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <meta name="context-path" content="${pageContext.request.contextPath}">
    <title>Student Dashboard | Mentor Connect</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/navbar.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/mentor-dashboard.css">
    <script src="https://kit.fontawesome.com/a076d05399.js" crossorigin="anonymous"></script>
</head>
<body>
    <jsp:include page="../components/header.jsp" />
    
    <div class="dashboard-container">
        <div class="dashboard-header">
            <h1>Welcome, ${user.firstName}!</h1>
            <p>This is your student dashboard where you can manage your mentoring sessions and bookings.</p>
        </div>
        
        <div class="dashboard-stats">
            <div class="stat-card">
                <h3>Total Sessions</h3>
                <p class="stat-number">${totalSessions}</p>
            </div>
            <div class="stat-card">
                <h3>Pending Bookings</h3>
                <p class="stat-number">${pendingBookings.size()}</p>
            </div>
            <div class="stat-card">
                <h3>Upcoming Sessions</h3>
                <p class="stat-number">${upcomingSessions.size()}</p>
            </div>
        </div>
        
        <div class="dashboard-actions">
            <a href="${pageContext.request.contextPath}/mentors" class="action-btn">
                <i class="fas fa-search"></i>
                Find Mentors
            </a>
            <a href="${pageContext.request.contextPath}/profile" class="action-btn">
                <i class="fas fa-user-edit"></i>
                Edit Profile
            </a>
        </div>
        
        <div class="dashboard-tabs">
            <a href="#" id="viewPendingBookings" class="tab-link active">Pending Bookings</a>
            <a href="#" id="viewUpcomingSessions" class="tab-link">Upcoming Sessions</a>
        </div>
        
        <div id="pendingBookingsSection" class="dashboard-content">
            <h2>Pending Booking Requests</h2>
            <c:if test="${empty pendingBookings}">
                <p class="no-data-message">You don't have any pending booking requests.</p>
            </c:if>
            <c:if test="${not empty pendingBookings}">
                <div class="table-responsive">
                    <table class="dashboard-table">
                        <thead>
                            <tr>
                                <th>Mentor</th>
                                <th>Date</th>
                                <th>Time</th>
                                <th>Topic</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="booking" items="${pendingBookings}">
                                <tr>
                                    <td>${booking.mentorName}</td>
                                    <td>${booking.date}</td>
                                    <td>${booking.startTime} - ${booking.endTime}</td>
                                    <td>${booking.topic}</td>
                                    <td>
                                        <span class="status-badge status-${booking.status.toLowerCase()}">${booking.status}</span>
                                    </td>
                                    <td>
                                        <button class="btn btn-cancel" data-booking-id="${booking.id}">Cancel</button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:if>
        </div>
        
        <div id="upcomingSessionsSection" class="dashboard-content" style="display: none;">
            <h2>Upcoming Sessions</h2>
            <c:if test="${empty upcomingSessions}">
                <p class="no-data-message">You don't have any upcoming sessions.</p>
            </c:if>
            <c:if test="${not empty upcomingSessions}">
                <div class="table-responsive">
                    <table class="dashboard-table">
                        <thead>
                            <tr>
                                <th>Mentor</th>
                                <th>Date</th>
                                <th>Time</th>
                                <th>Topic</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="session" items="${upcomingSessions}">
                                <tr>
                                    <td>${session.mentorName}</td>
                                    <td>${session.date}</td>
                                    <td>${session.startTime} - ${session.endTime}</td>
                                    <td>${session.topic}</td>
                                    <td>
                                        <c:if test="${session.isStartable}">
                                            <button class="btn btn-start" data-session-id="${session.id}">Join Session</button>
                                        </c:if>
                                        <button class="btn btn-reschedule" data-session-id="${session.id}">Reschedule</button>
                                        <button class="btn btn-cancel" data-session-id="${session.id}">Cancel</button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:if>
        </div>
    </div>
    
    <script src="${pageContext.request.contextPath}/resources/js/studentDashboard.js"></script>
</body>
</html>

