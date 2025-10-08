// Binary search implementation for strings (case-insensitive)
function binarySearch(sortedArr, target) {
    target = target.toLowerCase();
    let left = 0;
    let right = sortedArr.length - 1;

    while (left <= right) {
        const mid = Math.floor((left + right) / 2);
        const midValue = sortedArr[mid].toLowerCase();

        if (midValue.includes(target)) {
            return findAllMatches(sortedArr, target, mid);
        }
        
        if (midValue < target) {
            left = mid + 1;
        } else {
            right = mid - 1;
        }
    }
    
    return [];
}

// Find all partial matches around the found index
function findAllMatches(arr, target, foundIndex) {
    const matches = new Set();
    target = target.toLowerCase();
    
    // Check backwards
    let i = foundIndex;
    while (i >= 0 && arr[i].toLowerCase().includes(target)) {
        matches.add(arr[i]);
        i--;
    }
    
    // Check forwards
    i = foundIndex + 1;
    while (i < arr.length && arr[i].toLowerCase().includes(target)) {
        matches.add(arr[i]);
        i++;
    }
    
    return Array.from(matches);
}

function searchMentors(searchTerm, searchType) {
    if (!searchTerm.trim()) {
        showAllMentors();
        return;
    }

    const mentorCards = Array.from(document.querySelectorAll('.mentor-card'));
    
    // Create sorted arrays of names and skills
    const mentorData = mentorCards.map(card => ({
        card: card,
        name: card.querySelector('h3').textContent,
        skills: Array.from(card.querySelectorAll('.skills span')).map(span => span.textContent)
    }));

    let matchingMentors;
    
    switch(searchType) {
        case 'name':
            const sortedNames = mentorData.map(data => data.name).sort();
            const matchedNames = binarySearch(sortedNames, searchTerm);
            matchingMentors = mentorData.filter(data => matchedNames.includes(data.name));
            break;
            
        case 'skill':
            const sortedSkills = [...new Set(mentorData.flatMap(data => data.skills))].sort();
            const matchedSkills = binarySearch(sortedSkills, searchTerm);
            matchingMentors = mentorData.filter(data => 
                data.skills.some(skill => matchedSkills.includes(skill))
            );
            break;
            
        default: // 'all'
            const allNames = mentorData.map(data => data.name).sort();
            const allSkills = [...new Set(mentorData.flatMap(data => data.skills))].sort();
            const matchedAllNames = binarySearch(allNames, searchTerm);
            const matchedAllSkills = binarySearch(allSkills, searchTerm);
            matchingMentors = mentorData.filter(data => 
                matchedAllNames.includes(data.name) || 
                data.skills.some(skill => matchedAllSkills.includes(skill))
            );
    }

    // Show/hide mentor cards based on matches
    mentorCards.forEach(card => {
        if (matchingMentors.some(mentor => mentor.card === card)) {
            card.style.display = '';
        } else {
            card.style.display = 'none';
        }
    });
}

function showAllMentors() {
    document.querySelectorAll('.mentor-card').forEach(card => {
        card.style.display = '';
    });
}

// Initialize search functionality
document.addEventListener('DOMContentLoaded', function() {
    const searchInput = document.querySelector('.search-bar');
    const searchButton = document.querySelector('.search-button');
    const searchTypeDropdown = document.getElementById('searchType');

    if (searchInput && searchButton && searchTypeDropdown) {
        // Search on button click
        searchButton.addEventListener('click', () => {
            searchMentors(searchInput.value, searchTypeDropdown.value);
        });

        // Search on enter key
        searchInput.addEventListener('keyup', (e) => {
            if (e.key === 'Enter') {
                searchMentors(searchInput.value, searchTypeDropdown.value);
            }
        });

        // Real-time search (optional)
        searchInput.addEventListener('input', () => {
            searchMentors(searchInput.value, searchTypeDropdown.value);
        });
    }
});