document.addEventListener('DOMContentLoaded', function() {
    // Check user type from session/localStorage
    const userType = localStorage.getItem('userType') || 'student';
    const userName = localStorage.getItem('userName') || 'Guest';

    // Update UI based on user type
    updateUIForUserType(userType, userName);
});

function updateUIForUserType(userType, userName) {
    // Update welcome message
    document.getElementById('welcomeMessage').textContent = `Welcome, ${userName}`;
    
    // Show/hide elements based on user type
    const studentElements = document.querySelectorAll('.student-only, .mentee-only'); // Include legacy mentee class
    const mentorElements = document.querySelectorAll('.mentor-only');
    
    if (userType === 'mentor') {
        studentElements.forEach(el => el.style.display = 'none');
        mentorElements.forEach(el => el.style.display = '');
        document.getElementById('mainHeading').textContent = 'Share Your Expertise';
        document.getElementById('mainDescription').textContent = 
            'Help others grow by sharing your knowledge and experience';
    } else {
        studentElements.forEach(el => el.style.display = '');
        mentorElements.forEach(el => el.style.display = 'none');
    }
}