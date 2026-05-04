import { test, expect } from '@playwright/test';
import { LoginPage } from '../../pages/login.page';
import { VALID_AGENT, VALID_CUSTOMER } from '../../utils/data.util';

/**
 * Login smoke suite - mirrors LoginSmokeTest.java.
 * FR-001 (Authentication).
 */
test.describe('@smoke @login Login - Smoke @auth', () => {
  test('FR-001-AC-001: valid agent login lands on dashboard', async ({ page }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-001' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();

    expect(await loginPage.isLoginPageDisplayed()).toBe(true);
    expect(await loginPage.isKemperLogoDisplayed()).toBe(true);

    const dashboard = await loginPage.loginAs(VALID_AGENT.email, VALID_AGENT.password);
    await dashboard.waitForDashboardToLoad();

    expect(await dashboard.isDashboardDisplayed()).toBe(true);
    expect(page.url()).toContain('/dashboard');

    const welcome = await dashboard.getWelcomeMessage();
    expect(welcome).toContain(VALID_AGENT.firstName ?? '');
  });

  test('FR-001-AC-002: valid customer login lands on dashboard', async ({ page }) => {
    test.info().annotations.push({ type: 'alm-id', description: 'FR-001-AC-002' });
    const loginPage = new LoginPage(page);
    await loginPage.goto();

    const dashboard = await loginPage.loginAs(
      VALID_CUSTOMER.email,
      VALID_CUSTOMER.password,
    );
    await dashboard.waitForDashboardToLoad();

    expect(await dashboard.isDashboardDisplayed()).toBe(true);
    expect((await dashboard.getLoggedInUserName()).length).toBeGreaterThan(0);
  });

  test('login page renders all required UI elements', async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();

    expect(await loginPage.isLoginPageDisplayed()).toBe(true);
    expect(await loginPage.isKemperLogoDisplayed()).toBe(true);
    expect(await loginPage.isErrorBannerDisplayed()).toBe(false);
  });

  test('portal version label is visible on login page', async ({ page }) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();

    const version = await loginPage.getPortalVersion();
    expect(version.length).toBeGreaterThan(0);
    expect(version.startsWith('v')).toBe(true);
  });
});
