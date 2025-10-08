document.addEventListener('DOMContentLoaded', function() {
    const sortDropdown = document.getElementById('sortOption');
    
    if (sortDropdown) {
        sortDropdown.addEventListener('change', function() {
            sortMentors(this.value);
        });
    }
});

function mergeSort(arr, compareFn) {
    if (arr.length <= 1) return arr;

    const mid = Math.floor(arr.length / 2);
    const left = arr.slice(0, mid);
    const right = arr.slice(mid);

    return merge(
        mergeSort(left, compareFn),
        mergeSort(right, compareFn),
        compareFn
    );
}

function merge(left, right, compareFn) {
    let result = [];
    let leftIndex = 0;
    let rightIndex = 0;

    while (leftIndex < left.length && rightIndex < right.length) {
        if (compareFn(left[leftIndex], right[rightIndex]) <= 0) {
            result.push(left[leftIndex]);
            leftIndex++;
        } else {
            result.push(right[rightIndex]);
            rightIndex++;
        }
    }

    return result.concat(left.slice(leftIndex)).concat(right.slice(rightIndex));
}

function getRating(mentorCard) {
    const ratingText = mentorCard.querySelector('.rating-count').textContent;
    return parseFloat(ratingText.replace(/[()]/g, ''));
}

function sortMentors(sortOption) {
    const mentorsGrid = document.querySelector('.mentors-grid');
    const mentorCards = Array.from(document.querySelectorAll('.mentor-card'));

    let compareFn;
    switch(sortOption) {
        case 'nameAsc':
        case 'name-asc':
            compareFn = (a, b) => a.querySelector('h3').textContent
                .localeCompare(b.querySelector('h3').textContent);
            break;
        case 'nameDesc':
        case 'name-desc':
            compareFn = (a, b) => b.querySelector('h3').textContent
                .localeCompare(a.querySelector('h3').textContent);
            break;
        case 'ratingAsc':
        case 'rating-asc':
            compareFn = (a, b) => getRating(a) - getRating(b);
            break;
        case 'ratingDesc':
        case 'rating-desc':
            compareFn = (a, b) => getRating(b) - getRating(a);
            break;
        default:
            return;
    }

    // Apply merge sort
    const sortedCards = mergeSort(mentorCards, compareFn);
    
    // Clear and re-append sorted cards
    mentorsGrid.innerHTML = '';
    sortedCards.forEach(card => mentorsGrid.appendChild(card));
}