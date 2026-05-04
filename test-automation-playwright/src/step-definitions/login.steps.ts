import { Given, When, Then } from '@cucumber/cucumber';
import { strict as assert } from 'node:assert';
import { LoginPage } from '../pages/login.page';
import { DashboardPage } from '../pages/dashboard.page';
import { KemperWorld } from './world';

/**
 * Step definitions for login.feature and login_negative.feature.
 * Ported from LoginSteps.java.
 */

Given('the user is on the Kemper Insurance login page', async function (
  this: KemperWorld,
) {
  this.loginPage = new LoginPage(this.getPage());
  await this.loginPage.waitForPageLoad();
  assert.ok(await this.loginPage.isLoginPageDisplayed(), 'Login page should be displayed');
  assert.ok(await this.loginPage.isKemperLogoDisplayed(), 'Kemper logo should be visible');
});

Given('a valid agent account exists with email {string}', async function (
  this: KemperWorld,
  _email: string,
) {
  // Precondition - the data is seeded externally; nothing to do at runtime.
});

Given('a valid customer account exists with email {string}', async function (
  this: KemperWorld,
  _email: string,
) {
  // Precondition only.
});

Given('the user is logged in as an agent', async function (this: KemperWorld) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  this.dashboardPage = await this.loginPage.loginAs(
    'sarah.johnson@kemper-agent.com',
    'Agent@Secure2024!',
  );
  await this.dashboardPage.waitForDashboardToLoad();
  assert.ok(
    await this.dashboardPage.isDashboardDisplayed(),
    'Dashboard should be visible after agent login',
  );
});

Given('the user has failed login {int} times', async function (
  this: KemperWorld,
  failureCount: number,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  for (let i = 0; i < failureCount; i++) {
    await this.loginPage.attemptInvalidLogin('lockout.test@kemper.com', `WrongPass${i}`);
  }
});

When('the user enters email {string} and password {string}', async function (
  this: KemperWorld,
  email: string,
  password: string,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  await this.loginPage.fillEmail(email);
  await this.loginPage.fillPassword(password);
});

When('the user clicks the Sign In button', async function (this: KemperWorld) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  await this.loginPage.clickLoginButton();
});

When(
  'the user submits the login form with email {string} and password {string}',
  async function (this: KemperWorld, email: string, password: string) {
    this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
    await this.loginPage.loginAs(email, password);
  },
);

When('the user leaves the email field empty', async function (this: KemperWorld) {
  // Intentional no-op
});

When('the user leaves the password field empty', async function (this: KemperWorld) {
  // Intentional no-op
});

When('the user submits the login form with empty fields', async function (
  this: KemperWorld,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  await this.loginPage.clickLoginButton();
});

When('the user refreshes the page', async function (this: KemperWorld) {
  await this.getPage().reload();
});

When('the user enters an invalid password {string}', async function (
  this: KemperWorld,
  invalidPassword: string,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  await this.loginPage.fillPassword(invalidPassword);
});

When('the user makes one more failed login attempt', async function (
  this: KemperWorld,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  await this.loginPage.attemptInvalidLogin(
    'lockout.test@kemper.com',
    'FinalWrongPassword',
  );
});

Then('the user should be redirected to the dashboard', async function (
  this: KemperWorld,
) {
  this.dashboardPage = new DashboardPage(this.getPage());
  await this.dashboardPage.waitForDashboardToLoad();
  assert.ok(await this.dashboardPage.isDashboardDisplayed(), 'Should be on dashboard');
  assert.ok(this.getPage().url().includes('/dashboard'), 'URL should contain /dashboard');
});

Then(
  'the dashboard should display a welcome message for {string}',
  async function (this: KemperWorld, userName: string) {
    this.dashboardPage = new DashboardPage(this.getPage());
    const welcome = await this.dashboardPage.getWelcomeMessage();
    assert.ok(
      welcome.includes(userName),
      `Welcome message should contain '${userName}' but was '${welcome}'`,
    );
  },
);

Then(
  'the user should see their role as {string} in the navigation bar',
  async function (this: KemperWorld, expectedRole: string) {
    const html = await this.getPage().content();
    assert.ok(html.includes(expectedRole), `Page should show role: ${expectedRole}`);
  },
);

Then('an error message {string} should be displayed', async function (
  this: KemperWorld,
  expectedMessage: string,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  assert.ok(
    await this.loginPage.isErrorBannerDisplayed(),
    'Error banner should be displayed',
  );
  const actual = await this.loginPage.getErrorBannerText();
  assert.ok(
    actual.includes(expectedMessage),
    `Error message should contain '${expectedMessage}' but was '${actual}'`,
  );
});

Then('the user should remain on the login page', async function (this: KemperWorld) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  assert.ok(await this.loginPage.isLoginPageDisplayed(), 'User should remain on login page');
  assert.ok(this.getPage().url().includes('/login'), 'URL should contain /login');
});

Then('a validation error should appear for the email field', async function (
  this: KemperWorld,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  const msg = await this.loginPage.getEmailValidationMessage();
  assert.ok(msg.length > 0, 'Email validation error should be displayed');
});

Then('a validation error should appear for the password field', async function (
  this: KemperWorld,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  const msg = await this.loginPage.getPasswordValidationMessage();
  assert.ok(msg.length > 0, 'Password validation error should be displayed');
});

Then('the account lockout message should be displayed', async function (
  this: KemperWorld,
) {
  this.loginPage = this.loginPage ?? new LoginPage(this.getPage());
  assert.ok(
    await this.loginPage.isAccountLockedMessageDisplayed(),
    'Account locked message should be displayed',
  );
  const lockoutMsg = await this.loginPage.getAccountLockedMessage();
  assert.ok(lockoutMsg.length > 0, 'Lockout message should not be empty');
});

Then('the user should still be logged in after page refresh', async function (
  this: KemperWorld,
) {
  this.dashboardPage = new DashboardPage(this.getPage());
  await this.dashboardPage.waitForDashboardToLoad();
  assert.ok(
    await this.dashboardPage.isDashboardDisplayed(),
    'Dashboard should still be displayed after refresh',
  );
  assert.ok(
    !this.getPage().url().includes('/login'),
    'Should not be redirected to login after refresh',
  );
});
