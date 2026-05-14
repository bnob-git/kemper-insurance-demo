import { test as base, Page } from '@playwright/test';
import { LoginPage } from '../pages/LoginPage';

interface AuthFixtures {
  agentPage: Page;
  adminPage: Page;
  underwriterPage: Page;
}

async function authenticateAs(page: Page, email: string, password: string): Promise<Page> {
  const loginPage = new LoginPage(page);
  await loginPage.goto();
  await loginPage.loginAs(email, password);
  await page.waitForURL('**/dashboard');
  return page;
}

export const test = base.extend<AuthFixtures>({
  agentPage: async ({ page }, use) => {
    await authenticateAs(
      page,
      'sarah.johnson@kemper-agent.com',
      'Agent@Secure2024!'
    );
    await use(page);
  },

  adminPage: async ({ page }, use) => {
    await authenticateAs(page, 'admin@kemper.com', 'Admin@KemperIT2024$');
    await use(page);
  },

  underwriterPage: async ({ page }, use) => {
    await authenticateAs(
      page,
      'underwriter@kemper.com',
      'Underwriter@Secure2024!'
    );
    await use(page);
  },
});

export { expect } from '@playwright/test';
