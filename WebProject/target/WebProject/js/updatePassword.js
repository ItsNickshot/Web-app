// js/updatePassword.js
document.addEventListener('DOMContentLoaded', () => {
    const form = document.getElementById('passwordUpdateForm');
    const usernameInput = document.getElementById('username');
    const oldPasswordInput = document.getElementById('oldPassword');
    const newPasswordInput = document.getElementById('newPassword');
    const confirmNewPasswordInput = document.getElementById('confirmNewPassword');
    const messageDiv = document.getElementById('message');

    form.addEventListener('submit', async (event) => {
        event.preventDefault();

        const username = usernameInput.value;
        const oldPassword = oldPasswordInput.value;
        const newPassword = newPasswordInput.value;
        const confirmNewPassword = confirmNewPasswordInput.value;

        // Reset messages
        messageDiv.textContent = '';
        messageDiv.classList.remove('success-message', 'error-message');

        // Validation: New password must be the same in both fields
        if (newPassword !== confirmNewPassword) {
            messageDiv.textContent = 'New passwords do not match.';
            messageDiv.classList.add('error-message');
            return;
        }

        // Validation: New password must be different from existing one
        if (newPassword === oldPassword) {
            messageDiv.textContent = 'New password cannot be the same as the old password.';
            messageDiv.classList.add('error-message');
            return;
        }

        // Validation: New password must consist of letters and digits and length > 5
        const passwordRegex = /^(?=.*[0-9])(?=.*[a-zA-Z])([a-zA-Z0-9]{6,})$/;
        if (!passwordRegex.test(newPassword)) {
            messageDiv.textContent = 'New password must contain letters and digits, and be at least 6 characters long.';
            messageDiv.classList.add('error-message');
            return;
        }

        // If all validations pass, send data to servlet
        try {
            const response = await fetch('/WebProject/UpdatePasswordServlet', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({
                    username: username,
                    oldPassword: oldPassword,
                    newPassword: newPassword
                })
            });

            const result = await response.json();

            if (response.ok) {
                messageDiv.textContent = result.message;
                messageDiv.classList.add('success-message');
                form.reset(); // Clear the form on success
            } else {
                messageDiv.textContent = result.message;
                messageDiv.classList.add('error-message');
            }
        } catch (error) {
            console.error('Error:', error);
            messageDiv.textContent = 'An error occurred during password update.';
            messageDiv.classList.add('error-message');
        }
    });
});