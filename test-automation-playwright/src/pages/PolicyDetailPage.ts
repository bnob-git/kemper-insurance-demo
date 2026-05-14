import { Page, Locator, expect } from '@playwright/test';

export class PolicyDetailPage {
  readonly page: Page;

  // Page header
  readonly pageHeader: Locator;
  readonly policyNumberDisplay: Locator;
  readonly policyStatusBadge: Locator;
  readonly editButton: Locator;
  readonly saveButton: Locator;
  readonly cancelEditButton: Locator;
  readonly cancelPolicyButton: Locator;
  readonly renewButton: Locator;

  // Policy information fields (view/edit)
  readonly coverageTypeSelect: Locator;
  readonly coverageTypeDisplay: Locator;
  readonly policyholderNameInput: Locator;
  readonly policyholderNameDisplay: Locator;
  readonly policyholderDobInput: Locator;
  readonly effectiveDateInput: Locator;
  readonly effectiveDateDisplay: Locator;
  readonly expirationDateInput: Locator;
  readonly expirationDateDisplay: Locator;
  readonly coverageLimitInput: Locator;
  readonly coverageLimitDisplay: Locator;
  readonly deductibleAmountInput: Locator;
  readonly deductibleAmountDisplay: Locator;
  readonly annualPremiumInput: Locator;
  readonly annualPremiumDisplay: Locator;
  readonly insuredPropertyAddressInput: Locator;
  readonly insuredPropertyAddressDisplay: Locator;

  // Auto insurance specific
  readonly vehicleVinInput: Locator;
  readonly vehicleMakeInput: Locator;
  readonly vehicleModelInput: Locator;
  readonly vehicleYearInput: Locator;

  // Home insurance specific
  readonly propertyTypeSelect: Locator;
  readonly yearBuiltInput: Locator;
  readonly squareFootageInput: Locator;

  // Claims tab
  readonly claimsTab: Locator;
  readonly policyClaimsList: Locator;
  readonly policyClaimRows: Locator;
  readonly fileClaimFromPolicyButton: Locator;

  // Validation
  readonly saveSuccessToast: Locator;
  readonly cancelPolicyConfirmDialog: Locator;
  readonly confirmCancelPolicyButton: Locator;
  readonly cancelReasonSelect: Locator;

  // State indicators
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;

    this.pageHeader = page.locator("[data-testid='policy-detail-header']");
    this.policyNumberDisplay = page.locator("[data-testid='policy-number-display']");
    this.policyStatusBadge = page.locator("[data-testid='policy-status-badge']");
    this.editButton = page.locator("[data-testid='policy-edit-btn']");
    this.saveButton = page.locator("[data-testid='policy-save-btn']");
    this.cancelEditButton = page.locator("[data-testid='policy-cancel-edit-btn']");
    this.cancelPolicyButton = page.locator("[data-testid='policy-cancel-policy-btn']");
    this.renewButton = page.locator("[data-testid='policy-renew-btn']");

    this.coverageTypeSelect = page.locator("[data-testid='coverage-type-select']");
    this.coverageTypeDisplay = page.locator("[data-testid='coverage-type-display']");
    this.policyholderNameInput = page.locator("[data-testid='policyholder-name-input']");
    this.policyholderNameDisplay = page.locator("[data-testid='policyholder-name-display']");
    this.policyholderDobInput = page.locator("[data-testid='policyholder-dob-input']");
    this.effectiveDateInput = page.locator("[data-testid='effective-date-input']");
    this.effectiveDateDisplay = page.locator("[data-testid='effective-date-display']");
    this.expirationDateInput = page.locator("[data-testid='expiration-date-input']");
    this.expirationDateDisplay = page.locator("[data-testid='expiration-date-display']");
    this.coverageLimitInput = page.locator("[data-testid='coverage-limit-input']");
    this.coverageLimitDisplay = page.locator("[data-testid='coverage-limit-display']");
    this.deductibleAmountInput = page.locator("[data-testid='deductible-amount-input']");
    this.deductibleAmountDisplay = page.locator("[data-testid='deductible-amount-display']");
    this.annualPremiumInput = page.locator("[data-testid='annual-premium-input']");
    this.annualPremiumDisplay = page.locator("[data-testid='annual-premium-display']");
    this.insuredPropertyAddressInput = page.locator("[data-testid='insured-property-address-input']");
    this.insuredPropertyAddressDisplay = page.locator("[data-testid='insured-property-address-display']");

    this.vehicleVinInput = page.locator("[data-testid='vehicle-vin-input']");
    this.vehicleMakeInput = page.locator("[data-testid='vehicle-make-input']");
    this.vehicleModelInput = page.locator("[data-testid='vehicle-model-input']");
    this.vehicleYearInput = page.locator("[data-testid='vehicle-year-input']");

    this.propertyTypeSelect = page.locator("[data-testid='property-type-select']");
    this.yearBuiltInput = page.locator("[data-testid='year-built-input']");
    this.squareFootageInput = page.locator("[data-testid='square-footage-input']");

    this.claimsTab = page.locator("[data-testid='claims-tab']");
    this.policyClaimsList = page.locator("[data-testid='policy-claims-list']");
    this.policyClaimRows = page.locator("[data-testid='policy-claim-row']");
    this.fileClaimFromPolicyButton = page.locator("[data-testid='file-claim-from-policy-btn']");

    this.saveSuccessToast = page.locator("[data-testid='save-success-toast']");
    this.cancelPolicyConfirmDialog = page.locator("[data-testid='cancel-policy-confirm-dialog']");
    this.confirmCancelPolicyButton = page.locator("[data-testid='cancel-policy-confirm-btn']");
    this.cancelReasonSelect = page.locator("[data-testid='cancel-policy-reason-select']");

    this.loadingSpinner = page.locator("[data-testid='loading-indicator']");
  }

  // Navigation
  async waitForPageLoad(): Promise<void> {
    await this.pageHeader.waitFor({ state: 'visible' });
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Actions - Edit mode
  async clickEditButton(): Promise<void> {
    await this.editButton.click();
  }

  async clickSaveButton(): Promise<void> {
    await this.saveButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clickCancelEdit(): Promise<void> {
    await this.cancelEditButton.click();
  }

  async fillPolicyholderName(name: string): Promise<void> {
    await this.policyholderNameInput.fill(name);
  }

  async selectCoverageType(coverageType: string): Promise<void> {
    await this.coverageTypeSelect.selectOption({ label: coverageType });
  }

  async fillEffectiveDate(date: string): Promise<void> {
    await this.effectiveDateInput.fill(date);
  }

  async fillExpirationDate(date: string): Promise<void> {
    await this.expirationDateInput.fill(date);
  }

  async fillCoverageLimit(amount: string): Promise<void> {
    await this.coverageLimitInput.fill(amount);
  }

  async fillDeductibleAmount(amount: string): Promise<void> {
    await this.deductibleAmountInput.fill(amount);
  }

  async fillAnnualPremium(amount: string): Promise<void> {
    await this.annualPremiumInput.fill(amount);
  }

  async fillInsuredPropertyAddress(address: string): Promise<void> {
    await this.insuredPropertyAddressInput.fill(address);
  }

  // Auto-specific
  async fillVehicleVin(vin: string): Promise<void> {
    await this.vehicleVinInput.fill(vin);
  }

  async fillVehicleMake(make: string): Promise<void> {
    await this.vehicleMakeInput.fill(make);
  }

  async fillVehicleModel(model: string): Promise<void> {
    await this.vehicleModelInput.fill(model);
  }

  async fillVehicleYear(year: string): Promise<void> {
    await this.vehicleYearInput.fill(year);
  }

  // Home-specific
  async selectPropertyType(propertyType: string): Promise<void> {
    await this.propertyTypeSelect.selectOption({ label: propertyType });
  }

  async fillYearBuilt(year: string): Promise<void> {
    await this.yearBuiltInput.fill(year);
  }

  async fillSquareFootage(sqft: string): Promise<void> {
    await this.squareFootageInput.fill(sqft);
  }

  // Fill auto policy form
  async fillAutoPolicyDetails(data: {
    coverageType?: string;
    policyholderName: string;
    effectiveDate: string;
    expirationDate: string;
    coverageLimit: string;
    deductible: string;
    vin: string;
    make: string;
    model: string;
    year: string;
  }): Promise<void> {
    if (data.coverageType) await this.selectCoverageType(data.coverageType);
    await this.fillPolicyholderName(data.policyholderName);
    await this.fillEffectiveDate(data.effectiveDate);
    await this.fillExpirationDate(data.expirationDate);
    await this.fillCoverageLimit(data.coverageLimit);
    await this.fillDeductibleAmount(data.deductible);
    await this.fillVehicleVin(data.vin);
    await this.fillVehicleMake(data.make);
    await this.fillVehicleModel(data.model);
    await this.fillVehicleYear(data.year);
  }

  // Fill home policy form
  async fillHomePolicyDetails(data: {
    policyholderName: string;
    effectiveDate: string;
    expirationDate: string;
    coverageLimit: string;
    deductible: string;
    propertyAddress: string;
    propertyType: string;
    yearBuilt: string;
    squareFootage: string;
  }): Promise<void> {
    await this.fillPolicyholderName(data.policyholderName);
    await this.fillEffectiveDate(data.effectiveDate);
    await this.fillExpirationDate(data.expirationDate);
    await this.fillCoverageLimit(data.coverageLimit);
    await this.fillDeductibleAmount(data.deductible);
    await this.fillInsuredPropertyAddress(data.propertyAddress);
    await this.selectPropertyType(data.propertyType);
    await this.fillYearBuilt(data.yearBuilt);
    await this.fillSquareFootage(data.squareFootage);
  }

  // Cancel policy
  async cancelPolicy(reason: string): Promise<void> {
    await this.cancelPolicyButton.click();
    await this.cancelPolicyConfirmDialog.waitFor({ state: 'visible' });
    await this.cancelReasonSelect.selectOption({ label: reason });
    await this.confirmCancelPolicyButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Claims tab
  async clickClaimsTab(): Promise<void> {
    await this.claimsTab.click();
  }

  async clickFileClaimFromPolicy(): Promise<void> {
    await this.fileClaimFromPolicyButton.click();
  }

  // Assertions
  async assertPageDisplayed(policyNumber: string): Promise<void> {
    await expect(this.pageHeader).toBeVisible();
    await expect(this.policyNumberDisplay).toContainText(policyNumber);
  }

  async assertPolicyStatus(expected: string): Promise<void> {
    await expect(this.policyStatusBadge).toContainText(expected);
  }

  async assertPolicyholderName(expected: string): Promise<void> {
    await expect(this.policyholderNameDisplay).toContainText(expected);
  }

  async assertCoverageLimit(expected: string): Promise<void> {
    await expect(this.coverageLimitDisplay).toContainText(expected);
  }

  async assertSaveSuccessToast(): Promise<void> {
    await expect(this.saveSuccessToast).toBeVisible();
  }

  async assertFieldReadOnly(locator: Locator): Promise<void> {
    await expect(locator).toBeDisabled();
  }

  // Query methods
  async getPolicyNumber(): Promise<string> {
    return (await this.policyNumberDisplay.textContent()) || '';
  }

  async getPolicyStatus(): Promise<string> {
    return (await this.policyStatusBadge.textContent()) || '';
  }

  async getCoverageType(): Promise<string> {
    return (await this.coverageTypeDisplay.textContent()) || '';
  }

  async getPolicyholderName(): Promise<string> {
    return (await this.policyholderNameDisplay.textContent()) || '';
  }

  async getEffectiveDate(): Promise<string> {
    return (await this.effectiveDateDisplay.textContent()) || '';
  }

  async getExpirationDate(): Promise<string> {
    return (await this.expirationDateDisplay.textContent()) || '';
  }

  async getCoverageLimit(): Promise<string> {
    return (await this.coverageLimitDisplay.textContent()) || '';
  }

  async getDeductibleAmount(): Promise<string> {
    return (await this.deductibleAmountDisplay.textContent()) || '';
  }

  async getAnnualPremium(): Promise<string> {
    return (await this.annualPremiumDisplay.textContent()) || '';
  }

  async getClaimRowCount(): Promise<number> {
    return this.policyClaimRows.count();
  }

  async isPageDisplayed(): Promise<boolean> {
    return this.pageHeader.isVisible();
  }
}
