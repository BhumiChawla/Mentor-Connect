<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/5.15.4/css/all.min.css" rel="stylesheet">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/navbar.css">
<link rel="stylesheet" href="${pageContext.request.contextPath}/resources/css/search.css">
<script src="${pageContext.request.contextPath}/resources/js/searchBar.js"></script>

<header class="navbar">
    <div class="logo-space">
        <a href="${pageContext.request.contextPath}/home">
            Mentor Connect
        </a>
    </div>    
    <nav class="nav-links">
        <a href="${pageContext.request.contextPath}/home">Home</a>
        <c:choose>
            <c:when test="${empty sessionScope.user}">
                <a href="${pageContext.request.contextPath}/mentors">Find Mentors</a>
                <a href="#">About Us</a>
            </c:when>
            
            <c:otherwise>
                <c:choose>
                    <c:when test="${sessionScope.userRole == 'MENTOR'}">
                        <a href="${pageContext.request.contextPath}/dashboard">Dashboard</a>
                        <a href="#">Schedule</a>
                        <a href="#">About Us</a>
                    </c:when>
                    
                    <c:otherwise>
                        <a href="${pageContext.request.contextPath}/mentors">Find Mentors</a>
                        <a href="${pageContext.request.contextPath}/dashboard">My Dashboard</a>
                        <a href="#">About Us</a>
                    </c:otherwise>
                </c:choose>
            </c:otherwise>
        </c:choose>    
    </nav>
    <div class="right-section">
        <c:if test="${fn:endsWith(pageContext.request.requestURI, '/mentors.jsp')}">
            <div class="search-container">
                <div class="search-wrapper">
                    <div class="search-type">
                        <select id="searchType">
                            <option value="name">Name</option>
                            <option value="skills">Skills</option>
                        </select>
                    </div>
                    <div class="search-box">
                        <input type="text" id="searchInput" class="search-input" placeholder="Search mentors...">
                        <button type="button" class="search-button">
                            <i class="fas fa-search"></i>
                        </button>
                    </div>
                </div>
                <div id="searchResults" class="search-results"></div>
            </div>
        </c:if>
        
        <div class="profile-section">
            <c:if test="${empty sessionScope.user}">
                <a href="${pageContext.request.contextPath}/login" class="login-btn">Login</a>
            </c:if>
            <c:if test="${not empty sessionScope.user}">              
            <c:if test="${pageContext.request.servletPath eq '/jsp/home.jsp' || 
                          pageContext.request.servletPath eq '/home' || 
                          pageContext.request.requestURI eq pageContext.request.contextPath.concat('/') ||
                          fn:endsWith(pageContext.request.requestURI, '/home.jsp') ||
                          fn:endsWith(pageContext.request.requestURI, '/index.jsp')}">
                <div class="welcome-message">
                    <span>Welcome,</span>
                    <span class="user-name">${sessionScope.user.username}</span>
                </div>
            </c:if>
            <div class="profile-icon-wrapper">
                <div class="profile-icon">
                    <i class="fas fa-user-circle"></i>
                </div>                
                <div class="dropdown-profile">
                    <div class="profile-card">
                        <div class="profile-icon-large">
                            <i class="fas fa-user-circle"></i>
                        </div>
                        <h3 class="profile-name">${sessionScope.user.username}</h3>
                        <div class="profile-info">
                            <p>
                                <i class="fas fa-envelope"></i>
                                Email: ${sessionScope.user.email != null ? sessionScope.user.email : 'user@example.com'}
                            </p>                            
                            <p>
                                <i class="fas fa-user"></i>
                                Role: ${sessionScope.userRole != null ? sessionScope.userRole : 'Mentor/Student'}
                            </p>
                            <p>
                                <i class="fas fa-calendar"></i>
                                Joined: April 2025
                            </p>
                        </div>
                        <div class="button-container">
                            <a href="${pageContext.request.contextPath}/logout" class="logout-profile">Logout</a>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>
    </div>
</header>

<script>
    document.addEventListener('DOMContentLoaded', function() {
        const profileName = document.querySelector('.profile-name');
        const userName = "${sessionScope.user.username}";
        if (profileName && userName) {
            profileName.textContent = userName;
        }
        const currentPath = window.location.pathname;
        const navLinks = document.querySelectorAll('.nav-links a');
        navLinks.forEach(link => {
            const linkPath = link.getAttribute('href');
            const contextPath = "${pageContext.request.contextPath}";
            const linkPathWithoutContext = linkPath.replace(contextPath, '');
            
            if (currentPath.includes(linkPathWithoutContext) && linkPathWithoutContext !== '/home') {
                link.classList.add('active');
            } else if (currentPath === contextPath + '/' || 
                      currentPath === contextPath + '/home' || 
                      currentPath === contextPath + '/index.jsp' || 
                      currentPath === contextPath + '/jsp/home.jsp') {
                if (linkPathWithoutContext === '/home') {
                    link.classList.add('active');
                }
            } else if (currentPath.includes('student-dashboard') && linkPath.includes('student-dashboard')) {
                link.classList.add('active');
            } else if (currentPath.includes('dashboard') && linkPath.includes('dashboard')) {
                link.classList.add('active');
            }
        });
        
        const profileWrapper = document.querySelector('.profile-icon-wrapper');
        const isTouch = 'ontouchstart' in window || navigator.msMaxTouchPoints;
        
        if (profileWrapper) {
            if (isTouch) {
                profileWrapper.addEventListener('click', function(e) {
                    e.stopPropagation();
                    toggleDropdown(this);
                });
                
                document.addEventListener('click', function(e) {
                    if (!profileWrapper.contains(e.target)) {
                        hideDropdown(profileWrapper);
                    }
                });
            } else {
                profileWrapper.addEventListener('mouseenter', function() {
                    showDropdown(this);
                });
                
                profileWrapper.addEventListener('focus', function() {
                    showDropdown(this);
                });
                
                profileWrapper.addEventListener('click', function(e) {
                    e.stopPropagation();
                    if (this.classList.contains('active')) {
                        hideDropdown(this);
                    } else {
                        showDropdown(this);
                    }
                });
            }
            
            document.addEventListener('keydown', function(e) {
                if (e.key === 'Escape' && profileWrapper.classList.contains('active')) {
                    hideDropdown(profileWrapper);
                }
            });
        }
        
        function toggleDropdown(wrapper) {
            if (wrapper.classList.contains('active')) {
                hideDropdown(wrapper);
            } else {
                showDropdown(wrapper);
            }
        }
        function showDropdown(wrapper) {
            wrapper.classList.add('active');
            const dropdown = wrapper.querySelector('.dropdown-profile');
            if (dropdown) {
                dropdown.style.display = 'block';
                setTimeout(() => {
                    dropdown.style.opacity = '1';
                    dropdown.style.transform = 'translateY(0)';
                }, 10);
                
                setTimeout(() => {
                    document.addEventListener('click', closeDropdownOnOutsideClick);
                }, 10);
            }
        }
        
        function hideDropdown(wrapper) {
            wrapper.classList.remove('active');
            const dropdown = wrapper.querySelector('.dropdown-profile');
            if (dropdown) {
                dropdown.style.opacity = '0';
                dropdown.style.transform = 'translateY(10px)';
                setTimeout(() => {
                    dropdown.style.display = 'none';
                }, 300);
                
                document.removeEventListener('click', closeDropdownOnOutsideClick);
            }
        }
        
        function closeDropdownOnOutsideClick(event) {
            const profileWrapper = document.querySelector('.profile-icon-wrapper');
            if (profileWrapper && !profileWrapper.contains(event.target)) {
                hideDropdown(profileWrapper);
            }
        }
    });
</script>

