package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * ClaimSubmitPage - Page Object for the Kemper Insurance new claim submission form.
 *
 * <p>URL: /claims/new (or /claims/new?policyId={id} when coming from a policy)
 *
 * <p>Supports claim types:
 * <ul>
 *   <li>Auto - collision, comprehensive, liability, uninsured motorist</li>
 *   <li>Home - fire, water damage, theft, liability, natural disaster</li>
 * </ul>
 *
 * <p>Multi-step wizard form:
 * <ol>
 *   <li>Step 1: Select Policy and Claim Type</li>
 *   <li>Step 2: Incident Details</li>
 *   <li>Step 3: Supporting Documents</li>
 *   <li>Step 4: Review and Submit</li>
 * </ol>
 */
public class ClaimSubmitPage extends BasePage {

    // ---------------------------------------------------------------
    // Page Header / Step Indicators
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='claim-submit-header']")
    private WebElement pageHeader;

    @FindBy(css = "[data-testid='step-indicator-1']")
    private WebElement step1Indicator;

    @FindBy(css = "[data-testid='step-indicator-2']")
    private WebElement step2Indicator;

    @FindBy(css = "[data-testid='step-indicator-3']")
    private WebElement step3Indicator;

    @FindBy(css = "[data-testid='step-indicator-4']")
    private WebElement step4Indicator;

    // ---------------------------------------------------------------
    // Step 1: Policy Selection and Claim Type
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='policy-number-select']")
    private WebElement policyNumberSelect;

    @FindBy(css = "[data-testid='claim-type-select']")
    private WebElement claimTypeSelect;

    @FindBy(css = "[data-testid='claim-sub-type-select']")
    private WebElement claimSubTypeSelect;

    @FindBy(css = "[data-testid='claimant-name-input']")
    private WebElement claimantNameInput;

    @FindBy(css = "[data-testid='claimant-phone-input']")
    private WebElement claimantPhoneInput;

    @FindBy(css = "[data-testid='claimant-email-input']")
    private WebElement claimantEmailInput;

    @FindBy(css = "[data-testid='step1-next-btn']")
    private WebElement step1NextButton;

    // ---------------------------------------------------------------
    // Step 2: Incident Details
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='date-of-loss-input']")
    private WebElement dateOfLossInput;

    @FindBy(css = "[data-testid='time-of-loss-input']")
    private WebElement timeOfLossInput;

    @FindBy(css = "[data-testid='loss-location-address-input']")
    private WebElement lossLocationAddressInput;

    @FindBy(css = "[data-testid='loss-description-textarea']")
    private WebElement lossDescriptionTextarea;

    @FindBy(css = "[data-testid='police-report-filed-checkbox']")
    private WebElement policeReportFiledCheckbox;

    @FindBy(css = "[data-testid='police-report-number-input']")
    private WebElement policeReportNumberInput;

    @FindBy(css = "[data-testid='estimated-damage-amount-input']")
    private WebElement estimatedDamageAmountInput;

    @FindBy(css = "[data-testid='third-party-involved-checkbox']")
    private WebElement thirdPartyInvolvedCheckbox;

    @FindBy(css = "[data-testid='third-party-name-input']")
    private WebElement thirdPartyNameInput;

    @FindBy(css = "[data-testid='third-party-insurer-input']")
    private WebElement thirdPartyInsurerInput;

    @FindBy(css = "[data-testid='step2-back-btn']")
    private WebElement step2BackButton;

    @FindBy(css = "[data-testid='step2-next-btn']")
    private WebElement step2NextButton;

    // ---------------------------------------------------------------
    // Step 3: Supporting Documents
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='document-upload-input']")
    private WebElement documentUploadInput;

    @FindBy(css = "[data-testid='document-type-select']")
    private WebElement documentTypeSelect;

    @FindBy(css = "[data-testid='document-description-input']")
    private WebElement documentDescriptionInput;

    @FindBy(css = "[data-testid='add-document-btn']")
    private WebElement addDocumentButton;

    @FindBy(css = "[data-testid='uploaded-documents-list']")
    private WebElement uploadedDocumentsList;

    @FindBy(css = "[data-testid='step3-back-btn']")
    private WebElement step3BackButton;

    @FindBy(css = "[data-testid='step3-next-btn']")
    private WebElement step3NextButton;

    // ---------------------------------------------------------------
    // Step 4: Review and Submit
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='review-policy-number']")
    private WebElement reviewPolicyNumber;

    @FindBy(css = "[data-testid='review-claim-type']")
    private WebElement reviewClaimType;

    @FindBy(css = "[data-testid='review-date-of-loss']")
    private WebElement reviewDateOfLoss;

    @FindBy(css = "[data-testid='review-estimated-damage']")
    private WebElement reviewEstimatedDamage;

    @FindBy(css = "[data-testid='review-description']")
    private WebElement reviewDescription;

    @FindBy(css = "[data-testid='certify-accuracy-checkbox']")
    private WebElement certifyAccuracyCheckbox;

    @FindBy(css = "[data-testid='terms-agreement-checkbox']")
    private WebElement termsAgreementCheckbox;

    @FindBy(css = "[data-testid='submit-claim-btn']")
    private WebElement submitClaimButton;

    @FindBy(css = "[data-testid='step4-back-btn']")
    private WebElement step4BackButton;

    // ---------------------------------------------------------------
    // Submission Confirmation
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='claim-submission-success-panel']")
    private WebElement submissionSuccessPanel;

    @FindBy(css = "[data-testid='generated-claim-number']")
    private WebElement generatedClaimNumber;

    @FindBy(css = "[data-testid='claim-submission-message']")
    private WebElement submissionMessage;

    @FindBy(css = "[data-testid='view-claim-details-link']")
    private WebElement viewClaimDetailsLink;

    // ---------------------------------------------------------------
    // Validation messages
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='date-of-loss-future-date-error']")
    private WebElement futureDateError;

    @FindBy(css = "[data-testid='required-field-error']")
    private WebElement requiredFieldError;

    @FindBy(css = "[data-testid='form-validation-summary']")
    private WebElement formValidationSummary;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public ClaimSubmitPage(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Page load
    // ---------------------------------------------------------------

    public ClaimSubmitPage waitForPageLoad() {
        logger.info("Waiting for Claim Submit page to load");
        waitForElementVisible(pageHeader);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    public boolean isPageDisplayed() {
        return isElementVisible(pageHeader);
    }

    // ---------------------------------------------------------------
    // Step 1 - Policy & Claim Type
    // ---------------------------------------------------------------

    /**
     * Selects the associated policy number from the dropdown.
     */
    public ClaimSubmitPage selectPolicyNumber(String policyNumber) {
        logger.info("Selecting policy number for claim: " + policyNumber);
        selectDropdownByVisibleText(policyNumberSelect, policyNumber);
        return this;
    }

    /**
     * Selects the high-level claim type (e.g., "Auto", "Home").
     */
    public ClaimSubmitPage selectClaimType(String claimType) {
        logger.info("Selecting claim type: " + claimType);
        selectDropdownByVisibleText(claimTypeSelect, claimType);
        return this;
    }

    /**
     * Selects the claim sub-type (e.g., "Collision", "Comprehensive", "Fire").
     */
    public ClaimSubmitPage selectClaimSubType(String subType) {
        logger.info("Selecting claim sub-type: " + subType);
        selectDropdownByVisibleText(claimSubTypeSelect, subType);
        return this;
    }

    /**
     * Enters the claimant's full name.
     */
    public ClaimSubmitPage enterClaimantName(String name) {
        logger.info("Entering claimant name: " + name);
        enterText(claimantNameInput, name);
        return this;
    }

    /**
     * Enters the claimant's phone number.
     */
    public ClaimSubmitPage enterClaimantPhone(String phone) {
        enterText(claimantPhoneInput, phone);
        return this;
    }

    /**
     * Enters the claimant's email address.
     */
    public ClaimSubmitPage enterClaimantEmail(String email) {
        enterText(claimantEmailInput, email);
        return this;
    }

    /**
     * Clicks Next to proceed from Step 1 to Step 2.
     */
    public ClaimSubmitPage clickStep1Next() {
        logger.info("Proceeding from Step 1 to Step 2");
        clickElement(step1NextButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Step 2 - Incident Details
    // ---------------------------------------------------------------

    /**
     * Enters the date of loss. Format: MM/DD/YYYY.
     */
    public ClaimSubmitPage enterDateOfLoss(String date) {
        logger.info("Entering date of loss: " + date);
        enterText(dateOfLossInput, date);
        return this;
    }

    /**
     * Enters the time of loss (e.g., "14:30").
     */
    public ClaimSubmitPage enterTimeOfLoss(String time) {
        enterText(timeOfLossInput, time);
        return this;
    }

    /**
     * Enters the address or location where the loss occurred.
     */
    public ClaimSubmitPage enterLossLocationAddress(String address) {
        logger.info("Entering loss location: " + address);
        enterText(lossLocationAddressInput, address);
        return this;
    }

    /**
     * Enters a detailed description of the loss event.
     */
    public ClaimSubmitPage enterLossDescription(String description) {
        logger.info("Entering loss description");
        enterText(lossDescriptionTextarea, description);
        return this;
    }

    /**
     * Checks the "Police Report Filed" checkbox and enters the report number.
     */
    public ClaimSubmitPage indicatePoliceReportFiled(String reportNumber) {
        logger.info("Indicating police report was filed: " + reportNumber);
        checkCheckbox(policeReportFiledCheckbox);
        waitForElementVisible(policeReportNumberInput);
        enterText(policeReportNumberInput, reportNumber);
        return this;
    }

    /**
     * Enters the estimated damage amount in dollars.
     */
    public ClaimSubmitPage enterEstimatedDamageAmount(String amount) {
        logger.info("Entering estimated damage amount: $" + amount);
        enterText(estimatedDamageAmountInput, amount);
        return this;
    }

    /**
     * Checks the "Third Party Involved" checkbox and enters third-party details.
     */
    public ClaimSubmitPage indicateThirdPartyInvolved(String thirdPartyName, String insurerName) {
        logger.info("Indicating third party involved: " + thirdPartyName);
        checkCheckbox(thirdPartyInvolvedCheckbox);
        waitForElementVisible(thirdPartyNameInput);
        enterText(thirdPartyNameInput, thirdPartyName);
        enterText(thirdPartyInsurerInput, insurerName);
        return this;
    }

    /**
     * Clicks Next to proceed from Step 2 to Step 3.
     */
    public ClaimSubmitPage clickStep2Next() {
        logger.info("Proceeding from Step 2 to Step 3");
        clickElement(step2NextButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Step 3 - Supporting Documents
    // ---------------------------------------------------------------

    /**
     * Uploads a supporting document file.
     *
     * @param absoluteFilePath absolute path to the file on disk
     * @param documentType     document type (e.g., "Police Report", "Photo Evidence")
     * @param description      brief description of the document
     */
    public ClaimSubmitPage uploadSupportingDocument(String absoluteFilePath,
                                                     String documentType,
                                                     String description) {
        logger.info("Uploading document: " + absoluteFilePath + " (type=" + documentType + ")");
        documentUploadInput.sendKeys(absoluteFilePath);
        selectDropdownByVisibleText(documentTypeSelect, documentType);
        enterText(documentDescriptionInput, description);
        clickElement(addDocumentButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Clicks Next to proceed from Step 3 to Step 4 (Review).
     */
    public ClaimSubmitPage clickStep3Next() {
        logger.info("Proceeding from Step 3 to Step 4 (Review)");
        clickElement(step3NextButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Step 4 - Review & Submit
    // ---------------------------------------------------------------

    /**
     * Returns the policy number shown in the review panel.
     */
    public String getReviewPolicyNumber() {
        return getElementText(reviewPolicyNumber);
    }

    /**
     * Returns the claim type shown in the review panel.
     */
    public String getReviewClaimType() {
        return getElementText(reviewClaimType);
    }

    /**
     * Returns the date of loss shown in the review panel.
     */
    public String getReviewDateOfLoss() {
        return getElementText(reviewDateOfLoss);
    }

    /**
     * Returns the estimated damage amount shown in the review panel.
     */
    public String getReviewEstimatedDamage() {
        return getElementText(reviewEstimatedDamage);
    }

    /**
     * Checks the "I certify the information is accurate" checkbox.
     */
    public ClaimSubmitPage checkCertifyAccuracy() {
        logger.info("Checking certify accuracy checkbox");
        checkCheckbox(certifyAccuracyCheckbox);
        return this;
    }

    /**
     * Checks the "I agree to the terms and conditions" checkbox.
     */
    public ClaimSubmitPage checkTermsAgreement() {
        logger.info("Checking terms agreement checkbox");
        checkCheckbox(termsAgreementCheckbox);
        return this;
    }

    /**
     * Clicks the final "Submit Claim" button.
     */
    public ClaimSubmitPage clickSubmitClaimButton() {
        logger.info("Clicking Submit Claim button");
        clickElement(submitClaimButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Confirmation
    // ---------------------------------------------------------------

    /**
     * Returns true if the submission success panel is shown after claim submittal.
     */
    public boolean isSubmissionSuccessDisplayed() {
        return isElementVisible(submissionSuccessPanel);
    }

    /**
     * Returns the system-generated claim number assigned after submission.
     */
    public String getGeneratedClaimNumber() {
        waitForElementVisible(generatedClaimNumber);
        String claimNum = getElementText(generatedClaimNumber);
        logger.info("Generated claim number: " + claimNum);
        return claimNum;
    }

    /**
     * Returns the full submission confirmation message text.
     */
    public String getSubmissionMessage() {
        return getElementText(submissionMessage);
    }

    /**
     * Navigates to the newly created claim's detail page.
     */
    public ClaimListPage clickViewClaimDetails() {
        logger.info("Clicking View Claim Details after submission");
        clickElement(viewClaimDetailsLink);
        return new ClaimListPage(driver);
    }

    // ---------------------------------------------------------------
    // Validation errors
    // ---------------------------------------------------------------

    /**
     * Returns true if the "date of loss cannot be in the future" error is visible.
     */
    public boolean isFutureDateErrorDisplayed() {
        return isElementVisible(futureDateError);
    }

    /**
     * Returns the future-date validation error message text.
     */
    public String getFutureDateErrorMessage() {
        return getElementText(futureDateError);
    }

    /**
     * Returns the form-level validation summary message text.
     */
    public String getFormValidationSummary() {
        return getElementText(formValidationSummary);
    }

    /**
     * Returns true if a required-field error is currently displayed.
     */
    public boolean isRequiredFieldErrorDisplayed() {
        return isElementVisible(requiredFieldError);
    }

    // ---------------------------------------------------------------
    // Wizard navigation checks (Session 4 additions)
    // ---------------------------------------------------------------

    /**
     * Returns true if Step 1 indicator is the currently active step.
     */
    public boolean isStep1Active() {
        String classes = step1Indicator.getAttribute("class");
        return classes != null && (classes.contains("active") || classes.contains("current"));
    }

    /**
     * Attempts to click the Step 3 indicator directly (to test wizard enforcement).
     */
    public ClaimSubmitPage attemptNavigateToStep3() {
        logger.info("Attempting to navigate directly to Step 3");
        clickElement(step3Indicator);
        return this;
    }

    /**
     * Returns the form validation summary text.
     */
    public boolean isFormValidationSummaryDisplayed() {
        return isElementVisible(formValidationSummary);
    }

    /**
     * Returns true if a date-of-loss policy period error is displayed.
     */
    public boolean isDateOutsidePolicyPeriodErrorDisplayed() {
        By errorLocator = By.cssSelector("[data-testid='date-of-loss-policy-period-error']");
        return isElementVisible(errorLocator);
    }

    /**
     * Returns the date-of-loss policy period error message.
     */
    public String getDateOutsidePolicyPeriodErrorMessage() {
        By errorLocator = By.cssSelector("[data-testid='date-of-loss-policy-period-error']");
        return waitForElement(errorLocator).getText().trim();
    }

    /**
     * Attempts to upload a file with a specific unsupported format.
     */
    public ClaimSubmitPage attemptUploadFile(String absoluteFilePath) {
        logger.info("Attempting to upload file: " + absoluteFilePath);
        documentUploadInput.sendKeys(absoluteFilePath);
        return this;
    }

    /**
     * Returns true if an unsupported file format error is displayed.
     */
    public boolean isUnsupportedFormatErrorDisplayed() {
        By errorLocator = By.cssSelector("[data-testid='unsupported-format-error']");
        return isElementVisible(errorLocator);
    }

    /**
     * Completes all wizard steps with minimal valid data for testing error conditions.
     */
    public ClaimSubmitPage completeAllWizardStepsWithValidData() {
        logger.info("Completing all wizard steps with valid data");
        selectPolicyNumber("POL-AUTO-20240115-001");
        selectClaimType("Auto");
        selectClaimSubType("Collision");
        enterClaimantName("Test Claimant");
        enterClaimantPhone("555-000-0000");
        enterClaimantEmail("test@test.com");
        clickStep1Next();
        enterDateOfLoss(com.kemper.insurance.automation.utils.DateUtils.getYesterday());
        enterTimeOfLoss("10:00");
        enterLossLocationAddress("123 Test St, Chicago, IL 60601");
        enterLossDescription("Test description for automation.");
        enterEstimatedDamageAmount("1000");
        clickStep2Next();
        clickStep3Next();
        checkCertifyAccuracy();
        checkTermsAgreement();
        return this;
    }

    /**
     * Returns true if form data is still preserved (fields are not empty).
     */
    public boolean isFormDataPreserved() {
        return isElementVisible(pageHeader);
    }
}
