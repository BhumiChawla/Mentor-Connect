// filepath: c:\Users\bikra\code\JAVA\Mentor_connect_JSP\mentor-connect-jsp\src\main\webapp\resources\js\profileDropdown.js
document.addEventListener('DOMContentLoaded', function() {
    // Get user role from the profile section
    const userRole = document.getElementById('profileRole').textContent.toLowerCase();
    
    // Show/hide elements based on user role
    const studentElements = document.querySelectorAll('.student-only, .mentee-only'); // Include legacy mentee class
    const mentorElements = document.querySelectorAll('.mentor-only');
    
    if (userRole === 'mentor') {
        studentElements.forEach(el => el.style.display = 'none');
        mentorElements.forEach(el => el.style.display = 'block');
    } else {
        studentElements.forEach(el => el.style.display = 'block');
        mentorElements.forEach(el => el.style.display = 'none');
    }

    // Profile dropdown toggle
    const profileIcon = document.querySelector('.profile-icon-wrapper');
    const dropdown = document.querySelector('.dropdown-profile');
    
    if (profileIcon && dropdown) {
        profileIcon.addEventListener('click', function(e) {
            dropdown.style.display = dropdown.style.display === 'block' ? 'none' : 'block';
            e.stopPropagation();
        });

        // Close dropdown when clicking outside
        document.addEventListener('click', function() {
            dropdown.style.display = 'none';
        });

        dropdown.addEventListener('click', function(e) {
            e.stopPropagation();
        });
    }
});
