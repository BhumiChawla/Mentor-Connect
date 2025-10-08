<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%
    // This is a legacy file that redirects to the new student-dashboard.jsp
    response.sendRedirect(request.getContextPath() + "/jsp/student-dashboard.jsp");
%>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/global.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/mentee-dashboard.css">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" rel="stylesheet">
</head>
<body>
    <jsp:include page="components/header.jsp" />
      <main class="mentee-dashboard-container">
        <c:if test="${not empty error}">
            <div class="error-notification">
                <i class="fas fa-exclamation-triangle"></i>
                <p>${error}</p>
                <button class="close-btn" onclick="this.parentElement.style.display='none';">&times;</button>
            </div>
        </c:if>
        
        <section class="welcome-section">
            <h1>Welcome to Your Mentee Dashboard<c:if test="${not empty user}"> ${user.firstName}</c:if></h1>
            <p>Find mentors, track your progress, and manage your learning journey</p>
        </section>
        
        <div class="dashboard-grid">
            <div class="dashboard-card">
                <div class="card-icon">
                    <i class="fas fa-search"></i>
                </div>
                <h2>Find Mentors</h2>
                <p>Browse our community of expert mentors specialized in various fields</p>
                <a href="${pageContext.request.contextPath}/mentors" class="card-button">Explore Mentors</a>
            </div>
            
            <div class="dashboard-card">
                <div class="card-icon">
                    <i class="fas fa-calendar-check"></i>
                </div>
                <h2>My Sessions</h2>
                <p>View your upcoming and past mentoring sessions</p>
                <a href="${pageContext.request.contextPath}/booking" class="card-button">View Sessions</a>
            </div>
            
            <div class="dashboard-card">
                <div class="card-icon">
                    <i class="fas fa-chart-line"></i>
                </div>
                <h2>Track Progress</h2>
                <p>Monitor your learning journey and milestone achievements</p>
                <a href="#" class="card-button">View Progress</a>
            </div>
            
            <div class="dashboard-card">
                <div class="card-icon">
                    <i class="fas fa-cog"></i>
                </div>
                <h2>Account Settings</h2>
                <p>Update your profile, preferences, and notification settings</p>
                <a href="#" class="card-button">Manage Settings</a>
            </div>
        </div>
          <section class="recent-activity">
            <h2>Recent Activity</h2>
            <div class="activity-list">                <c:if test="${not empty upcomingSessions or not empty pendingBookings}">
                    <c:forEach items="${pendingBookings}" var="booking">
                        <div class="activity-item">
                            <div class="activity-icon"><i class="fas fa-calendar-plus"></i></div>
                            <div class="activity-details">
                                <h3>Booking Request Sent</h3>
                                <p>With: ${not empty booking.mentorName ? booking.mentorName : 'Mentor'}</p>
                                <p>Topic: ${not empty booking.skill ? booking.skill : 'General Mentoring'}</p>
                                <span class="activity-date">${not empty booking.formattedDate ? booking.formattedDate : 'Pending'}</span>
                            </div>
                        </div>
                    </c:forEach>
                    <c:forEach items="${upcomingSessions}" var="session">
                        <div class="activity-item">
                            <div class="activity-icon"><i class="fas fa-handshake"></i></div>
                            <div class="activity-details">
                                <h3>Upcoming Session</h3>
                                <p>With: ${not empty session.mentorName ? session.mentorName : 'Mentor'}</p>
                                <p>Topic: ${not empty session.skill ? session.skill : 'General Mentoring'}</p>
                                <span class="activity-date">${not empty session.formattedDate ? session.formattedDate : 'Scheduled'}</span>
                            </div>
                        </div>
                    </c:forEach>
                </c:if>
                <c:if test="${empty upcomingSessions and empty pendingBookings}">
                    <div class="activity-item">
                        <div class="activity-icon"><i class="fas fa-handshake"></i></div>
                        <div class="activity-details">
                            <h3>Session with John Doe</h3>
                            <p>Career guidance session completed</p>
                            <span class="activity-date">Yesterday</span>
                        </div>
                    </div>
                    
                    <div class="activity-item">
                        <div class="activity-icon"><i class="fas fa-calendar-plus"></i></div>
                        <div class="activity-details">
                            <h3>New Session Scheduled</h3>
                            <p>Web Development with Jane Smith</p>
                            <span class="activity-date">2 days ago</span>
                        </div>
                    </div>
                    
                    <div class="activity-item">
                        <div class="activity-icon"><i class="fas fa-star"></i></div>
                        <div class="activity-details">
                            <h3>Feedback Submitted</h3>
                            <p>You rated your session with Robert Johnson</p>
                            <span class="activity-date">1 week ago</span>
                        </div>
                    </div>
                </c:if>
            </div>
        </section>
        
        <section class="recommended-mentors">
            <h2>Recommended Mentors for You</h2>
            <div class="mentor-cards">
                <div class="mentor-card">
                    <div class="mentor-image">
                        <img src="https://randomuser.me/api/portraits/men/32.jpg" alt="Mentor">
                    </div>
                    <h3>David Wilson</h3>
                    <p class="mentor-title">Software Engineering</p>
                    <div class="mentor-rating">
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star-half-alt"></i>
                        <span>4.5</span>
                    </div>
                    <a href="#" class="view-profile-btn">View Profile</a>
                </div>
                
                <div class="mentor-card">
                    <div class="mentor-image">
                        <img src="https://randomuser.me/api/portraits/women/44.jpg" alt="Mentor">
                    </div>
                    <h3>Sarah Johnson</h3>
                    <p class="mentor-title">UX/UI Design</p>
                    <div class="mentor-rating">
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <span>5.0</span>
                    </div>
                    <a href="#" class="view-profile-btn">View Profile</a>
                </div>
                
                <div class="mentor-card">
                    <div class="mentor-image">
                        <img src="https://randomuser.me/api/portraits/men/67.jpg" alt="Mentor">
                    </div>
                    <h3>Michael Brown</h3>
                    <p class="mentor-title">Data Science</p>
                    <div class="mentor-rating">
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="fas fa-star"></i>
                        <i class="far fa-star"></i>
                        <span>4.0</span>
                    </div>
                    <a href="#" class="view-profile-btn">View Profile</a>
                </div>
            </div>
        </section>
    </main>
</body>
</html>


