/* ===== IAM Platform API Client ===== */
const API_BASE = '/api/v1';

class ApiError extends Error {
    constructor(status, code, message, path) {
        super(message || 'API error');
        this.status = status;
        this.code = code;
        this.path = path;
        this.name = 'ApiError';
    }
}

async function getToken() {
    const token = sessionStorage.getItem('accessToken');
    return token ? `Bearer ${token}` : null;
}

async function apiRequest(endpoint, options = {}) {
    const url = endpoint.startsWith('http') ? endpoint : `${API_BASE}${endpoint}`;
    const headers = {
        'Content-Type': 'application/json',
        ...options.headers,
    };

    const token = await getToken();
    if (token) {
        headers['Authorization'] = token;
    }

    const config = {
        ...options,
        headers,
    };

    try {
        const response = await fetch(url, config);

        if (response.status === 401) {
            handleUnauthorized();
            throw new ApiError(401, 'UNAUTHORIZED', 'Сессия истекла. Войдите снова.', url);
        }

        if (response.status === 403) {
            throw new ApiError(403, 'ACCESS_DENIED', 'У вас нет доступа к этому ресурсу.', url);
        }

        const contentType = response.headers.get('content-type') || '';
        let data = null;
        if (contentType.includes('application/json')) {
            data = await response.json();
        } else {
            data = await response.text();
        }

        if (!response.ok) {
            throw new ApiError(
                response.status,
                data && data.code ? data.code : 'HTTP_ERROR',
                data && data.message ? data.message : `Ошибка ${response.status}`,
                url
            );
        }

        return data;
    } catch (error) {
        if (error instanceof ApiError) throw error;
        throw new ApiError(0, 'NETWORK_ERROR', error.message || 'Сеть недоступна. Попробуйте позже.', url);
    }
}

const api = {
    get: (endpoint) => apiRequest(endpoint, { method: 'GET' }),
    post: (endpoint, body) => apiRequest(endpoint, { method: 'POST', body: JSON.stringify(body) }),
    put: (endpoint, body) => apiRequest(endpoint, { method: 'PUT', body: JSON.stringify(body) }),
    patch: (endpoint, body) => apiRequest(endpoint, { method: 'PATCH', body: JSON.stringify(body) }),
    delete: (endpoint) => apiRequest(endpoint, { method: 'DELETE' }),
};

function handleUnauthorized() {
    sessionStorage.removeItem('accessToken');
    sessionStorage.removeItem('refreshToken');
    sessionStorage.removeItem('user');
    if (window.location.pathname !== '/auth/login' && window.location.pathname !== '/auth/register') {
        window.location.href = '/auth/login?session=expired';
    }
}

function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    const msgEl = document.getElementById('toast-message');
    if (!toast || !msgEl) return;
    msgEl.textContent = message;
    toast.className = `toast ${type === 'error' ? 'toast-error' : type === 'success' ? 'toast-success' : 'toast-info'}`;
    toast.classList.remove('hidden');
    setTimeout(() => toast.classList.add('hidden'), 5000);
    document.getElementById('toast-close')?.addEventListener('click', () => toast.classList.add('hidden'), { once: true });
}

function formatDate(isoString) {
    if (!isoString) return '-';
    try {
        return new Date(isoString).toLocaleString('ru-RU', {
            day: '2-digit',
            month: '2-digit',
            year: 'numeric',
            hour: '2-digit',
            minute: '2-digit',
        });
    } catch (e) {
        return isoString;
    }
}

function showAlert(containerId, message, type = 'error') {
    const container = document.getElementById(containerId);
    if (!container) {
        showToast(message, type);
        return;
    }
    container.innerHTML = `
        <div class="alert alert-${type}" role="alert">${escapeHtml(message)}</div>
    `;
    container.scrollIntoView({ behavior: 'smooth', block: 'center' });
}

function clearAlert(containerId) {
    const container = document.getElementById(containerId);
    if (container) container.innerHTML = '';
}

function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

function setAuthData(accessToken, refreshToken, user) {
    sessionStorage.setItem('accessToken', accessToken);
    sessionStorage.setItem('refreshToken', refreshToken);
    sessionStorage.setItem('user', JSON.stringify(user));
}

function clearAuthData() {
    sessionStorage.removeItem('accessToken');
    sessionStorage.removeItem('refreshToken');
    sessionStorage.removeItem('user');
}

function getCurrentUser() {
    const raw = sessionStorage.getItem('user');
    return raw ? JSON.parse(raw) : null;
}

function isAuthenticated() {
    return !!sessionStorage.getItem('accessToken');
}

function hasRole(role) {
    const user = getCurrentUser();
    return user && user.roles && user.roles.includes(role);
}