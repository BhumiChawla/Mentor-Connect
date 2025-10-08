document.addEventListener('DOMContentLoaded', function() {
    // Initialize dashboard 
    setupRequestActionListeners();
    setupSessionActionListeners();
    
    // Initialize stats
    updatePendingRequestCount();
    updateUpcomingSessionCount();
    updateTotalSessionCount();
});

function setupRequestActionListeners() {
    // Accept button listeners
    document.querySelectorAll('.btn-accept').forEach(button => {
        button.addEventListener('click', function() {
            const requestCard = this.closest('.request-card');
            handleAcceptRequest(requestCard);
        });
    });

    // Reject button listeners
    document.querySelectorAll('.btn-reject').forEach(button => {
        button.addEventListener('click', function() {
            const requestCard = this.closest('.request-card');
            handleRejectRequest(requestCard);
        });
    });
}

function setupSessionActionListeners() {
    // Join meeting button listeners
    document.querySelectorAll('.btn-join').forEach(button => {
        button.addEventListener('click', function() {
            handleJoinMeeting();
        });
    });

    // Reschedule button listeners
    document.querySelectorAll('.btn-reschedule').forEach(button => {
        button.addEventListener('click', function() {
            handleRescheduleSession();
        });
    });
}

function handleAcceptRequest(requestCard) {
    try {
        // Get the request details from the card
        const name = requestCard.querySelector('.request-name').textContent;
        const details = requestCard.querySelectorAll('.request-detail');
        let date = '';
        let time = '';
        let topic = '';
        
        details.forEach(detail => {
            const text = detail.textContent;
            if (text.includes('Requested for:')) {
                date = text.replace('Requested for:', '').trim();
            } else if (text.includes('Time:')) {
                time = text.replace('Time:', '').trim();
            } else if (text.includes('Topic:')) {
                topic = text.replace('Topic:', '').trim();
            }
        });

        // Create a new session in the upcoming sessions section
        addSessionToUpcoming(name, date, time, topic);
        
        // Remove the request card with animation
        requestCard.style.opacity = '0';
        setTimeout(() => {
            requestCard.remove();
            // Update stats
            updatePendingRequestCount();
            updateUpcomingSessionCount();
            updateTotalSessionCount();
            
            // Show success notification
            showNotification('Request accepted successfully', 'success');
        }, 300);
    } catch (error) {
        console.log('Error handling accept request:', error);
        // Don't show error notification to user
    }
}

function handleRejectRequest(requestCard) {
    try {
        // Remove the request card with animation
        requestCard.style.opacity = '0';
        setTimeout(() => {
            requestCard.remove();
            // Update stats
            updatePendingRequestCount();
            // Show error notification (red color)
            showNotification('Request rejected', 'error');
        }, 300);
    } catch (error) {
        console.log('Error handling reject request:', error);
        // Don't show error notification to user
    }
}

function addSessionToUpcoming(name, date, time, topic) {
    try {
        const upcomingSessionsContainer = document.querySelector('.upcoming-sessions');
        
        // Create new session card
        const sessionCard = document.createElement('div');
        sessionCard.className = 'session-card';
        
        // Set the HTML content for the session card
        sessionCard.innerHTML = `
            <div class="session-info">
                <p class="session-name">mentor-connect-jsp</p>
                <div class="session-details">
                    <p class="session-detail">Date: ${date}</p>
                    <p class="session-detail">Time: ${time}</p>
                    <p class="session-detail">Topic: ${topic}</p>
                </div>
            </div>
            <div class="session-actions">
                <button class="btn-join" style="background-color: #4CAF50; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;">Join Meeting</button>
                <button class="btn-reschedule" style="background-color: #2196F3; color: white; padding: 0.5rem 1rem; border: none; border-radius: 4px; cursor: pointer; font-weight: 500; min-width: 100px;">Reschedule</button>
            </div>
        `;
        
        // Add the session card after the last session card
        const existingSessions = upcomingSessionsContainer.querySelectorAll('.session-card');
        if (existingSessions.length > 0) {
            // Insert after the last session card
            existingSessions[existingSessions.length - 1].after(sessionCard);
        } else {
            // Insert after the heading if no session cards exist
            const heading = upcomingSessionsContainer.querySelector('h2');
            heading.after(sessionCard);
        }
        
        // Set up event listeners for the new buttons
        sessionCard.querySelector('.btn-join').addEventListener('click', handleJoinMeeting);
        sessionCard.querySelector('.btn-reschedule').addEventListener('click', handleRescheduleSession);
        
    } catch (error) {
        console.log('Error adding session to upcoming:', error);
        // Don't show error notification to user
    }
}

function handleJoinMeeting() {
    // Show notification and open meeting link
    showNotification('Joining meeting...', 'success');
    setTimeout(() => {
        window.open('https://meet.example.com/session', '_blank');
    }, 500);
}

function handleRescheduleSession() {
    // Show notification for reschedule option
    showNotification('Opening reschedule options...', 'info');
}

function updatePendingRequestCount() {
    const pendingCount = document.querySelectorAll('.request-card').length;
    const pendingRequestsElement = document.querySelector('.stats-container .stat-card:nth-child(1) .stat-number');
    if (pendingRequestsElement) {
        pendingRequestsElement.textContent = pendingCount;
    }
}

function updateUpcomingSessionCount() {
    const upcomingCount = document.querySelectorAll('.session-card').length;
    const upcomingSessionsElement = document.querySelector('.stats-container .stat-card:nth-child(2) .stat-number');
    if (upcomingSessionsElement) {
        upcomingSessionsElement.textContent = upcomingCount;
    }
}

function updateTotalSessionCount() {
    // Get the current value as a number
    let totalSessionsElement = document.querySelector('.stats-container .stat-card:nth-child(3) .stat-number');
    if (totalSessionsElement) {
        // Current value plus 1 for each accepted request
        const currentValue = parseInt(totalSessionsElement.textContent) || 0;
        totalSessionsElement.textContent = currentValue + 1;
    }
}

function showNotification(message, type) {
    // Create notification element
    const notification = document.createElement('div');
    notification.className = `notification ${type}`;
    notification.textContent = message;
    
    // Add to the page
    document.body.appendChild(notification);
    
    // Remove after 3 seconds
    setTimeout(() => {
        notification.style.opacity = '0';
        setTimeout(() => notification.remove(), 300);
    }, 3000);
}

// Initialize contextPath for API calls
const contextPath = document.querySelector('meta[name="context-path"]')?.getAttribute('content') || '';