# Frontend Architecture and Structure

## Overview
The frontend of the AI-Powered Job Application Tracker is designed with vanilla HTML, CSS, and modern JavaScript. It interacts with the backend platform via a centralized API fetch wrapper and follows a multi-page architecture.

## Technologies Used
* **HTML5:** Semantic architecture for layout and components.
* **Vanilla CSS (CSS3):** Defines the styling, flexbox grids, component UI and high-contrast dual-theme structure (Light/Dark modes).
* **Vanilla JS (ES6+):** Provides DOM manipulation, authentication states, form handling, and API integration. No heavy frontend frameworks (like React or Angular) are used to keep the system lightweight and fast.
* **Nginx:** Primarily used as a reverse proxy web server to serve the static frontend assets and reverse proxy the backend API calls handling cross-origin abstractions.

## Directory Structure
```text
frontend/
├── css/             # Stylings
│   ├── base.css     # Global styles, variables, typography, default light/dark themes
│   ├── layout.css   # Navigation, sidebars, main layout skeleton
│   └── components.css # Specific module styling like cards, forms, loaders, modals
├── js/              # Application Logic
│   ├── api.js       # Central unified fetch wrapper and token passing
│   ├── auth.js      # Login, registration, token storage logic
│   ├── dashboard.js # Renders dashboard metrics and charts
│   ├── applications.js # CRUD operations for rendering applications table
│   └── theme.js     # Light/Dark mode toggling logic
├── index.html       # Login page
├── register.html    # Registration page
├── dashboard.html   # Main Dashboard
├── applications.html# Applications tracker list page
├── ats-tool.html    # ATS Simulation Dashboard
└── insights.html    # AI Insights Analysis Dashboard
```

## How It's Connected
1. **API Interfacing (`api.js`):** The frontend relies heavily on JWT (JSON Web Tokens). When a user logs in, the backend sends a JWT which the frontend stores in `localStorage`. 
2. **Centralized Requests:** All subsequent API calls sent from the frontend use the `api.js` wrapper wrapper to inject the Bearer token into HTTP headers.
3. **Nginx Reverse Proxy:** Instead of placing explicit ports (like `http://localhost:8080/api/`), the frontend uses relative URLs (e.g., `/api/applications`). Nginx catches the `/api/` prefix and transparently routes the request to the Spring Boot backend container.

## Key Code Snippets

### 1. Central API Wrapper (`frontend/js/api.js`)
This wrapper passes the JWT Token automatically and handles 401 unauthenticated errors.

```javascript
// Central fetch wrapper — uses relative URLs so Nginx proxies correctly
function getToken() {
  return localStorage.getItem('jwt_token');
}

async function apiFetch(endpoint, options = {}) {
  const token = getToken();
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  };

  // Inject authentication header
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  try {
    const response = await fetch(endpoint, { ...options, headers });

    // Force logout and redirect if unauthorized
    if (response.status === 401 && !endpoint.includes('/api/auth/')) {
      localStorage.removeItem('jwt_token');
      window.location.href = '/index.html';
      return { ok: false, status: 401, data: null };
    }

    const contentType = response.headers.get('content-type');
    if (contentType && contentType.includes('application/json')) {
      return { ok: response.ok, status: response.status, data: await response.json() };
    } else {
      const text = await response.text();
      return { ok: response.ok, status: response.status, data: text };
    }
  } catch (err) {
    console.error('API fetch error:', err);
    return { ok: false, status: 0, data: null };
  }
}
window.apiFetch = apiFetch;
```

### 2. Loading Data within the Dashboard
Pages listen for the `DOMContentLoaded` event and fetch their respective data securely using the api.js interface.

```javascript
document.addEventListener('DOMContentLoaded', async () => {
    // Check auth
    if (!getToken()) {
        window.location.href = '/index.html';
        return;
    }
    
    // Fetch user dashboard metrics
    const response = await apiFetch('/api/applications');
    if (response.ok) {
        renderApplicationsTable(response.data);
    } else {
        alert('Failed to load applications context.');
    }
});
```
