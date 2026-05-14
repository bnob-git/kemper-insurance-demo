import { test, expect } from '@playwright/test';
import { LoginPage } from '../../src/pages/LoginPage';
import { DashboardPage } from '../../src/pages/DashboardPage';
import { NavigationBar } from '../../src/components/NavigationBar';

test.describe('Login with Valid Credentials @login @authentication @smoke', () => {
  let loginPage: LoginPage;

  test.beforeEach(async ({ page }) => {
    loginPage = new LoginPage(page);
    await loginPage.goto();
  });

  test('Successful login with valid agent credentials @smoke @agent', async ({ page }) => {
    await loginPage.loginAs('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    const dashboard = new DashboardPage(page);
    await dashboard.waitForPageLoad();
    await dashboard.assertWelcomeMessage('Sarah');

    const nav = new NavigationBar(page);
    await nav.assertUserRole('Agent');
  });

  test('Successful login with valid customer credentials @smoke @customer', async ({ page }) => {
    await loginPage.loginAs('michael.chen@gmail.com', 'Customer@Pass2024#');

    const dashboard = new DashboardPage(page);
    await dashboard.waitForPageLoad();
    await dashboard.assertWelcomeMessage('Michael');

    const nav = new NavigationBar(page);
    await nav.assertUserRole('Customer');
  });

  test('Successful login with admin credentials @regression @admin', async ({ page }) => {
    await loginPage.loginAs('admin@kemper.com', 'Admin@KemperIT2024$');

    const dashboard = new DashboardPage(page);
    await dashboard.waitForPageLoad();

    const nav = new NavigationBar(page);
    await nav.assertUserRole('Admin');
  });

  test('Session persists after page refresh @regression @session', async ({ page }) => {
    await loginPage.loginAs('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    const dashboard = new DashboardPage(page);
    await dashboard.waitForPageLoad();

    await page.reload();

    await dashboard.assertDashboardLoaded();
  });

  test('Page title reflects Kemper Insurance portal after login @regression', async ({
    page,
  }) => {
    await loginPage.loginAs('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    await expect(page).toHaveTitle(/Kemper Insurance/);
    expect(page.url()).toContain('/dashboard');
  });

  test('Successful login with valid adjuster credentials @regression @adjuster', async ({
    page,
  }) => {
    await loginPage.loginAs('james.smith@kemper-adjuster.com', 'Adjuster@Secure2024!');

    const dashboard = new DashboardPage(page);
    await dashboard.waitForPageLoad();
    await dashboard.assertWelcomeMessage('James');

    const nav = new NavigationBar(page);
    await nav.assertUserRole('Adjuster');
  });

  test('Clicking Logout redirects to login page and invalidates session @regression @logout', async ({
    page,
  }) => {
    await loginPage.loginAs('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    const dashboard = new DashboardPage(page);
    await dashboard.waitForPageLoad();

    const nav = new NavigationBar(page);
    await nav.clickLogout();

    const loginAfterLogout = new LoginPage(page);
    await loginAfterLogout.assertOnLoginPage();
    expect(page.url()).toContain('/login');

    await page.goto('/dashboard');
    expect(page.url()).toContain('/login');
  });
});
