<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">    <title>MentorConnect - Home</title>
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.10.0/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/search.css">
</head>
<body>    
    <jsp:include page="/jsp/components/header.jsp" />

    <main class="hero-section">
        <p id="welcomeMessage"></p>
        <div class="hero-content">
            <h1 id="mainHeading">Find Your Perfect Mentor</h1>
            <p id="mainDescription">Connect with experienced mentors who can guide you on your journey</p>            <c:choose>
                <c:when test="${sessionScope.user.role == 'MENTOR'}">
                    <div class="button-group">
                        <a href="${pageContext.request.contextPath}/dashboard" class="cta-button">View Dashboard</a>
                        <a href="${pageContext.request.contextPath}/mentor/enroll" class="cta-button primary">Enroll as Mentor</a>
                    </div>
                </c:when>
                <c:when test="${sessionScope.user.role == 'STUDENT'}">
                    <a href="${pageContext.request.contextPath}/mentors" class="cta-button">Find Your Mentor</a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/login" class="cta-button">Get Started</a>
                </c:otherwise>
            </c:choose>
        </div>
        <div class="hero-media">
            <video autoplay muted loop class="background-video">
                <source src="https://thementoringalliance.com/content/uploads/2023/04/MentorConnectLoop.mp4" type="video/mp4">
                Your browser does not support the video tag.
            </video>
        </div>
    </main>
    <script src="${pageContext.request.contextPath}/resources/js/home.js"></script>
</body>
</html>

