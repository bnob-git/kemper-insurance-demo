import { Page } from '@playwright/test';

/**
 * BasePage - thin base class for all Page Objects.
 *
 * Most of the BasePage.java helpers (waitForElementVisible, clickElement,
 * enterText, selectDropdownByVisibleText, etc.) are NOT replicated here -
 * Playwright's auto-wait + Locator API replaces them with idiomatic calls
 * like `page.locator(...).click()` and `page.locator(...).fill(...)`.
 *
 * Only the few cross-cutting helpers used by every page object live here:
 *   - waitForLoadingSpinner: wait for the global loading indicator to hide
 *   - goto: navigate to a path relative to the configured baseURL
 */
export class BasePage {
  protected readonly page: Page;

  constructor(page: Page) {
    this.page = page;
  }

  /**
   * Waits for the global loading indicator to be hidden.
   * Used after navigation, form submits, or filter applies.
   */
  async waitForLoadingSpinner(): Promise<void> {
    const spinner = this.page.locator("[data-testid='loading-indicator']");
    if (await spinner.count()) {
      await spinner.first().waitFor({ state: 'hidden', timeout: 30_000 });
    }
  }

  /**
   * Navigates to a path on the application (resolved against baseURL).
   */
  async goto(path: string): Promise<void> {
    await this.page.goto(path);
    await this.waitForLoadingSpinner();
  }

  /**
   * Returns the underlying Playwright Page (escape hatch for tests that need it).
   */
  rawPage(): Page {
    return this.page;
  }
}
