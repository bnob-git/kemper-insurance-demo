import { Locator, Page } from '@playwright/test';
import { BasePage } from './base.page';
import { DashboardPage } from './dashboard.page';

/**
 * LoginPage - Page Object for the Kemper Insurance portal login screen.
 * URL: /login
 *
 * Ported from LoginPage.java (Java/Selenium).
 */
export class LoginPage extends BasePage {
  readonly emailInput: Locator;
  readonly passwordInput: Locator;
  readonly loginButton: Locator;
  readonly forgotPasswordLink: Locator;
  readonly ssoLoginButton: Locator;
  readonly errorBanner: Locator;
  readonly emailValidationMessage: Locator;
  readonly passwordValidationMessage: Locator;
  readonly accountLockedMessage: Locator;
  readonly loginAttemptsRemainingMessage: Locator;
  readonly kemperLogo: Locator;
  readonly rememberMeCheckbox: Locator;
  readonly portalVersionLabel: Locator;
  readonly contactSupportLink: Locator;
  readonly sessionExpiredBanner: Locator;

  constructor(page: Page) {
    super(page);
    this.emailInput = page.locator('#email');
    this.passwordInput = page.locator('#password');
    this.loginButton = page.locator("button[data-testid='login-submit-btn']");
    this.forgotPasswordLink = page.locator("[data-testid='forgot-password-link']");
    this.ssoLoginButton = page.locator("[data-testid='sso-login-btn']");
    this.errorBanner = page.locator("[data-testid='error-banner']");
    this.emailValidationMessage = page.locator("[data-testid='email-validation-msg']");
    this.passwordValidationMessage = page.locator(
      "[data-testid='password-validation-msg']",
    );
    this.accountLockedMessage = page.locator("[data-testid='account-locked-msg']");
    this.loginAttemptsRemainingMessage = page.locator(
      "[data-testid='login-attempts-remaining']",
    );
    this.kemperLogo = page.locator('.kemper-logo');
    this.rememberMeCheckbox = page.locator("[data-testid='remember-me-checkbox']");
    this.portalVersionLabel = page.locator("[data-testid='portal-version-label']");
    this.contactSupportLink = page.locator("[data-testid='contact-support-link']");
    this.sessionExpiredBanner = page.locator("[data-testid='session-expired-banner']");
  }

  // ---- Navigation ----

  override async goto(path = '/login'): Promise<void> {
    await super.goto(path);
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<this> {
    await this.emailInput.waitFor({ state: 'visible' });
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- Actions ----

  async fillEmail(email: string): Promise<this> {
    await this.emailInput.fill(email);
    return this;
  }

  async fillPassword(password: string): Promise<this> {
    await this.passwordInput.fill(password);
    return this;
  }

  async clickLoginButton(): Promise<void> {
    await this.loginButton.click();
    await this.waitForLoadingSpinner();
  }

  async loginAs(email: string, password: string): Promise<DashboardPage> {
    await this.fillEmail(email);
    await this.fillPassword(password);
    await this.clickLoginButton();
    return new DashboardPage(this.page);
  }

  async attemptInvalidLogin(email: string, password: string): Promise<this> {
    await this.fillEmail(email);
    await this.fillPassword(password);
    await this.clickLoginButton();
    return this;
  }

  async clickForgotPasswordLink(): Promise<void> {
    await this.forgotPasswordLink.click();
  }

  async clickSsoLoginButton(): Promise<void> {
    await this.ssoLoginButton.click();
  }

  async toggleRememberMe(): Promise<this> {
    await this.rememberMeCheckbox.click();
    return this;
  }

  async clickContactSupportLink(): Promise<void> {
    await this.contactSupportLink.click();
  }

  // ---- State queries ----

  async isLoginPageDisplayed(): Promise<boolean> {
    return this.emailInput.isVisible();
  }

  async getErrorBannerText(): Promise<string> {
    return (await this.errorBanner.textContent())?.trim() ?? '';
  }

  async getEmailValidationMessage(): Promise<string> {
    return (await this.emailValidationMessage.textContent())?.trim() ?? '';
  }

  async getPasswordValidationMessage(): Promise<string> {
    return (await this.passwordValidationMessage.textContent())?.trim() ?? '';
  }

  async getAccountLockedMessage(): Promise<string> {
    await this.accountLockedMessage.waitFor({ state: 'visible' });
    return (await this.accountLockedMessage.textContent())?.trim() ?? '';
  }

  async getLoginAttemptsRemainingText(): Promise<string> {
    return (await this.loginAttemptsRemainingMessage.textContent())?.trim() ?? '';
  }

  async isAccountLockedMessageDisplayed(): Promise<boolean> {
    return this.accountLockedMessage.isVisible();
  }

  async isErrorBannerDisplayed(): Promise<boolean> {
    return this.errorBanner.isVisible();
  }

  async isSessionExpiredBannerDisplayed(): Promise<boolean> {
    return this.sessionExpiredBanner.isVisible();
  }

  async getPortalVersion(): Promise<string> {
    return (await this.portalVersionLabel.textContent())?.trim() ?? '';
  }

  async isKemperLogoDisplayed(): Promise<boolean> {
    return this.kemperLogo.isVisible();
  }

  async isRememberMeChecked(): Promise<boolean> {
    return this.rememberMeCheckbox.isChecked();
  }
}
