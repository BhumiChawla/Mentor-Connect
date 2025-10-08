// Common JavaScript functions for Mentor Connect

document.addEventListener('DOMContentLoaded', function() {
    // Initialize common UI elements
    initializeCommonUI();
});

function initializeCommonUI() {
    // Add any common UI initialization here
    setupErrorHandling();
    setupFormValidation();
}

function setupErrorHandling() {
    window.onerror = function(msg, url, lineNo, columnNo, error) {
        console.error('Error: ' + msg + '\nURL: ' + url + '\nLine: ' + lineNo);
        return false;
    };
}

function setupFormValidation() {
    const forms = document.querySelectorAll('form');
    forms.forEach(form => {
        form.addEventListener('submit', function(event) {
            if (!form.checkValidity()) {
                event.preventDefault();
                event.stopPropagation();
            }
            form.classList.add('was-validated');
        });
    });
}