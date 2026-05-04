import { Locator, Page } from '@playwright/test';
import { BasePage } from './base.page';
import { ClaimListPage } from './claim-list.page';

/**
 * ClaimSubmitPage - the multi-step "File a Claim" wizard.
 * URL: /claims/new
 *
 * Ported from ClaimSubmitPage.java.
 */
export class ClaimSubmitPage extends BasePage {
  // Step indicators
  readonly step1Indicator: Locator;
  readonly step2Indicator: Locator;
  readonly step3Indicator: Locator;
  readonly step4Indicator: Locator;

  // Step 1
  readonly policyNumberSelect: Locator;
  readonly claimTypeSelect: Locator;
  readonly claimSubTypeSelect: Locator;
  readonly claimantNameInput: Locator;
  readonly claimantPhoneInput: Locator;
  readonly claimantEmailInput: Locator;
  readonly step1NextButton: Locator;

  // Step 2
  readonly dateOfLossInput: Locator;
  readonly timeOfLossInput: Locator;
  readonly lossLocationAddressInput: Locator;
  readonly lossDescriptionInput: Locator;
  readonly policeReportFiledRadioYes: Locator;
  readonly policeReportFiledRadioNo: Locator;
  readonly policeReportNumberInput: Locator;
  readonly thirdPartyInvolvedRadioYes: Locator;
  readonly thirdPartyInvolvedRadioNo: Locator;
  readonly thirdPartyNameInput: Locator;
  readonly thirdPartyInsurerInput: Locator;
  readonly estimatedDamageAmountInput: Locator;
  readonly step2NextButton: Locator;
  readonly step2BackButton: Locator;
  readonly futureDateError: Locator;

  // Step 3
  readonly documentUploadInput: Locator;
  readonly uploadedFilesList: Locator;
  readonly step3NextButton: Locator;
  readonly step3BackButton: Locator;

  // Step 4
  readonly reviewPolicyNumber: Locator;
  readonly reviewClaimType: Locator;
  readonly reviewDateOfLoss: Locator;
  readonly reviewEstimatedDamage: Locator;
  readonly certifyAccuracyCheckbox: Locator;
  readonly termsAgreementCheckbox: Locator;
  readonly submitClaimButton: Locator;
  readonly step4BackButton: Locator;

  // Confirmation
  readonly successPanel: Locator;
  readonly generatedClaimNumber: Locator;
  readonly submissionMessage: Locator;
  readonly viewClaimDetailsButton: Locator;

  // Validation
  readonly requiredFieldError: Locator;
  readonly formValidationSummary: Locator;

  constructor(page: Page) {
    super(page);
    this.step1Indicator = page.locator("[data-testid='wizard-step-1']");
    this.step2Indicator = page.locator("[data-testid='wizard-step-2']");
    this.step3Indicator = page.locator("[data-testid='wizard-step-3']");
    this.step4Indicator = page.locator("[data-testid='wizard-step-4']");

    this.policyNumberSelect = page.locator("[data-testid='claim-policy-select']");
    this.claimTypeSelect = page.locator("[data-testid='claim-type-select']");
    this.claimSubTypeSelect = page.locator("[data-testid='claim-subtype-select']");
    this.claimantNameInput = page.locator("[data-testid='claimant-name-input']");
    this.claimantPhoneInput = page.locator("[data-testid='claimant-phone-input']");
    this.claimantEmailInput = page.locator("[data-testid='claimant-email-input']");
    this.step1NextButton = page.locator("[data-testid='wizard-step-1-next']");

    this.dateOfLossInput = page.locator("[data-testid='date-of-loss-input']");
    this.timeOfLossInput = page.locator("[data-testid='time-of-loss-input']");
    this.lossLocationAddressInput = page.locator(
      "[data-testid='loss-location-input']",
    );
    this.lossDescriptionInput = page.locator("[data-testid='loss-description-input']");
    this.policeReportFiledRadioYes = page.locator(
      "[data-testid='police-report-filed-yes']",
    );
    this.policeReportFiledRadioNo = page.locator(
      "[data-testid='police-report-filed-no']",
    );
    this.policeReportNumberInput = page.locator(
      "[data-testid='police-report-number-input']",
    );
    this.thirdPartyInvolvedRadioYes = page.locator(
      "[data-testid='third-party-involved-yes']",
    );
    this.thirdPartyInvolvedRadioNo = page.locator(
      "[data-testid='third-party-involved-no']",
    );
    this.thirdPartyNameInput = page.locator("[data-testid='third-party-name-input']");
    this.thirdPartyInsurerInput = page.locator(
      "[data-testid='third-party-insurer-input']",
    );
    this.estimatedDamageAmountInput = page.locator(
      "[data-testid='estimated-damage-input']",
    );
    this.step2NextButton = page.locator("[data-testid='wizard-step-2-next']");
    this.step2BackButton = page.locator("[data-testid='wizard-step-2-back']");
    this.futureDateError = page.locator("[data-testid='future-date-error']");

    this.documentUploadInput = page.locator("[data-testid='document-upload-input']");
    this.uploadedFilesList = page.locator("[data-testid='uploaded-files-list'] li");
    this.step3NextButton = page.locator("[data-testid='wizard-step-3-next']");
    this.step3BackButton = page.locator("[data-testid='wizard-step-3-back']");

    this.reviewPolicyNumber = page.locator("[data-testid='review-policy-number']");
    this.reviewClaimType = page.locator("[data-testid='review-claim-type']");
    this.reviewDateOfLoss = page.locator("[data-testid='review-date-of-loss']");
    this.reviewEstimatedDamage = page.locator(
      "[data-testid='review-estimated-damage']",
    );
    this.certifyAccuracyCheckbox = page.locator(
      "[data-testid='certify-accuracy-checkbox']",
    );
    this.termsAgreementCheckbox = page.locator(
      "[data-testid='terms-agreement-checkbox']",
    );
    this.submitClaimButton = page.locator("[data-testid='submit-claim-btn']");
    this.step4BackButton = page.locator("[data-testid='wizard-step-4-back']");

    this.successPanel = page.locator("[data-testid='claim-submission-success']");
    this.generatedClaimNumber = page.locator("[data-testid='generated-claim-number']");
    this.submissionMessage = page.locator("[data-testid='submission-message']");
    this.viewClaimDetailsButton = page.locator("[data-testid='view-claim-details-btn']");

    this.requiredFieldError = page.locator("[data-testid='required-field-error']");
    this.formValidationSummary = page.locator(
      "[data-testid='form-validation-summary']",
    );
  }

  async waitForPageLoad(): Promise<this> {
    await this.step1Indicator.waitFor({ state: 'visible' });
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- Step 1 ----

  async selectPolicyNumber(policyNumber: string): Promise<this> {
    await this.policyNumberSelect.selectOption({ label: policyNumber });
    return this;
  }

  async selectClaimType(claimType: string): Promise<this> {
    await this.claimTypeSelect.selectOption({ label: claimType });
    return this;
  }

  async selectClaimSubType(subType: string): Promise<this> {
    await this.claimSubTypeSelect.selectOption({ label: subType });
    return this;
  }

  async enterClaimantName(name: string): Promise<this> {
    await this.claimantNameInput.fill(name);
    return this;
  }

  async enterClaimantPhone(phone: string): Promise<this> {
    await this.claimantPhoneInput.fill(phone);
    return this;
  }

  async enterClaimantEmail(email: string): Promise<this> {
    await this.claimantEmailInput.fill(email);
    return this;
  }

  async clickStep1Next(): Promise<this> {
    await this.step1NextButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- Step 2 ----

  async enterDateOfLoss(date: string): Promise<this> {
    await this.dateOfLossInput.fill(date);
    return this;
  }

  async enterTimeOfLoss(time: string): Promise<this> {
    await this.timeOfLossInput.fill(time);
    return this;
  }

  async enterLossLocationAddress(address: string): Promise<this> {
    await this.lossLocationAddressInput.fill(address);
    return this;
  }

  async enterLossDescription(description: string): Promise<this> {
    await this.lossDescriptionInput.fill(description);
    return this;
  }

  async indicatePoliceReportFiled(filed: boolean, reportNumber?: string): Promise<this> {
    if (filed) {
      await this.policeReportFiledRadioYes.check();
      if (reportNumber) await this.policeReportNumberInput.fill(reportNumber);
    } else {
      await this.policeReportFiledRadioNo.check();
    }
    return this;
  }

  async indicateThirdPartyInvolved(
    involved: boolean,
    name?: string,
    insurer?: string,
  ): Promise<this> {
    if (involved) {
      await this.thirdPartyInvolvedRadioYes.check();
      if (name) await this.thirdPartyNameInput.fill(name);
      if (insurer) await this.thirdPartyInsurerInput.fill(insurer);
    } else {
      await this.thirdPartyInvolvedRadioNo.check();
    }
    return this;
  }

  async enterEstimatedDamageAmount(amount: string): Promise<this> {
    await this.estimatedDamageAmountInput.fill(amount);
    return this;
  }

  async clickStep2Next(): Promise<this> {
    await this.step2NextButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  async clickStep2Back(): Promise<this> {
    await this.step2BackButton.click();
    return this;
  }

  // ---- Step 3 ----

  async uploadDocument(filePath: string): Promise<this> {
    await this.documentUploadInput.setInputFiles(filePath);
    return this;
  }

  async getUploadedFileCount(): Promise<number> {
    return this.uploadedFilesList.count();
  }

  async clickStep3Next(): Promise<this> {
    await this.step3NextButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  async clickStep3Back(): Promise<this> {
    await this.step3BackButton.click();
    return this;
  }

  // ---- Step 4: review & submit ----

  async getReviewPolicyNumber(): Promise<string> {
    return (await this.reviewPolicyNumber.textContent())?.trim() ?? '';
  }

  async getReviewClaimType(): Promise<string> {
    return (await this.reviewClaimType.textContent())?.trim() ?? '';
  }

  async getReviewDateOfLoss(): Promise<string> {
    return (await this.reviewDateOfLoss.textContent())?.trim() ?? '';
  }

  async getReviewEstimatedDamage(): Promise<string> {
    return (await this.reviewEstimatedDamage.textContent())?.trim() ?? '';
  }

  async checkCertifyAccuracy(): Promise<this> {
    await this.certifyAccuracyCheckbox.check();
    return this;
  }

  async checkTermsAgreement(): Promise<this> {
    await this.termsAgreementCheckbox.check();
    return this;
  }

  async clickSubmitClaimButton(): Promise<this> {
    await this.submitClaimButton.click();
    await this.waitForLoadingSpinner();
    return this;
  }

  // ---- Confirmation ----

  async isSubmissionSuccessDisplayed(): Promise<boolean> {
    if (!(await this.successPanel.count())) return false;
    return this.successPanel.isVisible();
  }

  async getGeneratedClaimNumber(): Promise<string> {
    await this.generatedClaimNumber.waitFor({ state: 'visible' });
    return (await this.generatedClaimNumber.textContent())?.trim() ?? '';
  }

  async getSubmissionMessage(): Promise<string> {
    return (await this.submissionMessage.textContent())?.trim() ?? '';
  }

  async clickViewClaimDetails(): Promise<ClaimListPage> {
    await this.viewClaimDetailsButton.click();
    await this.waitForLoadingSpinner();
    return new ClaimListPage(this.page);
  }

  // ---- Validation ----

  async isFutureDateErrorDisplayed(): Promise<boolean> {
    if (!(await this.futureDateError.count())) return false;
    return this.futureDateError.isVisible();
  }

  async getFutureDateErrorMessage(): Promise<string> {
    return (await this.futureDateError.textContent())?.trim() ?? '';
  }

  async isRequiredFieldErrorDisplayed(): Promise<boolean> {
    if (!(await this.requiredFieldError.count())) return false;
    return this.requiredFieldError.isVisible();
  }

  async getFormValidationSummary(): Promise<string> {
    return (await this.formValidationSummary.textContent())?.trim() ?? '';
  }
}
