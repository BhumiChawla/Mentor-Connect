document.addEventListener('DOMContentLoaded', function() {
    setupSkillsInput();
    setupFormValidation();
});

function setupSkillsInput() {
    const skillInput = document.getElementById('skillInput');
    const skillsContainer = document.getElementById('skillsContainer');
    const skillsHidden = document.getElementById('skillsHidden');
    const skills = new Set();

    // Prevent form submission on Enter in skill input
    skillInput.addEventListener('keydown', function(e) {
        if (e.key === 'Enter') {
            e.preventDefault(); // This prevents form submission
            const skill = skillInput.value.trim();
            if (skill && !skills.has(skill)) {
                addSkillTag(skill);
                skills.add(skill);
                updateHiddenInput();
                skillInput.value = '';
            }
            return false;
        }
    });

    function addSkillTag(skill) {
        const tag = document.createElement('span');
        tag.className = 'skill-tag';
        tag.innerHTML = `
            ${skill}
            <span class="remove-skill">×</span>
        `;
        
        tag.querySelector('.remove-skill').addEventListener('click', function() {
            tag.remove();
            skills.delete(skill);
            updateHiddenInput();
        });

        skillsContainer.appendChild(tag);
    }

    function updateHiddenInput() {
        skillsHidden.value = Array.from(skills).join(',');
    }
}

function setupFormValidation() {
    const form = document.getElementById('mentorEnrollForm');
    if (form) {
        form.addEventListener('submit', function(e) {
            const skillsHidden = document.getElementById('skillsHidden');
            
            if (!skillsHidden.value) {
                e.preventDefault();
                alert('Please add at least one skill');
                return false;
            }
            return true;
        });
    }
}
