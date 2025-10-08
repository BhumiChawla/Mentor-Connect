document.addEventListener('DOMContentLoaded', function() {
    // Profile dropdown functionality
    const profileWrapper = document.querySelector('.profile-icon-wrapper');
    const dropdown = document.querySelector('.dropdown-profile');
    
    if (profileWrapper && dropdown) {
        let isDropdownOpen = false;

        profileWrapper.addEventListener('click', function(e) {
            e.stopPropagation();
            isDropdownOpen = !isDropdownOpen;
            dropdown.style.display = isDropdownOpen ? 'block' : 'none';
        });

        document.addEventListener('click', function(e) {
            if (!profileWrapper.contains(e.target) && isDropdownOpen) {
                isDropdownOpen = false;
                dropdown.style.display = 'none';
            }
        });
    }

    // Mobile menu functionality
    const mobileMenuButton = document.createElement('button');
    mobileMenuButton.className = 'mobile-menu-toggle';
    mobileMenuButton.innerHTML = '☰';
    
    const navbar = document.querySelector('.navbar');
    const navLinks = document.querySelector('.nav-links');
    
    if (window.innerWidth <= 768) {
        navbar.insertBefore(mobileMenuButton, navLinks);
        
        mobileMenuButton.addEventListener('click', function() {
            navLinks.classList.toggle('active');
        });
    }

    // Join meeting button functionality
    const joinButtons = document.querySelectorAll('.join-btn');
    joinButtons.forEach(button => {
        button.addEventListener('click', function() {
            const meetingLink = this.getAttribute('data-meeting-link');
            if (meetingLink) {
                window.open(meetingLink, '_blank');
            }
        });
    });

    // Reschedule button functionality
    const rescheduleButtons = document.querySelectorAll('.reschedule-btn');
    rescheduleButtons.forEach(button => {
        button.addEventListener('click', function() {
            const sessionId = this.getAttribute('data-session-id');
            if (sessionId) {
                // Show reschedule modal or redirect to reschedule page
                window.location.href = `${window.location.origin}/booking/reschedule?sessionId=${sessionId}`;
            }
        });
    });

    // Update session status indicators
    function updateSessionStatus() {
        const sessions = document.querySelectorAll('.session-card');
        sessions.forEach(session => {
            const timeString = session.getAttribute('data-session-time');
            if (timeString) {
                const sessionTime = new Date(timeString);
                const now = new Date();
                
                const status = session.querySelector('.session-status');
                if (status) {
                    if (sessionTime < now) {
                        status.textContent = 'Completed';
                        status.classList.add('completed');
                    } else if (sessionTime.getTime() - now.getTime() < 900000) { // 15 minutes
                        status.textContent = 'Starting Soon';
                        status.classList.add('starting-soon');
                    }
                }
            }
        });
    }

    // Update status every minute
    updateSessionStatus();
    setInterval(updateSessionStatus, 60000);
});