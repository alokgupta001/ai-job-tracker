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

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  try {
    const response = await fetch(endpoint, {
      ...options,
      headers
    });

    // Only redirect on 401 for non-auth endpoints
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
