document.addEventListener('DOMContentLoaded', function() {
    const meetingTimeInput = document.getElementById('meetingTime');
    const bookingForm = document.getElementById('bookingForm');
    const emailInput = document.getElementById('email');
    const studentNameInput = document.getElementById('studentName');
    const studyYearSelect = document.getElementById('studyYear');
    const courseInput = document.getElementById('course');
    const skillInput = document.getElementById('skillInput');
    const skillTags = document.getElementById('skillTags');
    const skillsHidden = document.getElementById('skills');
    const skills = new Set();

    // Setup skills input functionality
    skillInput.addEventListener('keydown', function(e) {
        if (e.key === 'Enter') {
            e.preventDefault();
            const skill = skillInput.value.trim();
            if (skill && !skills.has(skill)) {
                addSkillTag(skill);
                skills.add(skill);
                updateSkillsInput();
                skillInput.value = '';
            }
        }
    });

    function addSkillTag(skill) {
        const tag = document.createElement('div');
        tag.className = 'skill-tag';
        tag.innerHTML = `
            ${skill}
            <span class="remove-tag" onclick="this.parentElement.remove(); skills.delete('${skill}'); updateSkillsInput();">&times;</span>
        `;
        skillTags.appendChild(tag);
    }

    function updateSkillsInput() {
        skillsHidden.value = Array.from(skills).join(',');
    }

    if (meetingTimeInput) {
        // Set up date/time restrictions
        const today = new Date();
        const maxDate = new Date();
        maxDate.setDate(today.getDate() + 30);
        
        // Format dates for datetime-local input
        today.setMinutes(today.getMinutes() - today.getTimezoneOffset());
        maxDate.setMinutes(maxDate.getMinutes() - maxDate.getTimezoneOffset());
        
        // Set working hours (9 AM to 5 PM)
        const minTime = '09:00';
        const maxTime = '17:00';
        
        meetingTimeInput.setAttribute('min', today.toISOString().slice(0, 16));
        meetingTimeInput.setAttribute('max', maxDate.toISOString().slice(0, 16));
        
        // Validate selected time is within working hours
        meetingTimeInput.addEventListener('change', function() {
            const selectedDate = new Date(this.value);
            const hours = selectedDate.getHours();
            const minutes = selectedDate.getMinutes();
            const day = selectedDate.getDay();
            
            // Check if weekend
            if (day === 0 || day === 6) {
                alert('Please select a weekday for your meeting');
                this.value = '';
                return;
            }
            
            // Check if within working hours
            if (hours < 9 || (hours === 17 && minutes > 0) || hours > 17) {
                alert('Please select a time between 9 AM and 5 PM');
                this.value = '';
                return;
            }
        });
    }

    if (bookingForm) {
        bookingForm.addEventListener('submit', function(e) {
            e.preventDefault();
            
            // Validate all required fields
            const requiredFields = [
                { input: studentNameInput, message: 'Please enter your full name' },
                { input: emailInput, message: 'Please enter a valid email address' },
                { input: studyYearSelect, message: 'Please select your study year' },
                { input: courseInput, message: 'Please enter your course' },
                { input: skillsHidden, message: 'Please add at least one skill you want to learn' },
                { input: meetingTimeInput, message: 'Please select a meeting time' }
            ];
            
            let isValid = true;
            
            requiredFields.forEach(field => {
                const parent = field.input.closest('.form-group');
                if (!field.input.value.trim()) {
                    isValid = false;
                    parent.classList.add('error');
                    
                    // Remove existing error message if any
                    const existingError = parent.querySelector('.error-message');
                    if (existingError) existingError.remove();
                    
                    // Add new error message
                    const errorDiv = document.createElement('div');
                    errorDiv.className = 'error-message';
                    errorDiv.textContent = field.message;
                    parent.appendChild(errorDiv);
                } else {
                    parent.classList.remove('error');
                    const existingError = parent.querySelector('.error-message');
                    if (existingError) existingError.remove();
                }
            });
            
            // Email validation
            if (emailInput.value && !isValidEmail(emailInput.value)) {
                isValid = false;
                const parent = emailInput.closest('.form-group');
                parent.classList.add('error');
                const errorDiv = document.createElement('div');
                errorDiv.className = 'error-message';
                errorDiv.textContent = 'Please enter a valid email address';
                parent.appendChild(errorDiv);
            }
            
            if (isValid) {
                // Show loading state
                const submitBtn = bookingForm.querySelector('.submit-btn');
                const originalText = submitBtn.textContent;
                submitBtn.textContent = 'Scheduling...';
                submitBtn.disabled = true;
                
                // Submit the form
                this.submit();
            }
        });
    }

    // Remove error state on input
    document.querySelectorAll('input, select').forEach(input => {
        input.addEventListener('input', function() {
            const parent = this.closest('.form-group');
            if (parent) {
                parent.classList.remove('error');
                const errorMessage = parent.querySelector('.error-message');
                if (errorMessage) errorMessage.remove();
            }
        });
    });
});

function isValidEmail(email) {
    const re = /^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/;
    return re.test(email.toLowerCase());
}