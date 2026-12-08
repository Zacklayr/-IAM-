const API_BASE = '/api';

class ApiError extends Error {
    constructor(status, code, message, path) {
        super(message || 'API error');
        this.status = status;
        this.code = code;
        this.path = path;
        this.name = 'ApiError';
    }
}

let refreshPromise = null;

function getToken() {
    const token = sessionStorage.getItem('accessToken');
    return token ? `Bearer ${token}` : null;
}

function getCookie(name) {
    const prefix = `${name}=`;
    const cookie = document.cookie.split(';').map((part) => part.trim()).find((part) => part.startsWith(prefix));
    return cookie ? decodeURIComponent(cookie.slice(prefix.length)) : null;
}

function getCsrfToken() {
    return getCookie('XSRF-TOKEN') || document.querySelector('input[name="_csrf"]')?.value || null;
}

function isPublicAuthRequest(path) {
    return ['/auth/login', '/auth/register', '/auth/mfa/verify'].some((suffix) => path.endsWith(suffix));
}

async function readResponseData(response) {
    if (response.status === 204) return null;
    const contentType = response.headers.get('content-type') || '';
    return contentType.includes('application/json') ? response.json() : response.text();
}

function errorFromResponse(response, data, path) {
    const fallback = response.status === 403
        ? 'У вас нет доступа к этому ресурсу.'
        : `Ошибка ${response.status}`;
    return new ApiError(
        response.status,
        data && typeof data === 'object' ? data.code || 'HTTP_ERROR' : 'HTTP_ERROR',
        data && typeof data === 'object' ? data.message || fallback : data || fallback,
        path
    );
}

async function apiRequest(endpoint, options = {}) {
    const url = endpoint.startsWith('http')
        ? endpoint
        : `${API_BASE}${endpoint.startsWith('/') ? endpoint : `/${endpoint}`}`;
    const requestUrl = new URL(url, window.location.origin);
    const method = (options.method || 'GET').toUpperCase();
    const isFormData = options.body instanceof FormData;
    const headers = new Headers(options.headers || {});
    if (options.body !== undefined && !isFormData && !headers.has('Content-Type')) {
        headers.set('Content-Type', 'application/json');
    }
    const token = getToken();
    if (token) headers.set('Authorization', token);
    if (!['GET', 'HEAD', 'OPTIONS'].includes(method)) {
        const csrfToken = getCsrfToken();
        if (csrfToken) headers.set('X-XSRF-TOKEN', csrfToken);
    }

    const { _retry, ...fetchOptions } = options;
    const response = await fetch(requestUrl, {
        ...fetchOptions,
        method,
        headers,
        credentials: 'same-origin'
    });

    const publicAuthRequest = isPublicAuthRequest(requestUrl.pathname);
    if (
        response.status === 401 &&
        !requestUrl.pathname.endsWith('/auth/refresh') &&
        !publicAuthRequest &&
        sessionStorage.getItem('refreshToken') &&
        !_retry
    ) {
        if (await refreshAccessToken()) {
            return apiRequest(endpoint, { ...options, _retry: true });
        }
    }

    if (response.status === 401 && !publicAuthRequest) {
        handleUnauthorized();
        throw new ApiError(401, 'UNAUTHORIZED', 'Сессия истекла. Войдите снова.', requestUrl.pathname);
    }

    const data = await readResponseData(response);
    if (!response.ok) throw errorFromResponse(response, data, requestUrl.pathname);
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

async function performRefresh() {
    const refreshToken = sessionStorage.getItem('refreshToken');
    if (!refreshToken) return false;
    const headers = new Headers({ 'Content-Type': 'application/json' });
    const csrfToken = getCsrfToken();
    if (csrfToken) headers.set('X-XSRF-TOKEN', csrfToken);

    const response = await fetch(`${API_BASE}/auth/refresh`, {
        method: 'POST',
        headers,
        credentials: 'same-origin',
        body: JSON.stringify({ refreshToken })
    });
    const data = await readResponseData(response);
    if (response.status === 401) return false;
    if (!response.ok) throw errorFromResponse(response, data, '/api/auth/refresh');
    if (!data || !data.accessToken) {
        throw new ApiError(502, 'INVALID_REFRESH_RESPONSE', 'Сервер не вернул новый токен доступа.', '/api/auth/refresh');
    }
    setAuthData(data.accessToken, data.refreshToken || refreshToken, data.user || getCurrentUser());
    return true;
}

function refreshAccessToken() {
    if (!refreshPromise) {
        refreshPromise = performRefresh().finally(() => {
            refreshPromise = null;
        });
    }
    return refreshPromise;
}

function handleUnauthorized() {
    clearAuthData();
    if (!['/auth/login', '/auth/register', '/auth/mfa'].includes(window.location.pathname)) {
        window.location.href = '/auth/login?session=expired';
    }
}

function showToast(message, type = 'info') {
    const toast = document.getElementById('toast');
    const msg = document.getElementById('toast-message');
    if (!toast || !msg) return;
    msg.textContent = message;
    toast.className = `toast toast-${type}`;
    toast.classList.remove('hidden');
    window.setTimeout(() => toast.classList.add('hidden'), 5000);
}

function formatDate(value) {
    if (!value) return '-';
    const date = new Date(value);
    return Number.isNaN(date.getTime()) ? value : date.toLocaleString('ru-RU', { dateStyle: 'short', timeStyle: 'short' });
}

function showAlert(id, message, type = 'error') {
    const container = document.getElementById(id);
    if (!container) return showToast(message, type);
    const alert = document.createElement('div');
    alert.className = `alert alert-${type}`;
    alert.setAttribute('role', 'alert');
    alert.textContent = message;
    container.replaceChildren(alert);
}

function clearAlert(id) {
    document.getElementById(id)?.replaceChildren();
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text ?? '';
    return div.innerHTML;
}

function setAuthData(accessToken, refreshToken, user) {
    if (accessToken) sessionStorage.setItem('accessToken', accessToken);
    if (refreshToken) sessionStorage.setItem('refreshToken', refreshToken);
    if (user) sessionStorage.setItem('user', JSON.stringify(user));
}

function clearAuthData() {
    ['accessToken', 'refreshToken', 'user', 'mfa_username'].forEach((key) => sessionStorage.removeItem(key));
}

function getCurrentUser() {
    try {
        return JSON.parse(sessionStorage.getItem('user') || 'null');
    } catch (error) {
        sessionStorage.removeItem('user');
        return null;
    }
}

function isAuthenticated() {
    return Boolean(sessionStorage.getItem('accessToken'));
}

function hasRole(role) {
    const user = getCurrentUser();
    return Boolean(user?.roles?.some((userRole) => userRole === role || userRole === `ROLE_${role}`));
}

async function logout() {
    const refreshToken = sessionStorage.getItem('refreshToken');
    const errors = [];
    const csrfToken = getCsrfToken();
    const headers = new Headers();
    const accessToken = getToken();
    if (accessToken) headers.set('Authorization', accessToken);
    if (csrfToken) headers.set('X-XSRF-TOKEN', csrfToken);

    if (refreshToken) {
        try {
            headers.set('Content-Type', 'application/json');
            const response = await fetch(`${API_BASE}/auth/logout`, {
                method: 'POST',
                headers,
                credentials: 'same-origin',
                body: JSON.stringify({ refreshToken })
            });
            const data = await readResponseData(response);
            if (!response.ok) throw errorFromResponse(response, data, '/api/auth/logout');
        } catch (error) {
            errors.push(error.message || 'Не удалось завершить refresh token.');
        }
    }

    try {
        const response = await fetch('/auth/logout', {
            method: 'POST',
            headers: csrfToken ? { 'X-XSRF-TOKEN': csrfToken } : {},
            credentials: 'same-origin'
        });
        if (!response.ok) {
            const data = await readResponseData(response);
            throw errorFromResponse(response, data, '/auth/logout');
        }
    } catch (error) {
        errors.push(error.message || 'Не удалось завершить серверную сессию.');
    }

    clearAuthData();
    if (errors.length) sessionStorage.setItem('logoutWarning', errors.join(' '));
    window.location.href = '/auth/login';
}
