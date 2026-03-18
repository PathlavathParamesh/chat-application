const API_URL = 'http://localhost:8080/api';

document.getElementById('registerForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    
    const username = document.getElementById('username').value;
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const errorDiv = document.getElementById('errorMessage');
    const registerBtn = document.getElementById('registerBtn');
    
    // Hide error message
    errorDiv.classList.add('hidden');
    
    // Disable button and show loading
    registerBtn.disabled = true;
    registerBtn.innerHTML = '<span class="loading"></span> Creating account...';
    
    try {
        const response = await fetch(`${API_URL}/auth/register`, {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ username, email, password }),
        });
        
        if (response.ok) {
            const data = await response.json();
            
            // Show success and redirect to login
            alert('Account created successfully! Please login.');
            window.location.href = '/login.html';
        } else {
            const error = await response.json();
            errorDiv.textContent = error.error || 'Registration failed. Please try again.';
            errorDiv.classList.remove('hidden');
        }
    } catch (error) {
        console.error('Registration error:', error);
        errorDiv.textContent = 'Network error. Please check your connection.';
        errorDiv.classList.remove('hidden');
    } finally {
        registerBtn.disabled = false;
        registerBtn.textContent = 'Create Account';
    }
});

// Check if already logged in
window.addEventListener('load', () => {
    const token = localStorage.getItem('token');
    if (token) {
        window.location.href = '/index.html';
    }
});
