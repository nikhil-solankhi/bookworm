const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api/v1';

export function getAuthToken() {
  return localStorage.getItem('bw_access_token');
}

export function getGuestToken() {
  return localStorage.getItem('bw_guest_token');
}

export function setAuthSession(authResponse) {
  if (authResponse?.accessToken) {
    localStorage.setItem('bw_access_token', authResponse.accessToken);
    localStorage.setItem('bw_refresh_token', authResponse.refreshToken || '');
    localStorage.setItem('bw_user', JSON.stringify(authResponse.user));
  }
}

export function clearAuthSession() {
  localStorage.removeItem('bw_access_token');
  localStorage.removeItem('bw_refresh_token');
  localStorage.removeItem('bw_user');
}

export function getStoredUser() {
  try {
    const raw = localStorage.getItem('bw_user');
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export async function apiRequest(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...(options.headers || {})
  };

  const token = getAuthToken();
  const guestToken = getGuestToken();
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  if (guestToken) {
    headers['X-Guest-Token'] = guestToken;
  }

  const res = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers
  });

  if (res.status === 204) {
    return null;
  }

  const text = await res.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = { detail: text };
    }
  }

  if (!res.ok) {
    const message = data?.detail || data?.message || data?.title || `Request failed (${res.status})`;
    const err = new Error(message);
    err.status = res.status;
    err.errorCode = data?.errorCode;
    err.fieldErrors = data?.errors;
    throw err;
  }

  return data;
}
