<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Find Mentors - MentorConnect</title>    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.10.0/css/all.min.css" rel="stylesheet">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/styles.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/FindMentor.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/search.css">
    <script src="${pageContext.request.contextPath}/resources/js/searchBar.js" defer></script>
</head>
<body>
    
    <jsp:include page="components/header.jsp" />    <div class="sort-wrapper">
        <div class="sort-container">
            <select id="sortOption" class="sort-dropdown" onchange="sortMentors()">
                <option value="" disabled selected>Sort by...</option>
                <optgroup label="Name">
                    <option value="nameAsc">A to Z</option>
                    <option value="nameDesc">Z to A</option>
                </optgroup>
                <optgroup label="Rating">
                    <option value="ratingDesc">Highest to Lowest</option>
                    <option value="ratingAsc">Lowest to Highest</option>
                </optgroup>
            </select>
        </div>
    </div><main class="mentors-grid">        <c:forEach items="${mentors}" var="mentor">
            <div class="mentor-card">
                <div class="mentor-image">
                    <c:choose>
                        <c:when test="${not empty mentor.profileImage}">
                            <img src="${pageContext.request.contextPath}/resources/Images/${mentor.profileImage}" alt="${mentor.name}">
                        </c:when>
                        <c:otherwise>
                            <img src="${pageContext.request.contextPath}/resources/Images/default-profile.jpg" alt="${mentor.name}">
                        </c:otherwise>
                    </c:choose>
                </div>
                <div class="rating">
                    <span class="stars">
                        <c:choose>
                            <c:when test="${mentor.yearsExperience >= 10}">★★★★★</c:when>
                            <c:when test="${mentor.yearsExperience >= 7}">★★★★☆</c:when>
                            <c:when test="${mentor.yearsExperience >= 5}">★★★☆☆</c:when>
                            <c:when test="${mentor.yearsExperience >= 3}">★★☆☆☆</c:when>
                            <c:otherwise>★☆☆☆☆</c:otherwise>
                        </c:choose>
                    </span>
                    <span class="rating-count">(${mentor.yearsExperience} yrs)</span>
                </div>
                <h3>${mentor.name}</h3>
                <div class="education">${mentor.education}</div>
                <div class="skills">
                    <c:forEach items="${fn:split(mentor.expertise, ',')}" var="skill">
                        <span>${skill}</span>
                    </c:forEach>
                </div>
                <button class="view-bio-btn">
                    <a href="${pageContext.request.contextPath}/booking/${mentor.id}">Book a meeting</a>
                </button>
            </div>
        </c:forEach>
        
        <c:if test="${empty mentors}">
            <div class="no-mentors-message">
                <h3>No mentors available at this moment</h3>
                <p>Check back later as our mentor list grows!</p>
            </div>
        </c:if>
    </main>    <script src="${pageContext.request.contextPath}/resources/js/mentorSort.js"></script>
</body>
</html>

