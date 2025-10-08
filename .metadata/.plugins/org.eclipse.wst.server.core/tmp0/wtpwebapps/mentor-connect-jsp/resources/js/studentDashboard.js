document.addEventListener('DOMContentLoaded', function() {
    // Get context path for building URLs
    const contextPath = document.querySelector('meta[name="context-path"]').getAttribute('content');
    
    // Tab switching functionality
    const pendingBookingsTab = document.getElementById('viewPendingBookings');
    const upcomingSessionsTab = document.getElementById('viewUpcomingSessions');
    const pendingBookingsSection = document.getElementById('pendingBookingsSection');
    const upcomingSessionsSection = document.getElementById('upcomingSessionsSection');
    
    // Add click event to pending bookings tab
    if (pendingBookingsTab) {
        pendingBookingsTab.addEventListener('click', function(e) {
            e.preventDefault();
            pendingBookingsSection.style.display = 'block';
            upcomingSessionsSection.style.display = 'none';
            
            // Highlight active tab
            pendingBookingsTab.classList.add('active');
            upcomingSessionsTab.classList.remove('active');
        });
    }
    
    // Add click event to upcoming sessions tab
    if (upcomingSessionsTab) {
        upcomingSessionsTab.addEventListener('click', function(e) {
            e.preventDefault();
            upcomingSessionsSection.style.display = 'block';
            pendingBookingsSection.style.display = 'none';
            
            // Highlight active tab
            upcomingSessionsTab.classList.add('active');
            pendingBookingsTab.classList.remove('active');
        });
    }
    
    // Cancel booking request button handlers
    const cancelBookingButtons = document.querySelectorAll('.btn-cancel[data-booking-id]');
    cancelBookingButtons.forEach(button => {
        button.addEventListener('click', function() {
            const bookingId = this.getAttribute('data-booking-id');
            if (confirm('Are you sure you want to cancel this booking request?')) {
                cancelBooking(bookingId);
            }
        });
    });
    
    // Join session button handlers
    const joinSessionButtons = document.querySelectorAll('.btn-start[data-session-id]');
    joinSessionButtons.forEach(button => {
        button.addEventListener('click', function() {
            const sessionId = this.getAttribute('data-session-id');
            joinSession(sessionId);
        });
    });
    
    // Reschedule request button handlers
    const rescheduleButtons = document.querySelectorAll('.btn-reschedule[data-session-id]');
    rescheduleButtons.forEach(button => {
        button.addEventListener('click', function() {
            const sessionId = this.getAttribute('data-session-id');
            requestReschedule(sessionId);
        });
    });
    
    // Cancel session button handlers
    const cancelSessionButtons = document.querySelectorAll('.btn-cancel[data-session-id]');
    cancelSessionButtons.forEach(button => {
        button.addEventListener('click', function() {
            const sessionId = this.getAttribute('data-session-id');
            if (confirm('Are you sure you want to cancel this session?')) {
                cancelSession(sessionId);
            }
        });
    });
    
    // Function to cancel booking
    function cancelBooking(bookingId) {
        fetch(`${contextPath}/api/bookings/${bookingId}/cancel`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        })
        .then(response => {
            if (response.ok) {
                // Reload the page to reflect the changes
                window.location.reload();
            } else {
                alert('Failed to cancel booking. Please try again.');
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert('An error occurred. Please try again later.');
        });
    }
    
    // Function to join a session
    function joinSession(sessionId) {
        // Redirect to video conferencing page or open meeting link
        window.location.href = `${contextPath}/session/join?id=${sessionId}`;
    }
    
    // Function to request reschedule
    function requestReschedule(sessionId) {
        // Open a modal or redirect to reschedule page
        window.location.href = `${contextPath}/booking/reschedule?id=${sessionId}`;
    }
    
    // Function to cancel a session
    function cancelSession(sessionId) {
        fetch(`${contextPath}/api/sessions/${sessionId}/cancel`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            }
        })
        .then(response => {
            if (response.ok) {
                // Reload the page to reflect the changes
                window.location.reload();
            } else {
                alert('Failed to cancel session. Please try again.');
            }
        })
        .catch(error => {
            console.error('Error:', error);
            alert('An error occurred. Please try again later.');
        });
    }
    
    // Initialize dashboard 
    setupSessionActionListeners();
    
    // Initialize stats
    updatePendingBookingCount();
    updateUpcomingSessionCount();
});

function setupSessionActionListeners() {
    // Join meeting button click handler
    document.querySelectorAll('.btn-join').forEach(button => {
        button.addEventListener('click', function() {
            handleJoinMeeting();
        });
    });
    
    // Cancel session/request button click handler
    document.querySelectorAll('.btn-cancel').forEach(button => {
        button.addEventListener('click', function() {
            const bookingId = this.dataset.bookingId;
            if (bookingId) {
                handleCancelBooking(bookingId);
            } else {
                const sessionId = this.dataset.sessionId;
                handleCancelSession(sessionId);
            }
        });
    });
    
    // View My Sessions button
    const viewSessionsBtn = document.getElementById('viewMySessions');
    if (viewSessionsBtn) {
        viewSessionsBtn.addEventListener('click', function(e) {
            e.preventDefault();
            toggleSessionsView();
        });
    }
    
    // View My Skills button
    const viewSkillsBtn = document.getElementById('viewMySkills');
    if (viewSkillsBtn) {
        viewSkillsBtn.addEventListener('click', function(e) {
            e.preventDefault();
            showNotification('Progress tracking feature coming soon!', 'info');
        });
    }
}

function handleJoinMeeting() {
    // Show notification and open meeting link
    showNotification('Joining meeting...', 'success');
    setTimeout(() => {
        window.open('https://meet.example.com/session', '_blank');
    }, 500);
}

function handleCancelBooking(bookingId) {
    if (confirm('Are you sure you want to cancel this booking request?')) {
        showNotification('Canceling booking request...', 'info');
        
        // Here you would make an AJAX call to cancel the booking
        // For now, we'll just simulate it
        setTimeout(() => {
            document.querySelector(`.booking-card[data-booking-id="${bookingId}"]`).remove();
            updatePendingBookingCount();
            showNotification('Booking request canceled successfully', 'success');
        }, 1000);
    }
}

function handleCancelSession(sessionId) {
    if (confirm('Are you sure you want to cancel this upcoming session?')) {
        showNotification('Canceling session...', 'info');
        
        // Here you would make an AJAX call to cancel the session
        // For now, we'll just simulate it
        setTimeout(() => {
            document.querySelector(`.session-card[data-session-id="${sessionId}"]`).remove();
            updateUpcomingSessionCount();
            showNotification('Session canceled successfully', 'success');
        }, 1000);
    }
}

function toggleSessionsView() {
    const upcomingSessions = document.querySelector('.upcoming-sessions');
    const pendingBookings = document.querySelector('.pending-bookings');
    
    if (upcomingSessions.style.display === 'none') {
        upcomingSessions.style.display = 'block';
        pendingBookings.style.display = 'none';
    } else {
        upcomingSessions.style.display = 'none';
        pendingBookings.style.display = 'block';
    }
}

function updatePendingBookingCount() {
    const pendingCount = document.querySelectorAll('.booking-card').length;
    const pendingElement = document.querySelector('.stats-container .stat-card:nth-child(1) .stat-number');
    if (pendingElement) {
        pendingElement.textContent = pendingCount;
    }
}

function updateUpcomingSessionCount() {
    const upcomingCount = document.querySelectorAll('.session-card').length;
    const upcomingElement = document.querySelector('.stats-container .stat-card:nth-child(2) .stat-number');
    if (upcomingElement) {
        upcomingElement.textContent = upcomingCount;
    }
}

function showNotification(message, type) {
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.innerHTML = message;
    document.body.appendChild(notification);
    
    setTimeout(() => {
        notification.classList.add('show');
        setTimeout(() => {
            notification.classList.remove('show');
            setTimeout(() => {
                notification.remove();
            }, 300);
        }, 3000);
    }, 100);
}

// Initialize contextPath for API calls
const contextPath = document.querySelector('meta[name="context-path"]')?.getAttribute('content') || '';