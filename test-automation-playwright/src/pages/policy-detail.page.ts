import { Locator, Page } from '@playwright/test';
import { BasePage } from './base.page';
import { ClaimSubmitPage } from './claim-submit.page';

/**
 * PolicyDetailPage - displays / edits a single policy.
 * URL: /policies/{policyNumber}
 *
 * Ported from PolicyDetailPage.java.
 */
export class PolicyDetailPage extends BasePage {
  readonly pageHeader: Locator;

  // View-mode display fields
  readonly policyNumberDisplay: Locator;
  readonly policyStatusDisplay: Locator;
  readonly coverageTypeDisplay: Locator;
  readonly policyholderNameDisplay: Locator;
  readonly effectiveDateDisplay: Locator;
  readonly expirationDateDisplay: Locator;
  readonly coverageLimitDisplay: Locator;
  readonly deductibleAmountDisplay: Locator;
  readonly annualPremiumDisplay: Locator;
  readonly insuredPropertyAddressDisplay: Locator;

  // Edit-mode inputs
  readonly policyholderNameInput: Locator;
  readonly coverageTypeSelect: Locator;
  readonly effectiveDateInput: Locator;
  readonly expirationDateInput: Locator;
  readonly coverageLimitInput: Locator;
  readonly deductibleAmountInput: Locator;
  readonly annualPremiumInput: Locator;
  readonly insuredPropertyAddressInput: Locator;

  // Auto-specific
  readonly vehicleVinInput: Locator;
  readonly vehicleMakeInput: Locator;
  readonly vehicleModelInput: Locator;
  readonly vehicleYearInput: Locator;

  // Home-specific
  readonly propertyTypeSelect: Locator;
  readonly yearBuiltInput: Locator;
  readonly squareFootageInput: Locator;
  readonly constructionTypeSelect: Locator;

  // Action buttons
  readonly editButton: Locator;
  readonly saveButton: Locator;
  readonly cancelButton: Locator;
  readonly cancelPolicyButton: Locator;
  readonly cancelReasonSelect: Locator;
  readonly confirmCancelButton: Locator;
  readonly fileClaimFromPolicyButton: Locator;

  // Claims tab
  readonly claimsTab: Locator;
  readonly linkedClaimRows: Locator;

  // Validation
  readonly validationErrorMessage: Locator;

  constructor(page: Page) {
    super(page);
    this.pageHeader = page.locator("[data-testid='policy-detail-header']");

    this.policyNumberDisplay = page.locator("[data-testid='policy-number']");
    this.policyStatusDisplay = page.locator("[data-testid='policy-status']");
    this.coverageTypeDisplay = page.locator("[data-testid='coverage-type']");
    this.policyholderNameDisplay = page.locator("[data-testid='policyholder-name']");
    this.effectiveDateDisplay = page.locator("[data-testid='effective-date']");
    this.expirationDateDisplay = page.locator("[data-testid='expiration-date']");
    this.coverageLimitDisplay = page.locator("[data-testid='coverage-limit']");
    this.deductibleAmountDisplay = page.locator("[data-testid='deductible-amount']");
    this.annualPremiumDisplay = page.locator("[data-testid='annual-premium']");
    this.insuredPropertyAddressDisplay = page.locator(
      "[data-testid='insured-property-address']",
    );

    this.policyholderNameInput = page.locator(
      "[data-testid='policyholder-name-input']",
    );
    this.coverageTypeSelect = page.locator("[data-testid='coverage-type-select']");
    this.effectiveDateInput = page.locator("[data-testid='effective-date-input']");
    this.expirationDateInput = page.locator("[data-testid='expiration-date-input']");
    this.coverageLimitInput = page.locator("[data-testid='coverage-limit-input']");
    this.deductibleAmountInput = page.locator(
      "[data-testid='deductible-amount-input']",
    );
    this.annualPremiumInput = page.locator("[data-testid='annual-premium-input']");
    this.insuredPropertyAddressInput = page.locator(
      "[data-testid='insured-property-address-input']",
    );

    this.vehicleVinInput = page.locator("[data-testid='vehicle-vin-input']");
    this.vehicleMakeInput = page.locator("[data-testid='vehicle-make-input']");
    this.vehicleModelInput = page.locator("[data-testid='vehicle-model-input']");
    this.vehicleYearInput = page.locator("[data-testid='vehicle-year-input']");

    this.propertyTypeSelect = page.locator("[data-testid='property-type-select']");
    this.yearBuiltInput = page.locator("[data-testid='year-built-input']");
    this.squareFootageInput = page.locator("[data-testid='square-footage-input']");
    this.constructionTypeSelect = page.locator(
      "[data-testid='construction-type-select']",
    );

    this.editButton = page.locator("[data-testid='edit-policy-btn']");
    this.saveButton = page.locator("[data-testid='save-policy-btn']");
    this.cancelButton = page.locator("[data-testid='cancel-edit-btn']");
    this.cancelPolicyButton = page.locator("[data-testid='cancel-policy-btn']");
    this.cancelReasonSelect = page.locator("[data-testid='cancel-reason-select']");
    this.confirmCancelButton = page.locator(
      "[data-testid='confirm-cancel-policy-btn']",
    );
    this.fileClaimFromPolicyButton = page.locator(
      "[data-testid='file-claim-from-policy-btn']",
    );

    this.claimsTab = page.locator("[data-testid='claims-tab']");
    this.linkedClaimRows = page.locator("[data-testid='linked-claim-row']");

    this.validationErrorMessage = page.locator(
      "[data-testid='policy-validation-error']",
    );
  }

  async waitForPageLoad(): Promise<this> {
    await this.pageHeader.waitFor({ state: 'visible' });
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- View mode getters ----

  async getPolicyNumber(): Promise<string> {
    return (await this.policyNumberDisplay.textContent())?.trim() ?? '';
  }

  async getPolicyStatus(): Promise<string> {
    return (await this.policyStatusDisplay.textContent())?.trim() ?? '';
  }

  async getCoverageType(): Promise<string> {
    return (await this.coverageTypeDisplay.textContent())?.trim() ?? '';
  }

  async getPolicyholderName(): Promise<string> {
    return (await this.policyholderNameDisplay.textContent())?.trim() ?? '';
  }

  async getEffectiveDate(): Promise<string> {
    return (await this.effectiveDateDisplay.textContent())?.trim() ?? '';
  }

  async getExpirationDate(): Promise<string> {
    return (await this.expirationDateDisplay.textContent())?.trim() ?? '';
  }

  async getCoverageLimit(): Promise<string> {
    return (await this.coverageLimitDisplay.textContent())?.trim() ?? '';
  }

  async getDeductibleAmount(): Promise<string> {
    return (await this.deductibleAmountDisplay.textContent())?.trim() ?? '';
  }

  async getAnnualPremium(): Promise<string> {
    return (await this.annualPremiumDisplay.textContent())?.trim() ?? '';
  }

  async getInsuredPropertyAddress(): Promise<string> {
    return (await this.insuredPropertyAddressDisplay.textContent())?.trim() ?? '';
  }

  // ---- Edit mode actions ----

  async clickEditButton(): Promise<this> {
    await this.editButton.click();
    await this.policyholderNameInput.waitFor({ state: 'visible' });
    return this;
  }

  async enterPolicyholderName(name: string): Promise<this> {
    await this.policyholderNameInput.fill(name);
    return this;
  }

  async selectCoverageType(coverageType: string): Promise<this> {
    await this.coverageTypeSelect.selectOption({ label: coverageType });
    return this;
  }

  async enterEffectiveDate(date: string): Promise<this> {
    await this.effectiveDateInput.fill(date);
    return this;
  }

  async enterExpirationDate(date: string): Promise<this> {
    await this.expirationDateInput.fill(date);
    return this;
  }

  async enterCoverageLimit(limit: string): Promise<this> {
    await this.coverageLimitInput.fill(limit);
    return this;
  }

  async enterDeductibleAmount(amount: string): Promise<this> {
    await this.deductibleAmountInput.fill(amount);
    return this;
  }

  async enterAnnualPremium(premium: string): Promise<this> {
    await this.annualPremiumInput.fill(premium);
    return this;
  }

  async enterInsuredPropertyAddress(address: string): Promise<this> {
    await this.insuredPropertyAddressInput.fill(address);
    return this;
  }

  async enterVehicleVin(vin: string): Promise<this> {
    await this.vehicleVinInput.fill(vin);
    return this;
  }

  async enterVehicleMake(make: string): Promise<this> {
    await this.vehicleMakeInput.fill(make);
    return this;
  }

  async enterVehicleModel(model: string): Promise<this> {
    await this.vehicleModelInput.fill(model);
    return this;
  }

  async enterVehicleYear(year: string): Promise<this> {
    await this.vehicleYearInput.fill(year);
    return this;
  }

  async selectPropertyType(propertyType: string): Promise<this> {
    await this.propertyTypeSelect.selectOption({ label: propertyType });
    return this;
  }

  async enterYearBuilt(year: string): Promise<this> {
    await this.yearBuiltInput.fill(year);
    return this;
  }

  async enterSquareFootage(sqft: string): Promise<this> {
    await this.squareFootageInput.fill(sqft);
    return this;
  }

  async selectConstructionType(type: string): Promise<this> {
    await this.constructionTypeSelect.selectOption({ label: type });
    return this;
  }

  async clickSaveButton(): Promise<this> {
    await this.saveButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  async clickCancelButton(): Promise<this> {
    await this.cancelButton.click();
    return this;
  }

  async cancelPolicy(reason: string): Promise<this> {
    await this.cancelPolicyButton.click();
    await this.cancelReasonSelect.selectOption({ label: reason });
    await this.confirmCancelButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- Claims tab ----

  async clickClaimsTab(): Promise<this> {
    await this.claimsTab.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  async getLinkedClaimCount(): Promise<number> {
    return this.linkedClaimRows.count();
  }

  async getLinkedClaimNumberAtRow(rowIndex: number): Promise<string> {
    return (
      (await this.linkedClaimRows.nth(rowIndex).textContent())?.trim() ?? ''
    );
  }

  async clickFileClaimFromPolicy(): Promise<ClaimSubmitPage> {
    await this.fileClaimFromPolicyButton.click();
    await this.waitForLoadingSpinner();
    return new ClaimSubmitPage(this.page);
  }

  async getValidationErrorMessage(): Promise<string> {
    return (await this.validationErrorMessage.textContent())?.trim() ?? '';
  }
}
