const API_BASE = '/api/v1';

class ApiError extends Error {
    constructor(status, code, message, path) { super(message || 'API error'); this.status = status; this.code = code; this.path = path; this.name = 'ApiError'; }
}

function getToken() { const token = sessionStorage.getItem('accessToken'); return token ? `Bearer ${token}` : null; }

async function apiRequest(endpoint, options = {}) {
    const url = endpoint.startsWith('http') ? endpoint : `${API_BASE}${endpoint}`;
    const isFormData = options.body instanceof FormData;
    const headers = { ...(isFormData ? {} : { 'Content-Type': 'application/json' }), ...(options.headers || {}) };
    const token = getToken();
    if (token) headers.Authorization = token;
    const response = await fetch(url, { ...options, headers });
    if (response.status === 401 && endpoint !== '/auth/refresh' && sessionStorage.getItem('refreshToken') && !options._retry) {
        if (await refreshAccessToken()) return apiRequest(endpoint, { ...options, _retry: true });
    }
    if (response.status === 401) { handleUnauthorized(); throw new ApiError(401, 'UNAUTHORIZED', 'Сессия истекла. Войдите снова.', url); }
    const contentType = response.headers.get('content-type') || '';
    const data = contentType.includes('application/json') ? await response.json() : await response.text();
    if (!response.ok) {
        const fallback = response.status === 403 ? 'У вас нет доступа к этому ресурсу.' : `Ошибка ${response.status}`;
        throw new ApiError(response.status, data?.code || 'HTTP_ERROR', data?.message || fallback, url);
    }
    return data;
}

const api = {
    get: (endpoint) => apiRequest(endpoint, { method: 'GET' }),
    post: (endpoint, body) => apiRequest(endpoint, { method: 'POST', body: JSON.stringify(body) }),
    put: (endpoint, body) => apiRequest(endpoint, { method: 'PUT', body: JSON.stringify(body) }),
    patch: (endpoint, body) => apiRequest(endpoint, { method: 'PATCH', body: JSON.stringify(body) }),
    delete: (endpoint) => apiRequest(endpoint, { method: 'DELETE' }),
    upload: (endpoint, formData) => apiRequest(endpoint, { method: 'POST', body: formData })
};

async function refreshAccessToken() {
    const refreshToken = sessionStorage.getItem('refreshToken');
    if (!refreshToken) return false;
    try {
        const response = await fetch(`${API_BASE}/auth/refresh`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ refreshToken }) });
        if (!response.ok) return false;
        const data = await response.json();
        setAuthData(data.accessToken, data.refreshToken || refreshToken, data.user || getCurrentUser());
        return true;
    } catch (_) { return false; }
}

function handleUnauthorized() { clearAuthData(); if (!['/auth/login', '/auth/register', '/auth/mfa'].includes(window.location.pathname)) window.location.href = '/auth/login?session=expired'; }
function showToast(message, type = 'info') { const toast = document.getElementById('toast'); const msg = document.getElementById('toast-message'); if (!toast || !msg) return; msg.textContent = message; toast.className = `toast toast-${type}`; toast.classList.remove('hidden'); window.setTimeout(() => toast.classList.add('hidden'), 5000); }
function formatDate(value) { if (!value) return '-'; const date = new Date(value); return Number.isNaN(date.getTime()) ? value : date.toLocaleString('ru-RU', { dateStyle: 'short', timeStyle: 'short' }); }
function showAlert(id, message, type = 'error') { const container = document.getElementById(id); if (!container) return showToast(message, type); const alert = document.createElement('div'); alert.className = `alert alert-${type}`; alert.setAttribute('role', 'alert'); alert.textContent = message; container.replaceChildren(alert); }
function clearAlert(id) { document.getElementById(id)?.replaceChildren(); }
function escapeHtml(text) { const div = document.createElement('div'); div.textContent = text ?? ''; return div.innerHTML; }
function setAuthData(accessToken, refreshToken, user) { if (accessToken) sessionStorage.setItem('accessToken', accessToken); if (refreshToken) sessionStorage.setItem('refreshToken', refreshToken); if (user) sessionStorage.setItem('user', JSON.stringify(user)); }
function clearAuthData() { ['accessToken', 'refreshToken', 'user', 'mfa_challenge'].forEach((key) => sessionStorage.removeItem(key)); }
function getCurrentUser() { try { return JSON.parse(sessionStorage.getItem('user') || 'null'); } catch (_) { return null; } }
function isAuthenticated() { return Boolean(sessionStorage.getItem('accessToken')); }
function hasRole(role) { const user = getCurrentUser(); return Boolean(user?.roles?.includes(role)); }
function logout() { const request = sessionStorage.getItem('refreshToken') ? api.post('/auth/logout', { refreshToken: sessionStorage.getItem('refreshToken') }).catch(() => {}) : Promise.resolve(); request.finally(() => { clearAuthData(); window.location.href = '/auth/login'; }); }
