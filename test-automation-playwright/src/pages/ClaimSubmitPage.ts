import { Page, Locator, expect } from '@playwright/test';

export class ClaimSubmitPage {
  readonly page: Page;

  // Page header / step indicators
  readonly pageHeader: Locator;
  readonly step1Indicator: Locator;
  readonly step2Indicator: Locator;
  readonly step3Indicator: Locator;
  readonly step4Indicator: Locator;

  // Step 1: Policy selection and claim type
  readonly policyNumberSelect: Locator;
  readonly claimTypeSelect: Locator;
  readonly claimSubTypeSelect: Locator;
  readonly claimantNameInput: Locator;
  readonly claimantPhoneInput: Locator;
  readonly claimantEmailInput: Locator;
  readonly step1NextButton: Locator;

  // Step 2: Incident details
  readonly dateOfLossInput: Locator;
  readonly timeOfLossInput: Locator;
  readonly lossLocationAddressInput: Locator;
  readonly lossDescriptionTextarea: Locator;
  readonly policeReportFiledCheckbox: Locator;
  readonly policeReportNumberInput: Locator;
  readonly estimatedDamageAmountInput: Locator;
  readonly thirdPartyInvolvedCheckbox: Locator;
  readonly thirdPartyNameInput: Locator;
  readonly thirdPartyInsurerInput: Locator;
  readonly step2BackButton: Locator;
  readonly step2NextButton: Locator;

  // Step 3: Supporting documents
  readonly documentUploadInput: Locator;
  readonly documentTypeSelect: Locator;
  readonly documentDescriptionInput: Locator;
  readonly addDocumentButton: Locator;
  readonly uploadedDocumentsList: Locator;
  readonly step3BackButton: Locator;
  readonly step3NextButton: Locator;

  // Step 4: Review and submit
  readonly reviewPolicyNumber: Locator;
  readonly reviewClaimType: Locator;
  readonly reviewDateOfLoss: Locator;
  readonly reviewEstimatedDamage: Locator;
  readonly reviewDescription: Locator;
  readonly certifyAccuracyCheckbox: Locator;
  readonly termsAgreementCheckbox: Locator;
  readonly submitClaimButton: Locator;
  readonly step4BackButton: Locator;

  // Submission confirmation
  readonly submissionSuccessPanel: Locator;
  readonly generatedClaimNumber: Locator;
  readonly submissionMessage: Locator;
  readonly viewClaimDetailsLink: Locator;

  // Validation messages
  readonly futureDateError: Locator;
  readonly requiredFieldError: Locator;
  readonly formValidationSummary: Locator;

  // State indicators
  readonly loadingSpinner: Locator;

  constructor(page: Page) {
    this.page = page;

    this.pageHeader = page.locator("[data-testid='claim-submit-header']");
    this.step1Indicator = page.locator("[data-testid='step-indicator-1']");
    this.step2Indicator = page.locator("[data-testid='step-indicator-2']");
    this.step3Indicator = page.locator("[data-testid='step-indicator-3']");
    this.step4Indicator = page.locator("[data-testid='step-indicator-4']");

    this.policyNumberSelect = page.locator("[data-testid='policy-number-select']");
    this.claimTypeSelect = page.locator("[data-testid='claim-type-select']");
    this.claimSubTypeSelect = page.locator("[data-testid='claim-sub-type-select']");
    this.claimantNameInput = page.locator("[data-testid='claimant-name-input']");
    this.claimantPhoneInput = page.locator("[data-testid='claimant-phone-input']");
    this.claimantEmailInput = page.locator("[data-testid='claimant-email-input']");
    this.step1NextButton = page.locator("[data-testid='step1-next-btn']");

    this.dateOfLossInput = page.locator("[data-testid='date-of-loss-input']");
    this.timeOfLossInput = page.locator("[data-testid='time-of-loss-input']");
    this.lossLocationAddressInput = page.locator("[data-testid='loss-location-address-input']");
    this.lossDescriptionTextarea = page.locator("[data-testid='loss-description-textarea']");
    this.policeReportFiledCheckbox = page.locator("[data-testid='police-report-filed-checkbox']");
    this.policeReportNumberInput = page.locator("[data-testid='police-report-number-input']");
    this.estimatedDamageAmountInput = page.locator("[data-testid='estimated-damage-amount-input']");
    this.thirdPartyInvolvedCheckbox = page.locator("[data-testid='third-party-involved-checkbox']");
    this.thirdPartyNameInput = page.locator("[data-testid='third-party-name-input']");
    this.thirdPartyInsurerInput = page.locator("[data-testid='third-party-insurer-input']");
    this.step2BackButton = page.locator("[data-testid='step2-back-btn']");
    this.step2NextButton = page.locator("[data-testid='step2-next-btn']");

    this.documentUploadInput = page.locator("[data-testid='document-upload-input']");
    this.documentTypeSelect = page.locator("[data-testid='document-type-select']");
    this.documentDescriptionInput = page.locator("[data-testid='document-description-input']");
    this.addDocumentButton = page.locator("[data-testid='add-document-btn']");
    this.uploadedDocumentsList = page.locator("[data-testid='uploaded-documents-list']");
    this.step3BackButton = page.locator("[data-testid='step3-back-btn']");
    this.step3NextButton = page.locator("[data-testid='step3-next-btn']");

    this.reviewPolicyNumber = page.locator("[data-testid='review-policy-number']");
    this.reviewClaimType = page.locator("[data-testid='review-claim-type']");
    this.reviewDateOfLoss = page.locator("[data-testid='review-date-of-loss']");
    this.reviewEstimatedDamage = page.locator("[data-testid='review-estimated-damage']");
    this.reviewDescription = page.locator("[data-testid='review-description']");
    this.certifyAccuracyCheckbox = page.locator("[data-testid='certify-accuracy-checkbox']");
    this.termsAgreementCheckbox = page.locator("[data-testid='terms-agreement-checkbox']");
    this.submitClaimButton = page.locator("[data-testid='submit-claim-btn']");
    this.step4BackButton = page.locator("[data-testid='step4-back-btn']");

    this.submissionSuccessPanel = page.locator("[data-testid='claim-submission-success-panel']");
    this.generatedClaimNumber = page.locator("[data-testid='generated-claim-number']");
    this.submissionMessage = page.locator("[data-testid='claim-submission-message']");
    this.viewClaimDetailsLink = page.locator("[data-testid='view-claim-details-link']");

    this.futureDateError = page.locator("[data-testid='date-of-loss-future-date-error']");
    this.requiredFieldError = page.locator("[data-testid='required-field-error']");
    this.formValidationSummary = page.locator("[data-testid='form-validation-summary']");

    this.loadingSpinner = page.locator("[data-testid='loading-indicator']");
  }

  // Navigation
  async goto(): Promise<void> {
    await this.page.goto('/claims/new');
    await this.waitForPageLoad();
  }

  async waitForPageLoad(): Promise<void> {
    await this.pageHeader.waitFor({ state: 'visible' });
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Step 1 actions
  async selectPolicyNumber(policyNumber: string): Promise<void> {
    await this.policyNumberSelect.selectOption({ label: policyNumber });
  }

  async selectClaimType(claimType: string): Promise<void> {
    await this.claimTypeSelect.selectOption({ label: claimType });
  }

  async selectClaimSubType(subType: string): Promise<void> {
    await this.claimSubTypeSelect.selectOption({ label: subType });
  }

  async fillClaimantName(name: string): Promise<void> {
    await this.claimantNameInput.fill(name);
  }

  async fillClaimantPhone(phone: string): Promise<void> {
    await this.claimantPhoneInput.fill(phone);
  }

  async fillClaimantEmail(email: string): Promise<void> {
    await this.claimantEmailInput.fill(email);
  }

  async fillClaimantDetails(data: { name: string; phone: string; email: string }): Promise<void> {
    await this.fillClaimantName(data.name);
    await this.fillClaimantPhone(data.phone);
    await this.fillClaimantEmail(data.email);
  }

  async clickStep1Next(): Promise<void> {
    await this.step1NextButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  // Step 2 actions
  async fillDateOfLoss(date: string): Promise<void> {
    await this.dateOfLossInput.fill(date);
  }

  async fillTimeOfLoss(time: string): Promise<void> {
    await this.timeOfLossInput.fill(time);
  }

  async fillLossLocationAddress(address: string): Promise<void> {
    await this.lossLocationAddressInput.fill(address);
  }

  async fillLossDescription(description: string): Promise<void> {
    await this.lossDescriptionTextarea.fill(description);
  }

  async fillEstimatedDamageAmount(amount: string): Promise<void> {
    await this.estimatedDamageAmountInput.fill(amount);
  }

  async fillIncidentDetails(data: {
    dateOfLoss: string;
    timeOfLoss: string;
    location: string;
    description: string;
    estimatedDamage: string;
  }): Promise<void> {
    await this.fillDateOfLoss(data.dateOfLoss);
    await this.fillTimeOfLoss(data.timeOfLoss);
    await this.fillLossLocationAddress(data.location);
    await this.fillLossDescription(data.description);
    await this.fillEstimatedDamageAmount(data.estimatedDamage);
  }

  async indicatePoliceReportFiled(reportNumber: string): Promise<void> {
    await this.policeReportFiledCheckbox.check();
    await this.policeReportNumberInput.waitFor({ state: 'visible' });
    await this.policeReportNumberInput.fill(reportNumber);
  }

  async indicateThirdPartyInvolved(name: string, insurer: string): Promise<void> {
    await this.thirdPartyInvolvedCheckbox.check();
    await this.thirdPartyNameInput.waitFor({ state: 'visible' });
    await this.thirdPartyNameInput.fill(name);
    await this.thirdPartyInsurerInput.fill(insurer);
  }

  async clickStep2Next(): Promise<void> {
    await this.step2NextButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clickStep2Back(): Promise<void> {
    await this.step2BackButton.click();
  }

  // Step 3 actions
  async uploadSupportingDocument(
    filePath: string,
    documentType: string,
    description: string
  ): Promise<void> {
    await this.documentUploadInput.setInputFiles(filePath);
    await this.documentTypeSelect.selectOption({ label: documentType });
    await this.documentDescriptionInput.fill(description);
    await this.addDocumentButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clickStep3Next(): Promise<void> {
    await this.step3NextButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async clickStep3Back(): Promise<void> {
    await this.step3BackButton.click();
  }

  // Step 4 actions
  async checkCertifyAccuracy(): Promise<void> {
    await this.certifyAccuracyCheckbox.check();
  }

  async checkTermsAgreement(): Promise<void> {
    await this.termsAgreementCheckbox.check();
  }

  async clickSubmitClaim(): Promise<void> {
    await this.submitClaimButton.click();
    await this.loadingSpinner.waitFor({ state: 'hidden' }).catch(() => {});
  }

  async reviewAndSubmit(): Promise<void> {
    await this.checkCertifyAccuracy();
    await this.checkTermsAgreement();
    await this.clickSubmitClaim();
  }

  // Assertions
  async assertPageDisplayed(): Promise<void> {
    await expect(this.pageHeader).toBeVisible();
  }

  async assertSubmissionSuccess(): Promise<void> {
    await expect(this.submissionSuccessPanel).toBeVisible();
  }

  async assertClaimNumberGenerated(): Promise<void> {
    await expect(this.generatedClaimNumber).toBeVisible();
    const claimNumber = await this.generatedClaimNumber.textContent();
    expect(claimNumber).toBeTruthy();
  }

  async assertFutureDateError(): Promise<void> {
    await expect(this.futureDateError).toBeVisible();
  }

  async assertRequiredFieldError(): Promise<void> {
    await expect(this.requiredFieldError).toBeVisible();
  }

  async assertFormValidationSummary(): Promise<void> {
    await expect(this.formValidationSummary).toBeVisible();
  }

  async assertDocumentUploaded(): Promise<void> {
    await expect(this.uploadedDocumentsList).toBeVisible();
  }

  async assertOnStep(step: number): Promise<void> {
    const indicator = this.page.locator(`[data-testid='step-indicator-${step}']`);
    await expect(indicator).toBeVisible();
  }

  // Query methods
  async getGeneratedClaimNumber(): Promise<string> {
    return (await this.generatedClaimNumber.textContent()) || '';
  }

  async getReviewPolicyNumber(): Promise<string> {
    return (await this.reviewPolicyNumber.textContent()) || '';
  }

  async getReviewClaimType(): Promise<string> {
    return (await this.reviewClaimType.textContent()) || '';
  }

  async getReviewDateOfLoss(): Promise<string> {
    return (await this.reviewDateOfLoss.textContent()) || '';
  }

  async getReviewEstimatedDamage(): Promise<string> {
    return (await this.reviewEstimatedDamage.textContent()) || '';
  }

  async isPageDisplayed(): Promise<boolean> {
    return this.pageHeader.isVisible();
  }
}
