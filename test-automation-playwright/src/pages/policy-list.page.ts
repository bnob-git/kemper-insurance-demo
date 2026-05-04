import { Locator, Page } from '@playwright/test';
import { BasePage } from './base.page';
import { PolicyDetailPage } from './policy-detail.page';

/**
 * PolicyListPage - the policy index/search page (URL: /policies).
 * Ported from PolicyListPage.java.
 */
export class PolicyListPage extends BasePage {
  readonly pageTitle: Locator;
  readonly createNewPolicyButton: Locator;

  // Search & filter
  readonly policySearchInput: Locator;
  readonly searchButton: Locator;
  readonly coverageTypeFilter: Locator;
  readonly policyStatusFilter: Locator;
  readonly dateFromFilter: Locator;
  readonly dateToFilter: Locator;
  readonly applyFiltersButton: Locator;
  readonly clearFiltersButton: Locator;
  readonly policyCountLabel: Locator;
  readonly noResultsMessage: Locator;

  // Table
  readonly policyTable: Locator;
  readonly policyTableRows: Locator;
  readonly policyTableHeaders: Locator;

  // Pagination
  readonly nextPageButton: Locator;
  readonly previousPageButton: Locator;
  readonly currentPageIndicator: Locator;

  constructor(page: Page) {
    super(page);
    this.pageTitle = page.locator("[data-testid='policy-list-title']");
    this.createNewPolicyButton = page.locator("[data-testid='create-new-policy-btn']");

    this.policySearchInput = page.locator("[data-testid='policy-search-input']");
    this.searchButton = page.locator("[data-testid='policy-search-btn']");
    this.coverageTypeFilter = page.locator("[data-testid='coverage-type-filter']");
    this.policyStatusFilter = page.locator("[data-testid='policy-status-filter']");
    this.dateFromFilter = page.locator("[data-testid='date-from-filter']");
    this.dateToFilter = page.locator("[data-testid='date-to-filter']");
    this.applyFiltersButton = page.locator("[data-testid='apply-filters-btn']");
    this.clearFiltersButton = page.locator("[data-testid='clear-filters-btn']");
    this.policyCountLabel = page.locator("[data-testid='policy-count-label']");
    this.noResultsMessage = page.locator("[data-testid='no-policies-found-msg']");

    this.policyTable = page.locator("[data-testid='policy-list-table']");
    this.policyTableRows = page.locator("[data-testid='policy-row']");
    this.policyTableHeaders = page.locator(
      "[data-testid='policy-list-table'] thead th",
    );

    this.nextPageButton = page.locator("[data-testid='pagination-next']");
    this.previousPageButton = page.locator("[data-testid='pagination-previous']");
    this.currentPageIndicator = page.locator(
      "[data-testid='pagination-current-page']",
    );
  }

  override async goto(path = '/policies'): Promise<void> {
    await super.goto(path);
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<this> {
    await this.pageTitle.waitFor({ state: 'visible' });
    await this.waitForLoadingSpinner();
    return this;
  }

  async isPageDisplayed(): Promise<boolean> {
    return this.pageTitle.isVisible();
  }

  // ---- Search ----

  async searchByPolicyNumber(policyNumber: string): Promise<this> {
    await this.policySearchInput.fill(policyNumber);
    await this.searchButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  async clearSearch(): Promise<this> {
    await this.policySearchInput.fill('');
    await this.searchButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- Filtering ----

  async filterByCoverageType(coverageType: string): Promise<this> {
    await this.coverageTypeFilter.selectOption({ label: coverageType });
    return this;
  }

  async filterByStatus(status: string): Promise<this> {
    await this.policyStatusFilter.selectOption({ label: status });
    return this;
  }

  async setDateFromFilter(dateFrom: string): Promise<this> {
    await this.dateFromFilter.fill(dateFrom);
    return this;
  }

  async setDateToFilter(dateTo: string): Promise<this> {
    await this.dateToFilter.fill(dateTo);
    return this;
  }

  async applyFilters(): Promise<this> {
    await this.applyFiltersButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  async clearFilters(): Promise<this> {
    await this.clearFiltersButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- Table data ----

  async getPolicyRowCount(): Promise<number> {
    return this.policyTableRows.count();
  }

  async getPolicyCountLabelText(): Promise<string> {
    return (await this.policyCountLabel.textContent())?.trim() ?? '';
  }

  async getPolicyCount(): Promise<number> {
    const text = await this.getPolicyCountLabelText();
    const match = text.match(/\d+/);
    return match ? Number(match[0]) : 0;
  }

  async getAllPolicyNumbers(): Promise<string[]> {
    const cells = this.policyTableRows.locator("[data-testid='policy-number-cell']");
    return (await cells.allTextContents()).map((t) => t.trim());
  }

  async getAllPolicyStatuses(): Promise<string[]> {
    const cells = this.policyTableRows.locator("[data-testid='policy-status-cell']");
    return (await cells.allTextContents()).map((t) => t.trim());
  }

  async getAllCoverageTypes(): Promise<string[]> {
    const cells = this.policyTableRows.locator(
      "[data-testid='policy-coverage-type-cell']",
    );
    return (await cells.allTextContents()).map((t) => t.trim());
  }

  async isNoResultsMessageDisplayed(): Promise<boolean> {
    if (!(await this.noResultsMessage.count())) return false;
    return this.noResultsMessage.isVisible();
  }

  // ---- Navigation ----

  async openPolicyByNumber(policyNumber: string): Promise<PolicyDetailPage> {
    const link = this.page.locator(
      `[data-testid='policy-row'] [data-testid='policy-number-cell']:has-text("${policyNumber}")`,
    );
    await link.click();
    await this.waitForLoadingSpinner();
    return new PolicyDetailPage(this.page);
  }

  async openPolicyAtRow(rowIndex: number): Promise<PolicyDetailPage> {
    await this.policyTableRows.nth(rowIndex).click();
    await this.waitForLoadingSpinner();
    return new PolicyDetailPage(this.page);
  }

  async clickCreateNewPolicy(): Promise<PolicyDetailPage> {
    await this.createNewPolicyButton.click();
    await this.waitForLoadingSpinner();
    return new PolicyDetailPage(this.page);
  }

  // ---- Pagination ----

  async clickNextPage(): Promise<this> {
    await this.nextPageButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  async clickPreviousPage(): Promise<this> {
    await this.previousPageButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  async getCurrentPage(): Promise<number> {
    const text = (await this.currentPageIndicator.textContent())?.trim() ?? '1';
    const match = text.match(/\d+/);
    return match ? Number(match[0]) : 1;
  }
}
