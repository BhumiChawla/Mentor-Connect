document.addEventListener("DOMContentLoaded", () => {
    const container = document.getElementById('container');
    const registerBtn = document.getElementById('register');
    const loginBtn = document.getElementById('login');

    // By default, we want to show the login form first (no "active" class)
    // Only add active class if coming from a signup link or error
    const urlParams = new URLSearchParams(window.location.search);
    if (urlParams.has('signup') || document.referrer.includes('signup')) {
        if (container) {
            container.classList.add("active");
        }
    }

    if (registerBtn) {
        registerBtn.addEventListener('click', () => {
            if (container) {
                container.classList.add("active");
            }
        });
    }

    if (loginBtn) {
        loginBtn.addEventListener('click', () => {
            if (container) {
                container.classList.remove("active");
            }
        });
    }

    // Handle signup form submission
    const signupForm = document.querySelector('.sign-up form');
    if (signupForm) {
        signupForm.addEventListener('submit', function(e) {
            if (!validatePasswords()) {
                e.preventDefault();
            }
            // Form will submit to the backend since we're not using localStorage in JSP
        });
    }
});

function validatePasswords() {
    const passwordEl = document.getElementById('password');
    const confirmPasswordEl = document.getElementById('confirmPassword');
    const errorElement = document.getElementById('passwordError');
    
    const password = passwordEl ? passwordEl.value : '';
    const confirmPassword = confirmPasswordEl ? confirmPasswordEl.value : '';

    if (password !== confirmPassword) {
        if (errorElement) {
            errorElement.style.display = 'block';
        }
        return false;
    }

    if (errorElement) {
        errorElement.style.display = 'none';
    }
    return true;
}