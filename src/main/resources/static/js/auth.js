/* ===== Auth page handlers ===== */
document.addEventListener('DOMContentLoaded', () => {
    const navToggle = document.getElementById('navbar-toggle');
    const navMenu = document.getElementById('navbar-menu');
    navToggle?.addEventListener('click', () => navMenu?.classList.toggle('open'));
    document.querySelectorAll('.btn-logout, [data-logout]').forEach((button) => button.addEventListener('click', (event) => { event.preventDefault(); logout(); }));
    const loginForm = document.getElementById('login-form');
    const registerForm = document.getElementById('register-form');
    const mfaForm = document.getElementById('mfa-form');

    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = loginForm.querySelector('button[type="submit"]');
            const original = btn.textContent;
            btn.disabled = true;
            btn.textContent = 'Вход...';
            clearAlert('login-alert');

            const username = document.getElementById('username').value.trim();
            const password = document.getElementById('password').value;
            if (!username || !password) {
                btn.disabled = false;
                btn.textContent = original;
                showAlert('login-alert', 'Введите имя пользователя и пароль.', 'error');
                return;
            }

            try {
                const data = await api.post('/auth/login', { username, password });

                if (data.mfaRequired) {
                    sessionStorage.setItem('mfa_challenge', data.challengeId || '');
                    window.location.href = `/auth/mfa?challenge=${encodeURIComponent(data.challengeId || '')}&username=${encodeURIComponent(username)}`;
                    return;
                }

                setAuthData(data.accessToken, data.refreshToken, data.user || { username });
                showToast('Вход выполнен успешно', 'success');
                setTimeout(() => { window.location.href = '/dashboard'; }, 800);
            } catch (err) {
                btn.disabled = false;
                btn.textContent = original;
                showAlert('login-alert', err.message || 'Ошибка входа', 'error');
                showToast(err.message || 'Ошибка входа', 'error');
            }
        });
    }

    if (registerForm) {
        registerForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = registerForm.querySelector('button[type="submit"]');
            const original = btn.textContent;
            btn.disabled = true;
            btn.textContent = 'Регистрация...';
            clearAlert('register-alert');

            const payload = {
                username: document.getElementById('reg-username').value.trim(),
                email: document.getElementById('reg-email').value.trim(),
                password: document.getElementById('reg-password').value,
                firstName: document.getElementById('reg-first-name').value.trim(),
                lastName: document.getElementById('reg-last-name').value.trim(),
            };
            if (!registerForm.checkValidity()) {
                registerForm.reportValidity();
                btn.disabled = false;
                btn.textContent = original;
                return;
            }

            try {
                await api.post('/auth/register', payload);
                showToast('Регистрация успешна. Войдите в систему.', 'success');
                setTimeout(() => { window.location.href = '/auth/login'; }, 1200);
            } catch (err) {
                btn.disabled = false;
                btn.textContent = original;
                showAlert('register-alert', err.message || 'Ошибка регистрации', 'error');
                showToast(err.message || 'Ошибка регистрации', 'error');
            }
        });
    }

    if (mfaForm) {
        mfaForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const btn = mfaForm.querySelector('button[type="submit"]');
            const original = btn.textContent;
            btn.disabled = true;
            btn.textContent = 'Проверка...';
            clearAlert('mfa-alert');

            const code = document.getElementById('mfa-code').value.trim();
            const challengeId = sessionStorage.getItem('mfa_challenge') || new URLSearchParams(window.location.search).get('challenge');

            try {
                if (!/^\d{6}$/.test(code) || !challengeId) throw new Error('Введите 6-значный код MFA.');
                const data = await api.post('/auth/mfa/verify', { challengeId, code });
                setAuthData(data.accessToken, data.refreshToken, data.user || {});
                sessionStorage.removeItem('mfa_challenge');
                showToast('MFA подтверждён. Добро пожаловать.', 'success');
                setTimeout(() => { window.location.href = '/dashboard'; }, 800);
            } catch (err) {
                btn.disabled = false;
                btn.textContent = original;
                showAlert('mfa-alert', err.message || 'Неверный код MFA', 'error');
                showToast(err.message || 'Неверный код MFA', 'error');
            }
        });
    }

    // Auto-redirect if already authenticated on auth pages
    const authPages = ['/auth/login', '/auth/register'];
    if (isAuthenticated() && authPages.includes(window.location.pathname)) {
        window.location.href = '/dashboard';
    }
});
