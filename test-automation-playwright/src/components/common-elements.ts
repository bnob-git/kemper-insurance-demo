import { Locator, Page } from '@playwright/test';

/**
 * CommonElements - shared component locators (toast notifications, modal
 * dialogs, loading spinner) reused across pages.
 *
 * Ported from CommonElements.java.
 */
export class CommonElements {
  protected readonly page: Page;

  readonly toastNotification: Locator;
  readonly toastSuccess: Locator;
  readonly toastError: Locator;
  readonly modalDialog: Locator;
  readonly modalConfirmButton: Locator;
  readonly modalCancelButton: Locator;
  readonly modalCloseButton: Locator;
  readonly modalTitle: Locator;
  readonly modalBody: Locator;
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;
    this.toastNotification = page.locator("[data-testid='toast-notification']");
    this.toastSuccess = page.locator("[data-testid='toast-success']");
    this.toastError = page.locator("[data-testid='toast-error']");
    this.modalDialog = page.locator("[data-testid='modal-dialog']");
    this.modalConfirmButton = page.locator("[data-testid='modal-confirm-btn']");
    this.modalCancelButton = page.locator("[data-testid='modal-cancel-btn']");
    this.modalCloseButton = page.locator("[data-testid='modal-close-btn']");
    this.modalTitle = page.locator("[data-testid='modal-title']");
    this.modalBody = page.locator("[data-testid='modal-body']");
    this.loadingSpinner = page.locator("[data-testid='loading-indicator']");
  }

  async waitForLoadingSpinnerToHide(): Promise<void> {
    if (await this.loadingSpinner.count()) {
      await this.loadingSpinner.first().waitFor({ state: 'hidden', timeout: 30_000 });
    }
  }

  async getToastMessage(): Promise<string> {
    await this.toastNotification.waitFor({ state: 'visible' });
    return (await this.toastNotification.textContent())?.trim() ?? '';
  }

  async isToastSuccessDisplayed(): Promise<boolean> {
    if (!(await this.toastSuccess.count())) return false;
    return this.toastSuccess.isVisible();
  }

  async isToastErrorDisplayed(): Promise<boolean> {
    if (!(await this.toastError.count())) return false;
    return this.toastError.isVisible();
  }

  async isModalDisplayed(): Promise<boolean> {
    if (!(await this.modalDialog.count())) return false;
    return this.modalDialog.isVisible();
  }

  async getModalTitle(): Promise<string> {
    return (await this.modalTitle.textContent())?.trim() ?? '';
  }

  async getModalBodyText(): Promise<string> {
    return (await this.modalBody.textContent())?.trim() ?? '';
  }

  async confirmModal(): Promise<void> {
    await this.modalConfirmButton.click();
    await this.waitForLoadingSpinnerToHide();
  }

  async cancelModal(): Promise<void> {
    await this.modalCancelButton.click();
  }

  async closeModal(): Promise<void> {
    await this.modalCloseButton.click();
  }
}
