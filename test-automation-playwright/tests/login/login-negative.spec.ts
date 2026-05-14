import { test, expect } from '@playwright/test';
import { LoginPage } from '../../src/pages/LoginPage';

test.describe('Login Negative Scenarios @login @authentication @negative @regression', () => {
  let loginPage: LoginPage;

  test.beforeEach(async ({ page }) => {
    loginPage = new LoginPage(page);
    await loginPage.goto();
  });

  test('Login attempt with incorrect password shows error message @invalid-credentials', async () => {
    await loginPage.attemptInvalidLogin('sarah.johnson@kemper-agent.com', 'WrongPassword@999');

    await loginPage.assertErrorBannerText('Invalid email or password');
    await loginPage.assertOnLoginPage();
  });

  test('Login attempt with non-existent email address shows error @invalid-credentials', async () => {
    await loginPage.attemptInvalidLogin('notauser@doesnotexist.com', 'SomePassword123!');

    await loginPage.assertErrorBannerText('Invalid email or password');
    await loginPage.assertOnLoginPage();
  });

  test('Submitting login form with empty email shows validation error @field-validation', async () => {
    await loginPage.fillPassword('SomePassword');
    await loginPage.submitEmptyForm();

    await loginPage.assertEmailValidationMessage();
    await loginPage.assertOnLoginPage();
  });

  test('Submitting login form with empty password shows validation error @field-validation', async () => {
    await loginPage.fillEmail('sarah.johnson@kemper-agent.com');
    await loginPage.fillPassword('');
    await loginPage.submitEmptyForm();

    await loginPage.assertPasswordValidationMessage();
    await loginPage.assertOnLoginPage();
  });

  test('Submitting completely empty login form shows both field validation errors @field-validation', async () => {
    await loginPage.submitEmptyForm();

    await loginPage.assertEmailValidationMessage();
    await loginPage.assertPasswordValidationMessage();
    await loginPage.assertOnLoginPage();
  });

  test('Warning message shows remaining login attempts after failed attempts @lockout @security', async () => {
    for (let i = 0; i < 3; i++) {
      await loginPage.attemptInvalidLogin('lockout.test@kemper.com', 'WrongPass' + i);
    }
    await loginPage.attemptInvalidLogin('lockout.test@kemper.com', 'AnotherWrongPass');

    await loginPage.assertLoginAttemptsRemaining(1);
  });

  test('Account is locked after 5 consecutive failed login attempts @lockout @security @high-priority', async () => {
    for (let i = 0; i < 4; i++) {
      await loginPage.attemptInvalidLogin('lockout.test@kemper.com', 'WrongPassword' + i);
    }
    await loginPage.attemptInvalidLogin('lockout.test@kemper.com', 'FinalWrongPass');

    await loginPage.assertAccountLockedMessage();
    await loginPage.assertOnLoginPage();
  });

  test('SQL injection in login fields is safely rejected @security', async () => {
    await loginPage.attemptInvalidLogin("admin'--", "' OR '1'='1");

    await loginPage.assertErrorBannerText('Invalid email or password');
    await loginPage.assertOnLoginPage();
  });

  test('Customer cannot access agent-only policy creation page @security @role-access', async ({
    page,
  }) => {
    await loginPage.loginAs('michael.chen@gmail.com', 'Customer@Pass2024#');
    await page.waitForURL('**/dashboard');

    await page.goto('/policies/new');

    await expect(page.locator("[data-testid='unauthorized-message']")).toBeVisible();
  });

  test('XSS payload in email field is safely rejected @security @xss', async () => {
    await loginPage.attemptInvalidLogin("<script>alert('xss')</script>", 'SomePassword123!');

    await loginPage.assertErrorBannerText('Invalid email or password');
    await loginPage.assertOnLoginPage();
  });

  test('Login attempt shows error when authentication service is unavailable @exception', async ({
    page,
  }) => {
    await page.route('**/api/auth/**', (route) =>
      route.fulfill({ status: 503, body: 'Service Unavailable' })
    );

    await loginPage.attemptInvalidLogin('sarah.johnson@kemper-agent.com', 'Agent@Secure2024!');

    await expect(
      page.locator("[data-testid='service-unavailable-error']")
    ).toBeVisible();
    await loginPage.assertOnLoginPage();
  });
});
