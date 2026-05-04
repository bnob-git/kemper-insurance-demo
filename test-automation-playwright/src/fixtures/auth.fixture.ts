import { test as base, Page } from '@playwright/test';
import { LoginPage } from '../pages/login.page';
import { DashboardPage } from '../pages/dashboard.page';
import { VALID_ADMIN, VALID_AGENT, VALID_CUSTOMER } from '../utils/data.util';
import { UserTestData } from '../models/user.model';

/**
 * Authentication fixtures - replaces the BaseTest.setUp() + LoginPage.loginAs()
 * pattern from the Java TestNG framework.
 *
 * Each fixture provides a Playwright Page that has already been logged in as
 * the corresponding role. Tests can use the fixture directly:
 *
 *   test('agent can view policies', async ({ agentPage }) => { ... });
 */

export interface AuthFixtures {
  loginPage: LoginPage;
  agentPage: Page;
  customerPage: Page;
  adminPage: Page;
  agentDashboard: DashboardPage;
  customerDashboard: DashboardPage;
  adminDashboard: DashboardPage;
}

async function loginAs(page: Page, user: UserTestData): Promise<DashboardPage> {
  const loginPage = new LoginPage(page);
  await loginPage.goto();
  return loginPage.loginAs(user.email, user.password);
}

export const test = base.extend<AuthFixtures>({
  loginPage: async ({ page }, use) => {
    const loginPage = new LoginPage(page);
    await loginPage.goto();
    await use(loginPage);
  },

  agentPage: async ({ page }, use) => {
    const dashboard = await loginAs(page, VALID_AGENT);
    await dashboard.waitForDashboardToLoad();
    await use(page);
  },

  customerPage: async ({ page }, use) => {
    const dashboard = await loginAs(page, VALID_CUSTOMER);
    await dashboard.waitForDashboardToLoad();
    await use(page);
  },

  adminPage: async ({ page }, use) => {
    const dashboard = await loginAs(page, VALID_ADMIN);
    await dashboard.waitForDashboardToLoad();
    await use(page);
  },

  agentDashboard: async ({ agentPage }, use) => {
    await use(new DashboardPage(agentPage));
  },

  customerDashboard: async ({ customerPage }, use) => {
    await use(new DashboardPage(customerPage));
  },

  adminDashboard: async ({ adminPage }, use) => {
    await use(new DashboardPage(adminPage));
  },
});

export const expect = test.expect;
