import { Page, Locator, expect } from '@playwright/test';

export class CommonElements {
  readonly page: Page;

  // Toast / Snackbar notifications
  readonly successToast: Locator;
  readonly errorToast: Locator;
  readonly warningToast: Locator;
  readonly infoToast: Locator;
  readonly toastCloseButton: Locator;

  // Confirmation modal dialog
  readonly confirmDialog: Locator;
  readonly confirmDialogTitle: Locator;
  readonly confirmDialogMessage: Locator;
  readonly confirmDialogOkButton: Locator;
  readonly confirmDialogCancelButton: Locator;

  // Loading spinner
  readonly loadingIndicator: Locator;
  readonly pageSkeleton: Locator;

  // Breadcrumb navigation
  readonly breadcrumbNav: Locator;
  readonly breadcrumbItems: Locator;
  readonly currentBreadcrumb: Locator;

  // Page error panel
  readonly pageErrorPanel: Locator;
  readonly errorCodeDisplay: Locator;
  readonly errorMessageDisplay: Locator;
  readonly retryButton: Locator;

  // Session timeout warning
  readonly sessionTimeoutWarning: Locator;
  readonly extendSessionButton: Locator;

  // Footer
  readonly footerPrivacyPolicyLink: Locator;
  readonly footerTermsOfServiceLink: Locator;
  readonly footerContactUsLink: Locator;
  readonly footerCopyright: Locator;

  constructor(page: Page) {
    this.page = page;

    this.successToast = page.locator("[data-testid='toast-success']");
    this.errorToast = page.locator("[data-testid='toast-error']");
    this.warningToast = page.locator("[data-testid='toast-warning']");
    this.infoToast = page.locator("[data-testid='toast-info']");
    this.toastCloseButton = page.locator("[data-testid='toast-close-btn']");

    this.confirmDialog = page.locator("[data-testid='confirm-dialog-modal']");
    this.confirmDialogTitle = page.locator("[data-testid='confirm-dialog-title']");
    this.confirmDialogMessage = page.locator("[data-testid='confirm-dialog-message']");
    this.confirmDialogOkButton = page.locator("[data-testid='confirm-dialog-ok-btn']");
    this.confirmDialogCancelButton = page.locator("[data-testid='confirm-dialog-cancel-btn']");

    this.loadingIndicator = page.locator("[data-testid='loading-indicator']");
    this.pageSkeleton = page.locator("[data-testid='page-skeleton']");

    this.breadcrumbNav = page.locator("[data-testid='breadcrumb-nav']");
    this.breadcrumbItems = page.locator("[data-testid='breadcrumb-item']");
    this.currentBreadcrumb = page.locator("[data-testid='breadcrumb-current']");

    this.pageErrorPanel = page.locator("[data-testid='page-error-panel']");
    this.errorCodeDisplay = page.locator("[data-testid='error-code-display']");
    this.errorMessageDisplay = page.locator("[data-testid='error-message-display']");
    this.retryButton = page.locator("[data-testid='retry-btn']");

    this.sessionTimeoutWarning = page.locator("[data-testid='session-timeout-warning']");
    this.extendSessionButton = page.locator("[data-testid='extend-session-btn']");

    this.footerPrivacyPolicyLink = page.locator("[data-testid='footer-privacy-policy']");
    this.footerTermsOfServiceLink = page.locator("[data-testid='footer-terms-of-service']");
    this.footerContactUsLink = page.locator("[data-testid='footer-contact-us']");
    this.footerCopyright = page.locator("[data-testid='footer-copyright']");
  }

  // Toast actions
  async dismissToast(): Promise<void> {
    const visible = await this.toastCloseButton.isVisible();
    if (visible) await this.toastCloseButton.click();
  }

  // Confirmation dialog actions
  async confirmDialog_click(): Promise<void> {
    await this.confirmDialog.waitFor({ state: 'visible' });
    await this.confirmDialogOkButton.click();
    await this.confirmDialog.waitFor({ state: 'hidden' });
  }

  async cancelDialog_click(): Promise<void> {
    await this.confirmDialog.waitFor({ state: 'visible' });
    await this.confirmDialogCancelButton.click();
    await this.confirmDialog.waitFor({ state: 'hidden' });
  }

  // Error actions
  async clickRetry(): Promise<void> {
    await this.retryButton.click();
    await this.loadingIndicator.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Session timeout
  async clickExtendSession(): Promise<void> {
    await this.extendSessionButton.click();
  }

  // Breadcrumb actions
  async clickBreadcrumbAt(index: number): Promise<void> {
    await this.breadcrumbItems.nth(index).click();
  }

  // Assertions
  async assertSuccessToast(expected: string): Promise<void> {
    await expect(this.successToast).toBeVisible();
    await expect(this.successToast).toContainText(expected);
  }

  async assertErrorToast(expected: string): Promise<void> {
    await expect(this.errorToast).toBeVisible();
    await expect(this.errorToast).toContainText(expected);
  }

  async assertBreadcrumb(expected: string): Promise<void> {
    await expect(this.currentBreadcrumb).toContainText(expected);
  }

  async assertPageError(): Promise<void> {
    await expect(this.pageErrorPanel).toBeVisible();
  }

  async assertConfirmDialogDisplayed(): Promise<void> {
    await expect(this.confirmDialog).toBeVisible();
  }

  // Query methods
  async getSuccessToastMessage(): Promise<string> {
    await this.successToast.waitFor({ state: 'visible' });
    return (await this.successToast.textContent()) || '';
  }

  async getErrorToastMessage(): Promise<string> {
    await this.errorToast.waitFor({ state: 'visible' });
    return (await this.errorToast.textContent()) || '';
  }

  async getWarningToastMessage(): Promise<string> {
    await this.warningToast.waitFor({ state: 'visible' });
    return (await this.warningToast.textContent()) || '';
  }

  async getConfirmDialogTitle(): Promise<string> {
    await this.confirmDialog.waitFor({ state: 'visible' });
    return (await this.confirmDialogTitle.textContent()) || '';
  }

  async getConfirmDialogMessage(): Promise<string> {
    await this.confirmDialog.waitFor({ state: 'visible' });
    return (await this.confirmDialogMessage.textContent()) || '';
  }

  async getCurrentBreadcrumbText(): Promise<string> {
    return (await this.currentBreadcrumb.textContent()) || '';
  }

  async getBreadcrumbCount(): Promise<number> {
    return this.breadcrumbItems.count();
  }

  async getBreadcrumbTextAt(index: number): Promise<string> {
    return (await this.breadcrumbItems.nth(index).textContent()) || '';
  }

  async getPageErrorCode(): Promise<string> {
    return (await this.errorCodeDisplay.textContent()) || '';
  }

  async getPageErrorMessage(): Promise<string> {
    return (await this.errorMessageDisplay.textContent()) || '';
  }

  async isLoading(): Promise<boolean> {
    const indicator = await this.loadingIndicator.isVisible();
    const skeleton = await this.pageSkeleton.isVisible();
    return indicator || skeleton;
  }

  async isSuccessToastDisplayed(): Promise<boolean> {
    return this.successToast.isVisible();
  }

  async isErrorToastDisplayed(): Promise<boolean> {
    return this.errorToast.isVisible();
  }

  async isConfirmDialogDisplayed(): Promise<boolean> {
    return this.confirmDialog.isVisible();
  }

  async isPageErrorDisplayed(): Promise<boolean> {
    return this.pageErrorPanel.isVisible();
  }
}
