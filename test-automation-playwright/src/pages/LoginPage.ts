import { Page, Locator, expect } from '@playwright/test';

export class LoginPage {
  readonly page: Page;

  // Form inputs
  readonly emailInput: Locator;
  readonly passwordInput: Locator;

  // Buttons
  readonly loginButton: Locator;
  readonly forgotPasswordLink: Locator;
  readonly ssoLoginButton: Locator;
  readonly contactSupportLink: Locator;

  // Checkboxes
  readonly rememberMeCheckbox: Locator;

  // Display elements
  readonly kemperLogo: Locator;
  readonly portalVersionLabel: Locator;

  // State indicators
  readonly errorBanner: Locator;
  readonly emailValidationMessage: Locator;
  readonly passwordValidationMessage: Locator;
  readonly accountLockedMessage: Locator;
  readonly loginAttemptsRemainingMessage: Locator;
  readonly sessionExpiredBanner: Locator;
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;

    this.emailInput = page.locator('#email');
    this.passwordInput = page.locator('#password');

    this.loginButton = page.locator("button[data-testid='login-submit-btn']");
    this.forgotPasswordLink = page.locator("[data-testid='forgot-password-link']");
    this.ssoLoginButton = page.locator("[data-testid='sso-login-btn']");
    this.contactSupportLink = page.locator("[data-testid='contact-support-link']");

    this.rememberMeCheckbox = page.locator("[data-testid='remember-me-checkbox']");

    this.kemperLogo = page.locator('.kemper-logo');
    this.portalVersionLabel = page.locator("[data-testid='portal-version-label']");

    this.errorBanner = page.locator("[data-testid='error-banner']");
    this.emailValidationMessage = page.locator("[data-testid='email-validation-msg']");
    this.passwordValidationMessage = page.locator("[data-testid='password-validation-msg']");
    this.accountLockedMessage = page.locator("[data-testid='account-locked-msg']");
    this.loginAttemptsRemainingMessage = page.locator("[data-testid='login-attempts-remaining']");
    this.sessionExpiredBanner = page.locator("[data-testid='session-expired-banner']");
    this.loadingSpinner = page.locator("[data-testid='loading-indicator']");
  }

  // Navigation
  async goto(): Promise<void> {
    await this.page.goto('/login');
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<void> {
    await this.emailInput.waitFor({ state: 'visible' });
  }

  // Actions
  async fillEmail(value: string): Promise<void> {
    await this.emailInput.fill(value);
  }

  async fillPassword(value: string): Promise<void> {
    await this.passwordInput.fill(value);
  }

  async clickLoginButton(): Promise<void> {
    await this.loginButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async loginAs(email: string, password: string): Promise<void> {
    await this.fillEmail(email);
    await this.fillPassword(password);
    await this.clickLoginButton();
  }

  async attemptInvalidLogin(email: string, password: string): Promise<void> {
    await this.fillEmail(email);
    await this.fillPassword(password);
    await this.clickLoginButton();
  }

  async clickForgotPasswordLink(): Promise<void> {
    await this.forgotPasswordLink.click();
  }

  async clickSsoLoginButton(): Promise<void> {
    await this.ssoLoginButton.click();
  }

  async toggleRememberMe(): Promise<void> {
    await this.rememberMeCheckbox.click();
  }

  async clickContactSupportLink(): Promise<void> {
    await this.contactSupportLink.click();
  }

  async submitEmptyForm(): Promise<void> {
    await this.clickLoginButton();
  }

  // Assertions
  async assertErrorBannerText(expected: string): Promise<void> {
    await expect(this.errorBanner).toBeVisible();
    await expect(this.errorBanner).toContainText(expected);
  }

  async assertEmailValidationMessage(): Promise<void> {
    await expect(this.emailValidationMessage).toBeVisible();
  }

  async assertPasswordValidationMessage(): Promise<void> {
    await expect(this.passwordValidationMessage).toBeVisible();
  }

  async assertAccountLockedMessage(): Promise<void> {
    await expect(this.accountLockedMessage).toBeVisible();
  }

  async assertLoginAttemptsRemaining(expected: number): Promise<void> {
    await expect(this.loginAttemptsRemainingMessage).toContainText(String(expected));
  }

  async assertOnLoginPage(): Promise<void> {
    await expect(this.emailInput).toBeVisible();
  }

  async assertSessionExpiredBanner(): Promise<void> {
    await expect(this.sessionExpiredBanner).toBeVisible();
  }

  // Query methods
  async getErrorBannerText(): Promise<string> {
    return (await this.errorBanner.textContent()) || '';
  }

  async getEmailValidationText(): Promise<string> {
    return (await this.emailValidationMessage.textContent()) || '';
  }

  async getPasswordValidationText(): Promise<string> {
    return (await this.passwordValidationMessage.textContent()) || '';
  }

  async getAccountLockedText(): Promise<string> {
    await this.accountLockedMessage.waitFor({ state: 'visible' });
    return (await this.accountLockedMessage.textContent()) || '';
  }

  async getPortalVersion(): Promise<string> {
    return (await this.portalVersionLabel.textContent()) || '';
  }

  async isLoginPageDisplayed(): Promise<boolean> {
    return this.emailInput.isVisible();
  }

  async isErrorBannerDisplayed(): Promise<boolean> {
    return this.errorBanner.isVisible();
  }

  async isKemperLogoDisplayed(): Promise<boolean> {
    return this.kemperLogo.isVisible();
  }

  async isRememberMeChecked(): Promise<boolean> {
    return this.rememberMeCheckbox.isChecked();
  }
}
