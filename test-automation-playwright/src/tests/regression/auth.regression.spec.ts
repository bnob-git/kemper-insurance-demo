import { test, expect } from '@playwright/test';
import { LoginPage } from '../../pages/login.page';
import { VALID_ADMIN, VALID_AGENT } from '../../utils/data.util';

/**
 * Authentication regression suite. Mirrors AuthRegressionTest.java.
 * FR-001 (Authentication) - edge cases & negative scenarios.
 */
test.describe('@regression @auth Authentication regression', () => {
  test('FR-001-AC-003: admin can login with elevated permissions', async ({
    page,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-003' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    const dashboard = await loginPage.loginAs(
      VALID_ADMIN.email,
      VALID_ADMIN.password,
    );
    await dashboard.waitForDashboardToLoad();

    expect(await dashboard.isDashboardDisplayed()).toBe(true);
    expect((await dashboard.getLoggedInUserName()).length).toBeGreaterThan(0);
  });

  test('FR-001-AC-009: session persists after page refresh', async ({ page }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-009' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    const dashboard = await loginPage.loginAs(
      VALID_AGENT.email,
      VALID_AGENT.password,
    );
    await dashboard.waitForDashboardToLoad();

    await page.reload();
    await dashboard.waitForDashboardToLoad();

    expect(await dashboard.isDashboardDisplayed()).toBe(true);
    expect(page.url()).not.toContain('/login');
  });

  test('FR-001-AC-004: invalid password shows error banner', async ({ page }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-004' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.attemptInvalidLogin(VALID_AGENT.email, 'WrongPassword@12345');

    expect(await loginPage.isErrorBannerDisplayed()).toBe(true);
    expect(await loginPage.isLoginPageDisplayed()).toBe(true);
    expect((await loginPage.getErrorBannerText()).length).toBeGreaterThan(0);
  });

  test('FR-001-AC-005: non-existent email shows error', async ({ page }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-005' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.attemptInvalidLogin('nobody@doesnotexist.com', 'SomePassword123!');

    expect(await loginPage.isErrorBannerDisplayed()).toBe(true);
    expect(await loginPage.isLoginPageDisplayed()).toBe(true);
  });

  test('FR-001-AC-006: empty login form shows field validation errors', async ({
    page,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-006' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.clickLoginButton();

    expect((await loginPage.getEmailValidationMessage()).length).toBeGreaterThan(0);
    expect((await loginPage.getPasswordValidationMessage()).length).toBeGreaterThan(0);
    expect(await loginPage.isLoginPageDisplayed()).toBe(true);
  });

  test('FR-001-AC-007: only email filled shows password error', async ({
    page,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-007' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.fillEmail(VALID_AGENT.email);
    await loginPage.clickLoginButton();

    expect((await loginPage.getPasswordValidationMessage()).length).toBeGreaterThan(0);
  });

  test('FR-001-AC-007b: only password filled shows email error', async ({
    page,
  }) => {
    test.info()
      .annotations.push({ type: 'alm-id', description: 'FR-001-AC-007b' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await loginPage.fillPassword('SomePassword123!');
    await loginPage.clickLoginButton();

    expect((await loginPage.getEmailValidationMessage()).length).toBeGreaterThan(0);
  });

  test('FR-001-AC-008: account locked after 5 failed login attempts', async ({
    page,
  }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-008' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    const lockoutEmail = 'lockout.test.user@kemper.com';

    for (let attempt = 1; attempt <= 5; attempt++) {
      await loginPage.attemptInvalidLogin(lockoutEmail, `WrongPassword${attempt}`);
    }

    expect(await loginPage.isAccountLockedMessageDisplayed()).toBe(true);
    expect((await loginPage.getAccountLockedMessage()).length).toBeGreaterThan(0);
  });

  test('Remember Me checkbox toggles', async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    const initial = await loginPage.isRememberMeChecked();

    await loginPage.toggleRememberMe();
    expect(await loginPage.isRememberMeChecked()).not.toBe(initial);

    await loginPage.toggleRememberMe();
    expect(await loginPage.isRememberMeChecked()).toBe(initial);
  });
});
