import { Page, Locator, expect } from '@playwright/test';

export class PolicyListPage {
  readonly page: Page;

  // Page header
  readonly pageTitle: Locator;
  readonly createNewPolicyButton: Locator;
  readonly exportPoliciesButton: Locator;

  // Search & filters
  readonly policySearchInput: Locator;
  readonly searchButton: Locator;
  readonly coverageTypeFilter: Locator;
  readonly policyStatusFilter: Locator;
  readonly dateFromFilter: Locator;
  readonly dateToFilter: Locator;
  readonly applyFiltersButton: Locator;
  readonly clearFiltersButton: Locator;

  // Policy table
  readonly policiesTable: Locator;
  readonly policyRows: Locator;
  readonly noResultsMessage: Locator;
  readonly policyCountLabel: Locator;

  // Pagination
  readonly nextPageButton: Locator;
  readonly prevPageButton: Locator;
  readonly paginationPageInfo: Locator;
  readonly pageSizeSelect: Locator;

  // State indicators
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;

    this.pageTitle = page.locator("[data-testid='page-title-policies']");
    this.createNewPolicyButton = page.locator("[data-testid='create-new-policy-btn']");
    this.exportPoliciesButton = page.locator("[data-testid='export-policies-btn']");

    this.policySearchInput = page.locator("[data-testid='policy-search-input']");
    this.searchButton = page.locator("[data-testid='search-btn']");
    this.coverageTypeFilter = page.locator("[data-testid='coverage-type-filter']");
    this.policyStatusFilter = page.locator("[data-testid='policy-status-filter']");
    this.dateFromFilter = page.locator("[data-testid='date-from-filter']");
    this.dateToFilter = page.locator("[data-testid='date-to-filter']");
    this.applyFiltersButton = page.locator("[data-testid='apply-filters-btn']");
    this.clearFiltersButton = page.locator("[data-testid='clear-filters-btn']");

    this.policiesTable = page.locator("[data-testid='policies-table']");
    this.policyRows = page.locator("[data-testid='policy-row']");
    this.noResultsMessage = page.locator("[data-testid='no-results-message']");
    this.policyCountLabel = page.locator("[data-testid='policy-count-label']");

    this.nextPageButton = page.locator("[data-testid='pagination-next-btn']");
    this.prevPageButton = page.locator("[data-testid='pagination-prev-btn']");
    this.paginationPageInfo = page.locator("[data-testid='pagination-page-info']");
    this.pageSizeSelect = page.locator("[data-testid='page-size-select']");

    this.loadingSpinner = page.locator("[data-testid='loading-indicator']");
  }

  // Navigation
  async goto(): Promise<void> {
    await this.page.goto('/policies');
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<void> {
    await this.policiesTable.waitFor({ state: 'visible' });
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Actions
  async searchByPolicyNumber(policyNumber: string): Promise<void> {
    await this.policySearchInput.fill(policyNumber);
    await this.searchButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clearSearch(): Promise<void> {
    await this.policySearchInput.clear();
    await this.searchButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async filterByCoverageType(coverageType: string): Promise<void> {
    await this.coverageTypeFilter.selectOption({ label: coverageType });
  }

  async filterByStatus(status: string): Promise<void> {
    await this.policyStatusFilter.selectOption({ label: status });
  }

  async setDateFromFilter(date: string): Promise<void> {
    await this.dateFromFilter.fill(date);
  }

  async setDateToFilter(date: string): Promise<void> {
    await this.dateToFilter.fill(date);
  }

  async applyFilters(): Promise<void> {
    await this.applyFiltersButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clearFilters(): Promise<void> {
    await this.clearFiltersButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clickCreateNewPolicy(): Promise<void> {
    await this.createNewPolicyButton.click();
  }

  async clickPolicyAtRow(rowIndex: number): Promise<void> {
    const row = this.policyRows.nth(rowIndex);
    await row.locator("[data-testid='policy-number-link']").click();
  }

  async openPolicyByNumber(policyNumber: string): Promise<void> {
    await this.searchByPolicyNumber(policyNumber);
    await this.clickPolicyAtRow(0);
  }

  // Assertions
  async assertPageDisplayed(): Promise<void> {
    await expect(this.pageTitle).toBeVisible();
  }

  async assertPolicyRowCount(expected: number): Promise<void> {
    await expect(this.policyRows).toHaveCount(expected);
  }

  async assertMinimumPolicyCount(minimum: number): Promise<void> {
    const count = await this.policyRows.count();
    expect(count).toBeGreaterThanOrEqual(minimum);
  }

  async assertNoResultsMessage(expected: string): Promise<void> {
    await expect(this.noResultsMessage).toBeVisible();
    await expect(this.noResultsMessage).toContainText(expected);
  }

  async assertAllPoliciesHaveCoverageType(coverageType: string): Promise<void> {
    const count = await this.policyRows.count();
    for (let i = 0; i < count; i++) {
      const cell = this.policyRows.nth(i).locator("[data-testid='coverage-type-cell']");
      await expect(cell).toContainText(coverageType);
    }
  }

  async assertAllPoliciesHaveStatus(status: string): Promise<void> {
    const count = await this.policyRows.count();
    for (let i = 0; i < count; i++) {
      const cell = this.policyRows.nth(i).locator("[data-testid='policy-status-cell']");
      await expect(cell).toContainText(status);
    }
  }

  async assertPolicyVisible(policyNumber: string): Promise<void> {
    const targetRow = this.policyRows.filter({
      has: this.page.locator("[data-testid='policy-number-cell']", { hasText: policyNumber }),
    });
    await expect(targetRow).toBeVisible();
  }

  // Query methods
  async getPolicyRowCount(): Promise<number> {
    return this.policyRows.count();
  }

  async getPolicyNumberAtRow(rowIndex: number): Promise<string> {
    const row = this.policyRows.nth(rowIndex);
    return (await row.locator("[data-testid='policy-number-cell']").textContent())?.trim() || '';
  }

  async getCoverageTypeAtRow(rowIndex: number): Promise<string> {
    const row = this.policyRows.nth(rowIndex);
    return (await row.locator("[data-testid='coverage-type-cell']").textContent())?.trim() || '';
  }

  async getPolicyStatusAtRow(rowIndex: number): Promise<string> {
    const row = this.policyRows.nth(rowIndex);
    return (await row.locator("[data-testid='policy-status-cell']").textContent())?.trim() || '';
  }

  async getAllPolicyNumbers(): Promise<string[]> {
    const count = await this.policyRows.count();
    const numbers: string[] = [];
    for (let i = 0; i < count; i++) {
      numbers.push(await this.getPolicyNumberAtRow(i));
    }
    return numbers;
  }

  async getAllPolicyStatuses(): Promise<string[]> {
    const count = await this.policyRows.count();
    const statuses: string[] = [];
    for (let i = 0; i < count; i++) {
      statuses.push(await this.getPolicyStatusAtRow(i));
    }
    return statuses;
  }

  async getPolicyCountLabelText(): Promise<string> {
    return (await this.policyCountLabel.textContent()) || '';
  }

  async isNoResultsMessageDisplayed(): Promise<boolean> {
    return this.noResultsMessage.isVisible();
  }

  async isPageDisplayed(): Promise<boolean> {
    return this.pageTitle.isVisible();
  }
}
