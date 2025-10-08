// filepath: c:\Users\bikra\code\JAVA\Mentor_connect_JSP\mentor-connect-jsp\src\main\webapp\resources\js\home.js
document.addEventListener('DOMContentLoaded', function() {
    // Get user role from the profile section
    const userRole = document.getElementById('profileRole')?.textContent?.toLowerCase() || 'student';
    const userName = document.getElementById('profileName')?.textContent || 'Guest';

    // Update UI based on user role
    updateUIForRole(userRole, userName);
});

function updateUIForRole(userRole, userName) {
    // Update welcome message if element exists
    const welcomeEl = document.getElementById('welcomeMessage');
    if (welcomeEl) {
        welcomeEl.textContent = `Welcome, ${userName}`;
    }
    
    // Show/hide elements based on user role
    const studentElements = document.querySelectorAll('.student-only, .mentee-only'); // Include legacy mentee class
    const mentorElements = document.querySelectorAll('.mentor-only');
    
    if (userRole === 'mentor') {
        studentElements.forEach(el => el.style.display = 'none');
        mentorElements.forEach(el => el.style.display = '');
        // Update main heading and description for mentors
        const headingEl = document.getElementById('mainHeading');
        if (headingEl) headingEl.textContent = 'Share Your Expertise';
        const descEl = document.getElementById('mainDescription');
        if (descEl) {
            descEl.textContent = 'Help others grow by sharing your knowledge and experience';
        }
    } else {
        studentElements.forEach(el => el.style.display = '');
        mentorElements.forEach(el => el.style.display = 'none');
        // Update main heading and description for students
        const headingEl = document.getElementById('mainHeading');
        if (headingEl) headingEl.textContent = 'Find Your Mentor';
        const descEl = document.getElementById('mainDescription');
        if (descEl) {
            descEl.textContent = 'Connect with expert mentors to advance your learning journey';
        }
    }
}
