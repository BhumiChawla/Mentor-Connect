// Binary search implementation for strings (case-insensitive)
function binarySearch(arr, target) {
    target = target.toLowerCase();
    let matches = arr.filter(item => 
        item.toLowerCase().includes(target)
    );
    return matches;
}

function searchMentors() {
    const searchInput = document.getElementById('searchInput');
    const searchType = document.getElementById('searchType');
    const searchResults = document.getElementById('searchResults');
    const searchTerm = searchInput.value.trim();

    if (!searchTerm) {
        searchResults.innerHTML = '';
        searchResults.classList.remove('active');
        // Show all mentor cards when search is empty
        document.querySelectorAll('.mentor-card, .mentor-info').forEach(card => {
            card.style.display = '';
        });
        return;
    }

    // Convert HTMLCollection to Array and get mentor data
    const mentorCards = Array.from(document.querySelectorAll('.mentor-card, .mentor-info'));
    const mentorData = mentorCards.map(card => {
        const nameElement = card.querySelector('h3, .mentor-name, .name');
        const skillElements = card.querySelectorAll('.skills span, .expertise, .mentor-skills span');
        const linkElement = card.querySelector('a[href*="/mentor/"]') || card.closest('a[href*="/mentor/"]');
        
        return {
            name: nameElement ? nameElement.textContent.trim() : '',
            skills: Array.from(skillElements).map(span => span.textContent.trim()),
            link: linkElement ? linkElement.href : '#',
            element: card
        };
    });

    console.log('Mentor data:', mentorData); // Debug log

    let matches = [];
    if (searchType.value === 'name') {
        const names = mentorData.map(data => data.name);
        const matchedNames = binarySearch(names, searchTerm);
        console.log('Matched names:', matchedNames); // Debug log
        matches = mentorData.filter(data => matchedNames.includes(data.name));
    } else {
        // Search in skills
        const allSkills = Array.from(new Set(mentorData.flatMap(data => data.skills))).sort();
        const matchedSkills = binarySearch(allSkills, searchTerm);
        console.log('Matched skills:', matchedSkills); // Debug log
        matches = mentorData.filter(data => 
            data.skills.some(skill => matchedSkills.includes(skill))
        );
    }

    console.log('Matches found:', matches); // Debug log

    // Update results dropdown and mentor cards visibility
    searchResults.innerHTML = '';
    
    // Hide all mentor cards first
    mentorCards.forEach(card => {
        card.style.display = 'none';
    });

    if (matches.length > 0) {
        matches.forEach(match => {
            // Show matching mentor card
            match.element.style.display = '';
            
            // Add to dropdown
            const div = document.createElement('div');
            div.className = 'search-result-item';
            div.innerHTML = `
                <div>
                    <div class="name">${match.name}</div>
                    <div class="skills">${match.skills.join(', ')}</div>
                </div>
            `;
            div.addEventListener('click', () => {
                window.location.href = match.link;
            });
            searchResults.appendChild(div);
        });
        searchResults.classList.add('active');
    } else {
        // No results found
        const noResults = document.createElement('div');
        noResults.className = 'search-result-item';
        noResults.innerHTML = '<div class="name">No results found</div>';
        searchResults.appendChild(noResults);
        searchResults.classList.add('active');
    }
}

// Initialize search functionality
document.addEventListener('DOMContentLoaded', () => {
    const searchInput = document.getElementById('searchInput');
    const searchType = document.getElementById('searchType');
    const searchResults = document.getElementById('searchResults');

    if (!searchInput || !searchType || !searchResults) {
        console.error('Search elements not found');
        return;
    }

    // Handle clicks outside of search results to close dropdown
    document.addEventListener('click', (e) => {
        if (!searchResults.contains(e.target) && !searchInput.contains(e.target)) {
            searchResults.classList.remove('active');
        }
    });

    // Search input event listeners
    searchInput.addEventListener('input', () => {
        searchMentors();
    });

    searchInput.addEventListener('click', () => {
        if (searchInput.value.trim()) {
            searchMentors();
        }
    });

    // Search type change
    searchType.addEventListener('change', () => {
        if (searchInput.value.trim()) {
            searchMentors();
        }
    });
});
