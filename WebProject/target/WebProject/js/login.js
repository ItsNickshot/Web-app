// js/login.js
document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('loginForm');
    const usernameInput = document.getElementById('username');
    const passwordInput = document.getElementById('password');
    const messageDiv = document.getElementById('message');

    form.addEventListener('submit', async (event) => {
        event.preventDefault();

        const username = usernameInput.value.trim();
        const password = passwordInput.value.trim();

        messageDiv.textContent = '';
        messageDiv.classList.remove('success-message', 'error-message');

        // Validation: Username and password must be specified
        if (!username || !password) {
            messageDiv.textContent = 'Please enter both username and password.';
            messageDiv.classList.add('error-message');
            return;
        }

        try {
            const response = await fetch('/WebProject/LoginServlet', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    username: username,
                    password: password
                })
            });

            const result = await response.json();

            if (response.ok) {
                // Login successful, redirect to Main Menu (or a dashboard)
                window.location.href = 'mainMenu.html'; // Or a JSP page for dynamic content
            } else {
                messageDiv.textContent = result.message || 'Login failed. Please check your credentials.';
                messageDiv.classList.add('error-message');
            }
        } catch (error) {
            console.error('Error:', error);
            messageDiv.textContent = 'An error occurred during login.';
            messageDiv.classList.add('error-message');
        }
    });
});