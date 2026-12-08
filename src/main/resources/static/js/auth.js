/* ===== Auth page handlers ===== */
document.addEventListener('DOMContentLoaded', () => {
    const navToggle = document.getElementById('navbar-toggle');
    const navMenu = document.getElementById('navbar-menu');
    const currentPath = window.location.pathname;
    navMenu?.querySelectorAll('a[href]').forEach((link) => {
        const targetPath = new URL(link.href, window.location.origin).pathname;
        const isDashboard = targetPath === '/dashboard' && currentPath.endsWith('/dashboard');
        const isAssignmentDetail = targetPath === '/student/assignments' && currentPath.startsWith('/student/assignment/');
        if (targetPath === currentPath || isDashboard || isAssignmentDetail) {
            link.setAttribute('aria-current', 'page');
        }
    });
    navToggle?.addEventListener('click', () => {
        const isOpen = navMenu?.classList.toggle('open') || false;
        navToggle.setAttribute('aria-expanded', String(isOpen));
    });
    navMenu?.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => {
        navMenu.classList.remove('open');
        navToggle?.setAttribute('aria-expanded', 'false');
    }));
    document.querySelectorAll('.btn-logout, [data-logout]').forEach((button) => button.addEventListener('click', (event) => { event.preventDefault(); logout(); }));
    const logoutWarning = sessionStorage.getItem('logoutWarning');
    if (logoutWarning) {
        sessionStorage.removeItem('logoutWarning');
        showAlert('login-alert', `Вы вышли локально, но сервер не подтвердил завершение сессии: ${logoutWarning}`, 'warning');
    }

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
                    sessionStorage.setItem('mfa_username', username);
                    window.location.href = `/auth/mfa?username=${encodeURIComponent(username)}`;
                    return;
                }

                setAuthData(data.accessToken, data.refreshToken, data.user || { username });
                sessionStorage.removeItem('mfa_username');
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
            const username = sessionStorage.getItem('mfa_username') || new URLSearchParams(window.location.search).get('username');

            try {
                if (!/^\d{6,8}$/.test(code) || !username) throw new Error('Введите код MFA длиной от 6 до 8 цифр.');
                const data = await api.post('/auth/mfa/verify', { username, code });
                setAuthData(data.accessToken, data.refreshToken, data.user || { username });
                sessionStorage.removeItem('mfa_username');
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

    const setupMode = new URLSearchParams(window.location.search).get('setup') === 'true';
    const setupSection = document.getElementById('mfa-setup-section');
    const loginSection = document.getElementById('mfa-login-section');
    if (setupSection && loginSection && setupMode) {
        if (!isAuthenticated()) {
            window.location.href = '/auth/login';
            return;
        }

        loginSection.classList.add('hidden');
        setupSection.classList.remove('hidden');
        document.getElementById('mfa-page-title').textContent = 'Настройка MFA';
        document.getElementById('mfa-page-description').textContent = 'Подключите приложение-аутентификатор и подтвердите код.';
        document.getElementById('mfa-login-link').classList.add('hidden');
        document.getElementById('mfa-profile-link').classList.remove('hidden');

        const setupButton = document.getElementById('mfa-setup-start');
        const setupDetails = document.getElementById('mfa-setup-details');
        setupButton.addEventListener('click', async () => {
            setupButton.disabled = true;
            clearAlert('mfa-alert');
            try {
                const setup = await api.post('/auth/mfa/setup');
                if (!setup.secret || !setup.qrCodeUrl) {
                    throw new Error('Сервер не вернул данные для настройки MFA.');
                }
                document.getElementById('mfa-secret').textContent = setup.secret;
                document.getElementById('mfa-provisioning-uri').value = setup.qrCodeUrl;
                setupDetails.classList.remove('hidden');
            } catch (error) {
                showAlert('mfa-alert', error.message || 'Не удалось начать настройку MFA.');
            } finally {
                setupButton.disabled = false;
            }
        });

        const setupForm = document.getElementById('mfa-setup-form');
        setupForm.addEventListener('submit', async (event) => {
            event.preventDefault();
            const button = setupForm.querySelector('button[type="submit"]');
            const code = document.getElementById('mfa-setup-code').value.trim();
            const username = getCurrentUser()?.username;
            if (!username || !/^\d{6,8}$/.test(code)) {
                showAlert('mfa-alert', 'Проверьте имя пользователя и код MFA длиной от 6 до 8 цифр.');
                return;
            }

            button.disabled = true;
            try {
                await api.post('/auth/mfa/verify', { username, code });
                showAlert('mfa-alert', 'MFA подтверждена. Настройка завершена.', 'success');
                setTimeout(() => { window.location.href = '/profile'; }, 1000);
            } catch (error) {
                showAlert('mfa-alert', error.message || 'Не удалось подтвердить MFA.');
            } finally {
                button.disabled = false;
            }
        });
    }

    // Auto-redirect if already authenticated on auth pages
    const authPages = ['/auth/login', '/auth/register'];
    if (isAuthenticated() && authPages.includes(window.location.pathname)) {
        window.location.href = '/dashboard';
    }
});
