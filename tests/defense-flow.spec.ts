import { test, expect } from '@playwright/test';

test('registration login dashboard and logout flow', async ({ page }) => {
  const suffix = Date.now().toString();
  const username = `pw${suffix}`;
  const password = 'Password123';

  await page.goto('/auth/register');
  await page.getByLabel('Имя', { exact: true }).fill('Defense');
  await page.getByLabel('Фамилия').fill('Student');
  await page.getByLabel('Имя пользователя').fill(username);
  await page.getByLabel('Электронная почта').fill(`${username}@example.com`);
  await page.getByLabel('Пароль').fill(password);
  await page.getByRole('button', { name: 'Зарегистрироваться' }).click();
  await expect(page).toHaveURL(/\/auth\/login/);

  await page.getByLabel('Имя пользователя').fill(username);
  await page.getByLabel('Пароль').fill(password);
  await page.getByRole('button', { name: 'Войти' }).click();
  await expect(page).toHaveURL(/\/student\/dashboard/, { timeout: 15_000 });
  await expect(page.getByRole('heading', { name: 'Дашборд студента' })).toBeVisible();
});

test('invalid login does not create an authenticated session', async ({ page }) => {
  await page.goto('/auth/login');
  await page.getByLabel('Имя пользователя').fill('missing-user');
  await page.getByLabel('Пароль').fill('WrongPassword123');
  await page.getByRole('button', { name: 'Войти' }).click();
  await expect(page.locator('#login-alert')).toBeVisible();
  await expect(page).toHaveURL(/\/auth\/login/);
});

test('demo teacher opens the teacher dashboard', async ({ page }) => {
  await page.goto('/auth/login');
  await page.getByLabel('Имя пользователя').fill('teacher');
  await page.getByLabel('Пароль').fill('Demo1234');
  await page.getByRole('button', { name: 'Войти' }).click();
  await expect(page).toHaveURL(/\/teacher\/dashboard/, { timeout: 15_000 });
  await expect(page.getByRole('heading', { name: 'Дашборд преподавателя' })).toBeVisible();
});

test('demo student opens populated student dashboard', async ({ page }) => {
  await page.goto('/auth/login');
  await page.getByLabel('Имя пользователя').fill('student');
  await page.getByLabel('Пароль').fill('Demo1234');
  await page.getByRole('button', { name: 'Войти' }).click();
  await expect(page).toHaveURL(/\/student\/dashboard/, { timeout: 15_000 });
  await expect(page.getByRole('heading', { name: 'Дашборд студента' })).toBeVisible();
});

test('demo admin and auditor open their role destinations', async ({ page }) => {
  await page.goto('/auth/login');
  await page.getByLabel('Имя пользователя').fill('admin');
  await page.getByLabel('Пароль').fill('Demo1234');
  await page.getByRole('button', { name: 'Войти' }).click();
  await expect(page).toHaveURL(/\/admin\/dashboard/, { timeout: 15_000 });
  await expect(page.getByRole('heading', { name: 'Админ-панель' })).toBeVisible();

  await page.context().clearCookies();
  await page.evaluate(() => sessionStorage.clear());
  await page.goto('/auth/login');
  await page.getByLabel('Имя пользователя').fill('auditor');
  await page.getByLabel('Пароль').fill('Demo1234');
  await page.getByRole('button', { name: 'Войти' }).click();
  await expect(page).toHaveURL(/\/dashboard\/role/, { timeout: 15_000 });
  await expect(page.getByRole('heading', { name: 'Панель аудитора' })).toBeVisible();
});
