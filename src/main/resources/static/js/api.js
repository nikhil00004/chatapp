/**
 * Small fetch wrapper shared by every page.
 * The backend uses session cookies for auth, so every request includes
 * credentials so the JSESSIONID cookie is sent along.
 */
const API_BASE = '/api';

async function apiRequest(path, options = {}) {
  const response = await fetch(API_BASE + path, {
    credentials: 'same-origin',
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });

  let data = null;
  try {
    data = await response.json();
  } catch (e) {
    // no body
  }

  if (!response.ok) {
    const message = (data && data.error) || `Request failed (${response.status})`;
    throw new Error(message);
  }
  return data;
}

const api = {
  register: (username, email, password) =>
    apiRequest('/auth/register', { method: 'POST', body: JSON.stringify({ username, email, password }) }),

  login: (usernameOrEmail, password) =>
    apiRequest('/auth/login', { method: 'POST', body: JSON.stringify({ usernameOrEmail, password }) }),

  logout: () => apiRequest('/auth/logout', { method: 'POST' }),

  me: () => apiRequest('/auth/me'),

  searchUsers: (q) => apiRequest('/users' + (q ? `?q=${encodeURIComponent(q)}` : '')),

  getUser: (id) => apiRequest(`/users/${id}`),

  getChats: () => apiRequest('/chats'),

  createChat: (otherUserId) =>
    apiRequest('/chats', { method: 'POST', body: JSON.stringify({ otherUserId }) }),

  getMessages: (chatId) => apiRequest(`/messages/${chatId}`),

  sendMessage: (chatId, message) =>
    apiRequest('/messages', { method: 'POST', body: JSON.stringify({ chatId, message }) }),

  deleteMessage: (messageId) => apiRequest(`/messages/${messageId}`, { method: 'DELETE' }),

  aiChat: (message) => apiRequest('/ai/chat', { method: 'POST', body: JSON.stringify({ message }) }),

  aiHistory: () => apiRequest('/ai/history'),

  aiClear: () => apiRequest('/ai/history', { method: 'DELETE' }),
};

/** Redirects to login.html if the current session isn't valid. Returns the user or null. */
async function requireAuth() {
  try {
    return await api.me();
  } catch (e) {
    window.location.href = 'login.html';
    return null;
  }
}

function escapeHtml(str) {
  const div = document.createElement('div');
  div.textContent = str ?? '';
  return div.innerHTML;
}

function formatTime(isoString) {
  if (!isoString) return '';
  const date = new Date(isoString);
  const now = new Date();
  const isToday = date.toDateString() === now.toDateString();
  if (isToday) {
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }
  return date.toLocaleDateString([], { month: 'short', day: 'numeric' });
}
