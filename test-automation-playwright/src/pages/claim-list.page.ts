import { Locator, Page } from '@playwright/test';
import { BasePage } from './base.page';
import { ClaimDetailPage } from './claim-detail.page';
import { ClaimSubmitPage } from './claim-submit.page';

/**
 * ClaimListPage - the claim search/list page (URL: /claims).
 * Ported from ClaimListPage.java.
 */
export class ClaimListPage extends BasePage {
  readonly pageTitle: Locator;
  readonly fileNewClaimButton: Locator;
  readonly exportClaimsButton: Locator;

  // Search & filters
  readonly claimSearchInput: Locator;
  readonly searchButton: Locator;
  readonly claimStatusFilter: Locator;
  readonly claimTypeFilter: Locator;
  readonly dateFromFilter: Locator;
  readonly dateToFilter: Locator;
  readonly applyFiltersButton: Locator;
  readonly clearFiltersButton: Locator;
  readonly claimCountLabel: Locator;
  readonly noResultsMessage: Locator;

  // Table
  readonly claimTable: Locator;
  readonly claimTableRows: Locator;

  // Pagination
  readonly nextPageButton: Locator;
  readonly previousPageButton: Locator;

  constructor(page: Page) {
    super(page);
    this.pageTitle = page.locator("[data-testid='claim-list-title']");
    this.fileNewClaimButton = page.locator("[data-testid='file-new-claim-btn']");
    this.exportClaimsButton = page.locator("[data-testid='export-claims-btn']");

    this.claimSearchInput = page.locator("[data-testid='claim-search-input']");
    this.searchButton = page.locator("[data-testid='claim-search-btn']");
    this.claimStatusFilter = page.locator("[data-testid='claim-status-filter']");
    this.claimTypeFilter = page.locator("[data-testid='claim-type-filter']");
    this.dateFromFilter = page.locator("[data-testid='claim-date-from-filter']");
    this.dateToFilter = page.locator("[data-testid='claim-date-to-filter']");
    this.applyFiltersButton = page.locator("[data-testid='claim-apply-filters-btn']");
    this.clearFiltersButton = page.locator("[data-testid='claim-clear-filters-btn']");
    this.claimCountLabel = page.locator("[data-testid='claim-count-label']");
    this.noResultsMessage = page.locator("[data-testid='no-claims-found-msg']");

    this.claimTable = page.locator("[data-testid='claim-list-table']");
    this.claimTableRows = page.locator("[data-testid='claim-row']");

    this.nextPageButton = page.locator("[data-testid='claim-pagination-next']");
    this.previousPageButton = page.locator("[data-testid='claim-pagination-previous']");
  }

  override async goto(path = '/claims'): Promise<void> {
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

  async searchByClaim(claimNumber: string): Promise<this> {
    await this.claimSearchInput.fill(claimNumber);
    await this.searchButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- Filters ----

  async filterByStatus(status: string): Promise<this> {
    await this.claimStatusFilter.selectOption({ label: status });
    return this;
  }

  async filterByClaimType(type: string): Promise<this> {
    await this.claimTypeFilter.selectOption({ label: type });
    return this;
  }

  async setDateFromFilter(date: string): Promise<this> {
    await this.dateFromFilter.fill(date);
    return this;
  }

  async setDateToFilter(date: string): Promise<this> {
    await this.dateToFilter.fill(date);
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

  async getClaimRowCount(): Promise<number> {
    return this.claimTableRows.count();
  }

  async getClaimCountLabelText(): Promise<string> {
    return (await this.claimCountLabel.textContent())?.trim() ?? '';
  }

  async getAllClaimNumbers(): Promise<string[]> {
    const cells = this.claimTableRows.locator("[data-testid='claim-number-cell']");
    return (await cells.allTextContents()).map((t) => t.trim());
  }

  async getAllClaimStatuses(): Promise<string[]> {
    const cells = this.claimTableRows.locator("[data-testid='claim-status-cell']");
    return (await cells.allTextContents()).map((t) => t.trim());
  }

  async isNoResultsMessageDisplayed(): Promise<boolean> {
    if (!(await this.noResultsMessage.count())) return false;
    return this.noResultsMessage.isVisible();
  }

  // ---- Navigation ----

  async openClaimByNumber(claimNumber: string): Promise<ClaimDetailPage> {
    const cell = this.page.locator(
      `[data-testid='claim-row'] [data-testid='claim-number-cell']:has-text("${claimNumber}")`,
    );
    await cell.click();
    await this.waitForLoadingSpinner();
    return new ClaimDetailPage(this.page);
  }

  async clickFileNewClaim(): Promise<ClaimSubmitPage> {
    await this.fileNewClaimButton.click();
    await this.waitForLoadingSpinner();
    return new ClaimSubmitPage(this.page);
  }

  async clickExportClaims(): Promise<this> {
    await this.exportClaimsButton.click();
    return this;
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
}
