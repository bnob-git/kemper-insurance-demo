import { Page, Locator, expect } from '@playwright/test';

export class ClaimDetailPage {
  readonly page: Page;

  // Claim summary
  readonly pageHeader: Locator;
  readonly claimNumberDisplay: Locator;
  readonly claimStatusBadge: Locator;
  readonly claimTypeDisplay: Locator;
  readonly claimSubTypeDisplay: Locator;
  readonly associatedPolicyNumber: Locator;
  readonly dateSubmittedDisplay: Locator;
  readonly dateOfLossDisplay: Locator;
  readonly lastUpdatedDisplay: Locator;
  readonly claimantNameDisplay: Locator;
  readonly estimatedDamageDisplay: Locator;
  readonly approvedAmountDisplay: Locator;

  // Incident details
  readonly lossDescriptionDisplay: Locator;
  readonly lossLocationDisplay: Locator;
  readonly policeReportNumberDisplay: Locator;

  // Adjuster information
  readonly adjusterNameDisplay: Locator;
  readonly adjusterPhoneDisplay: Locator;
  readonly adjusterEmailDisplay: Locator;

  // Status history timeline
  readonly statusHistorySection: Locator;
  readonly statusHistoryEntries: Locator;

  // Denial information
  readonly denialReasonSection: Locator;
  readonly denialReasonCode: Locator;
  readonly denialReasonDescription: Locator;
  readonly denialDateDisplay: Locator;
  readonly appealClaimButton: Locator;

  // Documents
  readonly documentsTab: Locator;
  readonly documentRows: Locator;
  readonly addDocumentButton: Locator;

  // Actions
  readonly backToClaimsLink: Locator;
  readonly printClaimButton: Locator;

  // State indicators
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;

    this.pageHeader = page.locator("[data-testid='claim-detail-header']");
    this.claimNumberDisplay = page.locator("[data-testid='claim-number-display']");
    this.claimStatusBadge = page.locator("[data-testid='claim-status-badge']");
    this.claimTypeDisplay = page.locator("[data-testid='claim-type-display']");
    this.claimSubTypeDisplay = page.locator("[data-testid='claim-sub-type-display']");
    this.associatedPolicyNumber = page.locator("[data-testid='associated-policy-number']");
    this.dateSubmittedDisplay = page.locator("[data-testid='date-submitted-display']");
    this.dateOfLossDisplay = page.locator("[data-testid='date-of-loss-display']");
    this.lastUpdatedDisplay = page.locator("[data-testid='last-updated-display']");
    this.claimantNameDisplay = page.locator("[data-testid='claimant-name-display']");
    this.estimatedDamageDisplay = page.locator("[data-testid='estimated-damage-display']");
    this.approvedAmountDisplay = page.locator("[data-testid='approved-amount-display']");

    this.lossDescriptionDisplay = page.locator("[data-testid='loss-description-display']");
    this.lossLocationDisplay = page.locator("[data-testid='loss-location-display']");
    this.policeReportNumberDisplay = page.locator("[data-testid='police-report-number-display']");

    this.adjusterNameDisplay = page.locator("[data-testid='adjuster-name-display']");
    this.adjusterPhoneDisplay = page.locator("[data-testid='adjuster-phone-display']");
    this.adjusterEmailDisplay = page.locator("[data-testid='adjuster-email-display']");

    this.statusHistorySection = page.locator("[data-testid='status-history-section']");
    this.statusHistoryEntries = page.locator("[data-testid='status-history-entry']");

    this.denialReasonSection = page.locator("[data-testid='denial-reason-section']");
    this.denialReasonCode = page.locator("[data-testid='denial-reason-code']");
    this.denialReasonDescription = page.locator("[data-testid='denial-reason-description']");
    this.denialDateDisplay = page.locator("[data-testid='denial-date-display']");
    this.appealClaimButton = page.locator("[data-testid='appeal-claim-btn']");

    this.documentsTab = page.locator("[data-testid='documents-tab']");
    this.documentRows = page.locator("[data-testid='document-row']");
    this.addDocumentButton = page.locator("[data-testid='add-document-btn']");

    this.backToClaimsLink = page.locator("[data-testid='back-to-claims-link']");
    this.printClaimButton = page.locator("[data-testid='print-claim-btn']");

    this.loadingSpinner = page.locator("[data-testid='loading-indicator']");
  }

  // Navigation
  async waitForPageLoad(): Promise<void> {
    await this.pageHeader.waitFor({ state: 'visible' });
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Actions
  async clickBackToClaims(): Promise<void> {
    await this.backToClaimsLink.click();
  }

  async clickDocumentsTab(): Promise<void> {
    await this.documentsTab.click();
  }

  async clickAppealClaim(): Promise<void> {
    await this.appealClaimButton.click();
  }

  async clickPrintClaim(): Promise<void> {
    await this.printClaimButton.click();
  }

  // Assertions
  async assertPageDisplayed(): Promise<void> {
    await expect(this.pageHeader).toBeVisible();
  }

  async assertClaimNumber(expected: string): Promise<void> {
    await expect(this.claimNumberDisplay).toContainText(expected);
  }

  async assertClaimStatus(expected: string): Promise<void> {
    await expect(this.claimStatusBadge).toContainText(expected);
  }

  async assertClaimType(expected: string): Promise<void> {
    await expect(this.claimTypeDisplay).toContainText(expected);
  }

  async assertDenialReasonDisplayed(): Promise<void> {
    await expect(this.denialReasonSection).toBeVisible();
  }

  async assertDenialReasonCodeDisplayed(): Promise<void> {
    await expect(this.denialReasonCode).toBeVisible();
  }

  async assertStatusHistoryProgression(from: string, to: string): Promise<void> {
    await expect(this.statusHistorySection).toBeVisible();
    const entries = await this.statusHistoryEntries.count();
    expect(entries).toBeGreaterThanOrEqual(2);
    const firstEntry = this.statusHistoryEntries.last().locator("[data-testid='history-status-label']");
    const lastEntry = this.statusHistoryEntries.first().locator("[data-testid='history-status-label']");
    await expect(firstEntry).toContainText(from);
    await expect(lastEntry).toContainText(to);
  }

  // Query methods
  async getClaimNumber(): Promise<string> {
    return (await this.claimNumberDisplay.textContent()) || '';
  }

  async getClaimStatus(): Promise<string> {
    return (await this.claimStatusBadge.textContent()) || '';
  }

  async getClaimType(): Promise<string> {
    return (await this.claimTypeDisplay.textContent()) || '';
  }

  async getClaimSubType(): Promise<string> {
    return (await this.claimSubTypeDisplay.textContent()) || '';
  }

  async getAssociatedPolicyNumber(): Promise<string> {
    return (await this.associatedPolicyNumber.textContent()) || '';
  }

  async getDateSubmitted(): Promise<string> {
    return (await this.dateSubmittedDisplay.textContent()) || '';
  }

  async getDateOfLoss(): Promise<string> {
    return (await this.dateOfLossDisplay.textContent()) || '';
  }

  async getClaimantName(): Promise<string> {
    return (await this.claimantNameDisplay.textContent()) || '';
  }

  async getEstimatedDamageAmount(): Promise<string> {
    return (await this.estimatedDamageDisplay.textContent()) || '';
  }

  async getApprovedAmount(): Promise<string> {
    return (await this.approvedAmountDisplay.textContent()) || '';
  }

  async getLossDescription(): Promise<string> {
    return (await this.lossDescriptionDisplay.textContent()) || '';
  }

  async getAdjusterName(): Promise<string> {
    return (await this.adjusterNameDisplay.textContent()) || '';
  }

  async getDenialReasonCode(): Promise<string> {
    return (await this.denialReasonCode.textContent()) || '';
  }

  async getDenialReasonDescription(): Promise<string> {
    return (await this.denialReasonDescription.textContent()) || '';
  }

  async getStatusHistoryEntryCount(): Promise<number> {
    return this.statusHistoryEntries.count();
  }

  async getStatusHistoryStatusAt(entryIndex: number): Promise<string> {
    return (
      (await this.statusHistoryEntries
        .nth(entryIndex)
        .locator("[data-testid='history-status-label']")
        .textContent()) || ''
    ).trim();
  }

  async getStatusHistoryDateAt(entryIndex: number): Promise<string> {
    return (
      (await this.statusHistoryEntries
        .nth(entryIndex)
        .locator("[data-testid='history-date-label']")
        .textContent()) || ''
    ).trim();
  }

  async getDocumentCount(): Promise<number> {
    return this.documentRows.count();
  }

  async isDenialReasonSectionDisplayed(): Promise<boolean> {
    return this.denialReasonSection.isVisible();
  }

  async isStatusHistorySectionDisplayed(): Promise<boolean> {
    return this.statusHistorySection.isVisible();
  }

  async isPageDisplayed(): Promise<boolean> {
    return this.pageHeader.isVisible();
  }
}
