<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ page isErrorPage="false" errorPage="error/500.jsp" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<%@ page import="java.util.logging.Logger" %>
<%@ page import="java.util.logging.Level" %>

<%
    Logger logger = Logger.getLogger("student-dashboard.jsp");
    try {
        if (request.getAttribute("error") != null) {
            logger.log(Level.WARNING, "Error passed to student dashboard: " + request.getAttribute("error"));
        }
    } catch (Exception e) {
        logger.log(Level.SEVERE, "Error in student dashboard initialization", e);
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Student Dashboard - Mentor Connect</title>
    <link href="https://fonts.googleapis.com/css2?family=Roboto:wght@300;400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/global.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/navbar.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/student-dashboard-new.css">
</head>
<body>
    <jsp:include page="components/header.jsp" />
      <main class="student-dashboard-container">
        <c:if test="${not empty error}">
            <div class="error-notification">
                <i class="fas fa-exclamation-triangle"></i>
                <p>${error}</p>
                <button class="close-btn" onclick="this.parentElement.style.display='none';">&times;</button>
            </div>
        </c:if>
        <section class="welcome-section">
            <h1>Welcome back, ${not empty user.firstName ? user.firstName : user.username}!</h1>
            <p>Your learning journey continues here. Check your progress and upcoming sessions.</p>
        </section>
        <section class="quick-stats">
            <div class="stat-card">
                <h3>Upcoming Sessions</h3>                <div class="stat-value">${fn:length(upcomingSessions)}</div>
            </div>
            <div class="stat-card">
                <h3>Completed Sessions</h3>
                <div class="stat-value">${completedSessions}</div>
            </div>
            <div class="stat-card">
                <h3>Active Mentors</h3>
                <div class="stat-value">${fn:length(mentors)}</div>
            </div>
            <div class="stat-card">
                <h3>Learning Hours</h3>
                <div class="stat-value">${totalLearningHours}</div>
            </div>
        </section>
        <div class="dashboard-grid">
            <div class="dashboard-card">
                <div class="card-icon">
                    <i class="fas fa-user-graduate"></i>
                </div>
                <h2>Find Mentors</h2>
                <p>Connect with expert mentors in your field of interest</p>
                <a href="${pageContext.request.contextPath}/mentors" class="card-button">Browse Mentors</a>
            </div>
            
            <div class="dashboard-card">
                <div class="card-icon">
                    <i class="fas fa-calendar-alt"></i>
                </div>
                <h2>My Sessions</h2>
                <p>View and manage your mentoring sessions</p>
                <a href="${pageContext.request.contextPath}/booking" class="card-button">Manage Sessions</a>
            </div>
              <div class="dashboard-card">
                <div class="card-icon">
                    <i class="fas fa-trophy"></i>
                </div>
                <h2>Learning Path</h2>
                <p>Track your progress and set learning goals</p>
                <a href="/learning-path" class="card-button">View Progress</a>
            </div>
            
            <div class="dashboard-card">
                <div class="card-icon">
                    <i class="fas fa-users"></i>
                </div>
                <h2>Community</h2>
                <p>Connect with fellow students and share experiences</p>
                <a href="/community" class="card-button">Join Discussions</a>
            </div>
        </div>
        <section class="recent-activity">
            <h2>Recent Activity</h2>
            <div class="activity-list">                <c:choose>
                    <c:when test="${not empty activities}">
                        <c:forEach items="${activities}" var="activity">
                            <div class="activity-item">
                                <div class="activity-icon">
                                    <i class="${activity.type eq 'BOOKING' ? 'fas fa-calendar-plus' : 
                                              activity.type eq 'SESSION' ? 'fas fa-video' :
                                              activity.type eq 'PROGRESS' ? 'fas fa-chart-line' : 'fas fa-bell'}"></i>
                                </div>
                                <div class="activity-details">
                                    <h3>${activity.title}</h3>
                                    <p>${activity.description}</p>
                                    <span class="activity-date">
                                        <fmt:formatDate value="${activity.timestamp}" pattern="MMM d, yyyy h:mm a" />
                                    </span>
                                </div>
                            </div>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="activity-item">
                            <div class="activity-icon">
                                <i class="fas fa-info-circle"></i>
                            </div>
                            <div class="activity-details">
                                <h3>No Recent Activity</h3>
                                <p>Start your learning journey by booking a session with a mentor!</p>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>

                <c:if test="${not empty upcomingSessions}">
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
                <c:if test="${empty activities and empty upcomingSessions}">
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
                    </div>                    <div class="activity-item">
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
            <h2>Recommended Mentors for You</h2>            <div class="mentor-cards">
                <c:forEach items="${mentors}" var="mentor" begin="0" end="2">
                    <div class="mentor-card">
                        <div class="mentor-image">
                            <c:choose>
                                <c:when test="${not empty mentor.profileImage}">
                                    <img src="${pageContext.request.contextPath}/resources/Images/${mentor.profileImage}" alt="Mentor">
                                </c:when>
                                <c:otherwise>
                                    <img src="${pageContext.request.contextPath}/resources/Images/default-profile.jpg" alt="Mentor">
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <h3>${mentor.name}</h3>
                        <p class="mentor-title">${mentor.expertise}</p>
                        <div class="mentor-info">
                            <p><i class="fas fa-graduation-cap"></i> ${mentor.education}</p>
                            <p><i class="fas fa-briefcase"></i> ${mentor.yearsExperience} years</p>
                        </div>
                        <a href="${pageContext.request.contextPath}/mentors/profile/${mentor.id}" class="view-profile-btn">View Profile</a>
                    </div>
                </c:forEach>
                
                <c:if test="${empty mentors}">
                    <div class="no-mentors-message">
                        <div class="message-icon"><i class="fas fa-user-friends"></i></div>
                        <p>No mentors available at the moment.</p>
                        <p>Please check back later!</p>
                    </div>
                </c:if>
            </div>
        </section>
    </main>    <script>
        document.addEventListener('DOMContentLoaded', function() {
            // Handle dummy feature buttons
            const dummyFeatures = {
                '/learning-path': 'Progress tracking feature coming soon!',
                '/community': 'Community discussions will be available in the next update!',
                '#': 'This feature is under development. Stay tuned!'
            };

            // Add click handlers for dummy feature buttons
            document.querySelectorAll('.card-button').forEach(button => {
                const href = button.getAttribute('href');
                if (dummyFeatures[href]) {
                    button.addEventListener('click', function(e) {
                        e.preventDefault();
                        const notification = document.createElement('div');
                        notification.className = 'feature-notification';
                        notification.innerHTML = `
                            <div class="notification-content">
                                <i class="fas fa-tools"></i>
                                <p>${dummyFeatures[href]}</p>
                            </div>
                        `;
                        document.body.appendChild(notification);
                        
                        // Remove notification after 3 seconds
                        setTimeout(() => {
                            notification.style.opacity = '0';
                            setTimeout(() => notification.remove(), 300);
                        }, 3000);
                    });
                }
            });

            // Click event for view profile buttons
            const viewProfileButtons = document.querySelectorAll('.view-profile-btn');
            viewProfileButtons.forEach(button => {
                button.addEventListener('click', function(e) {
                    e.preventDefault();
                    const mentorName = this.closest('.mentor-card').querySelector('h3').textContent;
                    const notification = document.createElement('div');
                    notification.className = 'feature-notification';
                    notification.innerHTML = `
                        <div class="notification-content">
                            <i class="fas fa-user-circle"></i>
                            <p>Mentor profile viewing will be available soon!</p>
                        </div>
                    `;
                    document.body.appendChild(notification);
                    
                    // Remove notification after 3 seconds
                    setTimeout(() => {
                        notification.style.opacity = '0';
                        setTimeout(() => notification.remove(), 300);
                    }, 3000);
                });
            });
        });
    </script>
    
    <style>
        .feature-notification {
            position: fixed;
            top: 20px;
            right: 20px;
            background: var(--primary-dark);
            color: white;
            padding: 1rem;
            border-radius: 8px;
            box-shadow: 0 4px 12px rgba(0,0,0,0.15);
            z-index: 1000;
            animation: slideIn 0.3s ease-out;
            transition: opacity 0.3s ease;
        }

        .notification-content {
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .notification-content i {
            font-size: 1.5rem;
        }

        .notification-content p {
            margin: 0;
            font-size: 0.95rem;
        }

        @keyframes slideIn {
            from {
                transform: translateX(100%);
                opacity: 0;
            }
            to {
                transform: translateX(0);
                opacity: 1;
            }
        }
    </style>
</body>
</html>


