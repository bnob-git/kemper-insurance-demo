import { Page, Locator, expect } from '@playwright/test';

export class ClaimListPage {
  readonly page: Page;

  // Page header
  readonly pageTitle: Locator;
  readonly fileNewClaimButton: Locator;
  readonly exportClaimsButton: Locator;

  // Search & filters
  readonly claimSearchInput: Locator;
  readonly claimSearchButton: Locator;
  readonly claimStatusFilter: Locator;
  readonly claimTypeFilter: Locator;
  readonly dateSubmittedFrom: Locator;
  readonly dateSubmittedTo: Locator;
  readonly applyFiltersButton: Locator;
  readonly clearFiltersButton: Locator;

  // Claims table
  readonly claimsTable: Locator;
  readonly claimRows: Locator;
  readonly noClaimsMessage: Locator;
  readonly claimsCountLabel: Locator;

  // Pagination
  readonly nextPageButton: Locator;
  readonly prevPageButton: Locator;
  readonly paginationInfo: Locator;

  // State indicators
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;

    this.pageTitle = page.locator("[data-testid='page-title-claims']");
    this.fileNewClaimButton = page.locator("[data-testid='file-new-claim-btn']");
    this.exportClaimsButton = page.locator("[data-testid='export-claims-btn']");

    this.claimSearchInput = page.locator("[data-testid='claim-search-input']");
    this.claimSearchButton = page.locator("[data-testid='claim-search-btn']");
    this.claimStatusFilter = page.locator("[data-testid='claim-status-filter']");
    this.claimTypeFilter = page.locator("[data-testid='claim-type-filter']");
    this.dateSubmittedFrom = page.locator("[data-testid='date-submitted-from']");
    this.dateSubmittedTo = page.locator("[data-testid='date-submitted-to']");
    this.applyFiltersButton = page.locator("[data-testid='apply-claim-filters-btn']");
    this.clearFiltersButton = page.locator("[data-testid='clear-claim-filters-btn']");

    this.claimsTable = page.locator("[data-testid='claims-table']");
    this.claimRows = page.locator("[data-testid='claim-row']");
    this.noClaimsMessage = page.locator("[data-testid='no-claims-message']");
    this.claimsCountLabel = page.locator("[data-testid='claims-count-label']");

    this.nextPageButton = page.locator("[data-testid='claims-pagination-next']");
    this.prevPageButton = page.locator("[data-testid='claims-pagination-prev']");
    this.paginationInfo = page.locator("[data-testid='claims-pagination-info']");

    this.loadingSpinner = page.locator("[data-testid='loading-indicator']");
  }

  // Navigation
  async goto(): Promise<void> {
    await this.page.goto('/claims');
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<void> {
    await this.claimsTable.waitFor({ state: 'visible' });
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Actions
  async searchByClaim(searchTerm: string): Promise<void> {
    await this.claimSearchInput.fill(searchTerm);
    await this.claimSearchButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async filterByStatus(status: string): Promise<void> {
    await this.claimStatusFilter.selectOption({ label: status });
  }

  async filterByClaimType(claimType: string): Promise<void> {
    await this.claimTypeFilter.selectOption({ label: claimType });
  }

  async setDateSubmittedFrom(date: string): Promise<void> {
    await this.dateSubmittedFrom.fill(date);
  }

  async setDateSubmittedTo(date: string): Promise<void> {
    await this.dateSubmittedTo.fill(date);
  }

  async applyFilters(): Promise<void> {
    await this.applyFiltersButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clearFilters(): Promise<void> {
    await this.clearFiltersButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clickClaimAtRow(rowIndex: number): Promise<void> {
    const row = this.claimRows.nth(rowIndex);
    await row.locator("[data-testid='claim-number-link']").click();
  }

  async openClaimByNumber(claimNumber: string): Promise<void> {
    await this.searchByClaim(claimNumber);
    await this.clickClaimAtRow(0);
  }

  async clickFileNewClaim(): Promise<void> {
    await this.fileNewClaimButton.click();
  }

  // Assertions
  async assertPageDisplayed(): Promise<void> {
    await expect(this.pageTitle).toBeVisible();
  }

  async assertMinimumClaimCount(minimum: number): Promise<void> {
    const count = await this.claimRows.count();
    expect(count).toBeGreaterThanOrEqual(minimum);
  }

  async assertAllClaimsHaveStatus(status: string): Promise<void> {
    const count = await this.claimRows.count();
    for (let i = 0; i < count; i++) {
      const badge = this.claimRows.nth(i).locator("[data-testid='claim-status-badge']");
      await expect(badge).toContainText(status);
    }
  }

  async assertNoClaimsMessage(): Promise<void> {
    await expect(this.noClaimsMessage).toBeVisible();
  }

  // Query methods
  async getClaimRowCount(): Promise<number> {
    return this.claimRows.count();
  }

  async getClaimNumberAtRow(rowIndex: number): Promise<string> {
    return (
      (await this.claimRows
        .nth(rowIndex)
        .locator("[data-testid='claim-number-cell']")
        .textContent()) || ''
    ).trim();
  }

  async getClaimStatusAtRow(rowIndex: number): Promise<string> {
    return (
      (await this.claimRows
        .nth(rowIndex)
        .locator("[data-testid='claim-status-badge']")
        .textContent()) || ''
    ).trim();
  }

  async getClaimTypeAtRow(rowIndex: number): Promise<string> {
    return (
      (await this.claimRows
        .nth(rowIndex)
        .locator("[data-testid='claim-type-cell']")
        .textContent()) || ''
    ).trim();
  }

  async getAllClaimStatuses(): Promise<string[]> {
    const count = await this.claimRows.count();
    const statuses: string[] = [];
    for (let i = 0; i < count; i++) {
      statuses.push(await this.getClaimStatusAtRow(i));
    }
    return statuses;
  }

  async getAllClaimNumbers(): Promise<string[]> {
    const count = await this.claimRows.count();
    const numbers: string[] = [];
    for (let i = 0; i < count; i++) {
      numbers.push(await this.getClaimNumberAtRow(i));
    }
    return numbers;
  }

  async getClaimsCountLabelText(): Promise<string> {
    return (await this.claimsCountLabel.textContent()) || '';
  }

  async isNoClaimsMessageDisplayed(): Promise<boolean> {
    return this.noClaimsMessage.isVisible();
  }

  async isPageDisplayed(): Promise<boolean> {
    return this.pageTitle.isVisible();
  }
}
