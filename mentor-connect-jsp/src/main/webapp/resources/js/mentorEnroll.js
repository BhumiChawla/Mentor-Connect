document.addEventListener('DOMContentLoaded', function() {
    setupImageUpload();
    setupFormHandling();
    setupSkillsInput();
    updateUIWithUserInfo();
});

function updateUIWithUserInfo() {
    const userName = localStorage.getItem('userName') || 'Guest';
    document.getElementById('welcomeMessage').textContent = `Welcome, ${userName}`;
}

function setupSkillsInput() {
    const skillInput = document.getElementById('skillInput');
    const skillsContainer = document.getElementById('skillsContainer');
    const skillsHidden = document.getElementById('skillsHidden');
    const skills = new Set();

    skillInput.addEventListener('keydown', (e) => {
        if (e.key === 'Enter') {
            e.preventDefault();
            const skill = skillInput.value.trim();
            if (skill && !skills.has(skill)) {
                addSkillTag(skill);
                skills.add(skill);
                updateHiddenInput();
                skillInput.value = '';
            }
        }
    });

    function addSkillTag(skill) {
        const tag = document.createElement('span');
        tag.className = 'skill-tag';
        tag.innerHTML = `
            ${skill}
            <span class="remove-skill">
                <i class="fas fa-times"></i>
            </span>
        `;

        tag.querySelector('.remove-skill').addEventListener('click', () => {
            tag.remove();
            skills.delete(skill);
            updateHiddenInput();
        });

        skillsContainer.appendChild(tag);
    }

    function updateHiddenInput() {
        skillsHidden.value = Array.from(skills).join(',');
        // Update form validation
        skillsHidden.dispatchEvent(new Event('change'));
    }
}

function setupImageUpload() {
    const uploadArea = document.getElementById('uploadArea');
    const fileInput = document.getElementById('mentorImage');
    const imagePreview = document.getElementById('imagePreview');
    const editButton = imagePreview.querySelector('.edit-image-btn');

    // Handle direct click on upload area
    uploadArea.addEventListener('click', function(e) {
        if (e.target !== fileInput) {
            e.preventDefault();
            fileInput.click();
        }
    });

    // Handle edit button click
    editButton.addEventListener('click', function() {
        fileInput.click();
    });

    // Handle file selection
    fileInput.addEventListener('change', function(e) {
        const file = e.target.files[0];
        if (file) {
            handleImagePreview(file);
        }
    });

    // Prevent default drag behaviors
    ['dragenter', 'dragover', 'dragleave', 'drop'].forEach(eventName => {
        uploadArea.addEventListener(eventName, preventDefaults, false);
        document.body.addEventListener(eventName, preventDefaults, false);
    });

    // Highlight drop zone when dragging over it
    ['dragenter', 'dragover'].forEach(eventName => {
        uploadArea.addEventListener(eventName, highlight, false);
    });

    ['dragleave', 'drop'].forEach(eventName => {
        uploadArea.addEventListener(eventName, unhighlight, false);
    });

    // Handle dropped files
    uploadArea.addEventListener('drop', handleDrop, false);

    function preventDefaults (e) {
        e.preventDefault();
        e.stopPropagation();
    }

    function highlight(e) {
        uploadArea.classList.add('drag-over');
    }

    function unhighlight(e) {
        uploadArea.classList.remove('drag-over');
    }

    function handleDrop(e) {
        const dt = e.dataTransfer;
        const file = dt.files[0];
        
        if (file && file.type.startsWith('image/')) {
            fileInput.files = dt.files;
            handleImagePreview(file);
        } else {
            alert('Please upload an image file');
        }
    }
}

function handleImagePreview(file) {
    const imagePreview = document.getElementById('imagePreview');
    
    // Validate file type
    if (!file.type.startsWith('image/')) {
        alert('Please upload an image file');
        return;
    }

    // Validate file size (max 5MB)
    if (file.size > 5 * 1024 * 1024) {
        alert('Please upload an image smaller than 5MB');
        return;
    }

    const reader = new FileReader();
    reader.onload = function(e) {
        imagePreview.style.display = 'block';
        
        let img = imagePreview.querySelector('img');
        if (!img) {
            img = document.createElement('img');
            imagePreview.appendChild(img);
        }
        
        img.src = e.target.result;
        img.style.display = 'block';
    };

    reader.onerror = function() {
        alert('Error reading the file');
    };

    reader.readAsDataURL(file);
}

function setupFormHandling() {
    const form = document.getElementById('mentorEnrollForm');
    
    form.addEventListener('submit', async function(e) {
        e.preventDefault();

        const formData = new FormData(form);
        const enrollmentData = {
            name: formData.get('mentorName'),
            email: formData.get('mentorEmail'),
            skills: formData.get('expertise').split(','),
            image: formData.get('mentorImage')
        };        try {
            // Here you would typically send the data to your backend
            console.log('Enrollment data:', enrollmentData);
            
            // We'll let the server handle the submission and redirect
            form.submit(); // Submit the form to the server without our custom handling
            return; // The form will be processed server-side - don't redirect here
            
            // Note: The code below won't execute, but is kept for reference
        } catch (error) {
            alert('There was an error submitting your application. Please try again.');
            console.error('Enrollment error:', error);
        }
    });
}