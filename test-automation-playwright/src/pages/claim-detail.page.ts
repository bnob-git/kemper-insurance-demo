import { Locator, Page } from '@playwright/test';
import { BasePage } from './base.page';

/**
 * ClaimDetailPage - shows the full record for a single claim.
 * URL: /claims/{claimNumber}
 *
 * Ported from ClaimDetailPage.java.
 */
export class ClaimDetailPage extends BasePage {
  readonly pageHeader: Locator;

  readonly claimNumberDisplay: Locator;
  readonly claimStatusBadge: Locator;
  readonly associatedPolicyNumber: Locator;
  readonly claimType: Locator;
  readonly claimSubType: Locator;
  readonly claimantName: Locator;
  readonly dateOfLoss: Locator;
  readonly lossLocation: Locator;
  readonly lossDescription: Locator;
  readonly estimatedDamageAmount: Locator;
  readonly approvedAmount: Locator;
  readonly adjusterName: Locator;
  readonly denialReasonCode: Locator;
  readonly denialReasonDescription: Locator;

  readonly statusHistoryRows: Locator;
  readonly attachedDocumentsRows: Locator;

  constructor(page: Page) {
    super(page);
    this.pageHeader = page.locator("[data-testid='claim-detail-header']");

    this.claimNumberDisplay = page.locator("[data-testid='claim-number']");
    this.claimStatusBadge = page.locator("[data-testid='claim-status-badge']");
    this.associatedPolicyNumber = page.locator(
      "[data-testid='associated-policy-number']",
    );
    this.claimType = page.locator("[data-testid='claim-detail-type']");
    this.claimSubType = page.locator("[data-testid='claim-detail-subtype']");
    this.claimantName = page.locator("[data-testid='claim-detail-claimant-name']");
    this.dateOfLoss = page.locator("[data-testid='claim-detail-date-of-loss']");
    this.lossLocation = page.locator("[data-testid='claim-detail-loss-location']");
    this.lossDescription = page.locator(
      "[data-testid='claim-detail-loss-description']",
    );
    this.estimatedDamageAmount = page.locator(
      "[data-testid='claim-detail-estimated-damage']",
    );
    this.approvedAmount = page.locator("[data-testid='claim-detail-approved-amount']");
    this.adjusterName = page.locator("[data-testid='claim-detail-adjuster-name']");
    this.denialReasonCode = page.locator("[data-testid='denial-reason-code']");
    this.denialReasonDescription = page.locator(
      "[data-testid='denial-reason-description']",
    );

    this.statusHistoryRows = page.locator("[data-testid='status-history-row']");
    this.attachedDocumentsRows = page.locator("[data-testid='attached-document-row']");
  }

  async waitForPageLoad(): Promise<this> {
    await this.pageHeader.waitFor({ state: 'visible' });
    await this.waitForLoadingSpinner();
    return this;
  }

  async isPageDisplayed(): Promise<boolean> {
    return this.pageHeader.isVisible();
  }

  async getClaimNumber(): Promise<string> {
    return (await this.claimNumberDisplay.textContent())?.trim() ?? '';
  }

  async getClaimStatus(): Promise<string> {
    return (await this.claimStatusBadge.textContent())?.trim() ?? '';
  }

  async getAssociatedPolicyNumber(): Promise<string> {
    return (await this.associatedPolicyNumber.textContent())?.trim() ?? '';
  }

  async getClaimType(): Promise<string> {
    return (await this.claimType.textContent())?.trim() ?? '';
  }

  async getClaimSubType(): Promise<string> {
    return (await this.claimSubType.textContent())?.trim() ?? '';
  }

  async getClaimantName(): Promise<string> {
    return (await this.claimantName.textContent())?.trim() ?? '';
  }

  async getDateOfLoss(): Promise<string> {
    return (await this.dateOfLoss.textContent())?.trim() ?? '';
  }

  async getLossLocation(): Promise<string> {
    return (await this.lossLocation.textContent())?.trim() ?? '';
  }

  async getLossDescription(): Promise<string> {
    return (await this.lossDescription.textContent())?.trim() ?? '';
  }

  async getEstimatedDamageAmount(): Promise<string> {
    return (await this.estimatedDamageAmount.textContent())?.trim() ?? '';
  }

  async getApprovedAmount(): Promise<string> {
    return (await this.approvedAmount.textContent())?.trim() ?? '';
  }

  async getAdjusterName(): Promise<string> {
    return (await this.adjusterName.textContent())?.trim() ?? '';
  }

  async getDenialReasonCode(): Promise<string> {
    return (await this.denialReasonCode.textContent())?.trim() ?? '';
  }

  async getDenialReasonDescription(): Promise<string> {
    return (await this.denialReasonDescription.textContent())?.trim() ?? '';
  }

  async getDenialReason(): Promise<string> {
    const code = await this.getDenialReasonCode();
    const description = await this.getDenialReasonDescription();
    return `${code} - ${description}`.trim();
  }

  async getStatusHistory(): Promise<string[]> {
    return (await this.statusHistoryRows.allTextContents()).map((t) => t.trim());
  }

  async getAttachedDocumentCount(): Promise<number> {
    return this.attachedDocumentsRows.count();
  }
}
