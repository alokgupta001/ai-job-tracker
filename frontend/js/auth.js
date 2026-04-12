// Authentication logic
async function login(email, password) {
  try {
    const res = await apiFetch('/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password })
    });
    
    if (res.ok && res.data && res.data.token) {
      localStorage.setItem('jwt_token', res.data.token);
      window.location.href = '/dashboard.html';
      return { success: true };
    } else {
      const msg = res.data ? (res.data.error || res.data.message || 'Login failed') : 'Login failed';
      return { success: false, message: msg };
    }
  } catch (err) {
    console.error(err);
    return { success: false, message: 'Server error' };
  }
}

async function register(name, email, password) {
  try {
    const res = await apiFetch('/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ name, email, password })
    });
    
    if (res.ok && res.data && res.data.token) {
      localStorage.setItem('jwt_token', res.data.token);
      window.location.href = '/dashboard.html';
      return { success: true };
    } else {
      const msg = res.data ? (res.data.error || res.data.message || 'Registration failed') : 'Registration failed';
      return { success: false, message: msg };
    }
  } catch (err) {
    console.error(err);
    return { success: false, message: 'Server error' };
  }
}

function logout() {
  localStorage.removeItem('jwt_token');
  window.location.href = '/index.html';
}

function checkAuth() {
  const token = localStorage.getItem('jwt_token');
  const path = window.location.pathname;
  if (!token && path !== '/index.html' && path !== '/register.html' && path !== '/') {
    window.location.href = '/index.html';
  }
}

// Automatically check auth on protected pages
if (window.location.pathname !== '/index.html' && window.location.pathname !== '/register.html' && window.location.pathname !== '/') {
  checkAuth();
}

window.auth = { login, register, logout, checkAuth };
