package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * PolicyDetailPage - Page Object for the Kemper Insurance policy detail / edit screen.
 *
 * <p>URL: /policies/{policyId} (view) or /policies/new (create)
 *
 * <p>This single page object handles both view mode (read-only fields)
 * and edit mode (form fields) for a policy record, as the portal uses
 * the same route with inline field editing.
 */
public class PolicyDetailPage extends BasePage {

    // ---------------------------------------------------------------
    // Page Header
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='policy-detail-header']")
    private WebElement pageHeader;

    @FindBy(css = "[data-testid='policy-number-display']")
    private WebElement policyNumberDisplay;

    @FindBy(css = "[data-testid='policy-status-badge']")
    private WebElement policyStatusBadge;

    @FindBy(css = "[data-testid='policy-edit-btn']")
    private WebElement editButton;

    @FindBy(css = "[data-testid='policy-save-btn']")
    private WebElement saveButton;

    @FindBy(css = "[data-testid='policy-cancel-edit-btn']")
    private WebElement cancelEditButton;

    @FindBy(css = "[data-testid='policy-cancel-policy-btn']")
    private WebElement cancelPolicyButton;

    @FindBy(css = "[data-testid='policy-renew-btn']")
    private WebElement renewButton;

    // ---------------------------------------------------------------
    // Policy Information Fields (view/edit)
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='coverage-type-select']")
    private WebElement coverageTypeSelect;

    @FindBy(css = "[data-testid='coverage-type-display']")
    private WebElement coverageTypeDisplay;

    @FindBy(css = "[data-testid='policyholder-name-input']")
    private WebElement policyholderNameInput;

    @FindBy(css = "[data-testid='policyholder-name-display']")
    private WebElement policyholderNameDisplay;

    @FindBy(css = "[data-testid='policyholder-dob-input']")
    private WebElement policyholderDobInput;

    @FindBy(css = "[data-testid='effective-date-input']")
    private WebElement effectiveDateInput;

    @FindBy(css = "[data-testid='effective-date-display']")
    private WebElement effectiveDateDisplay;

    @FindBy(css = "[data-testid='expiration-date-input']")
    private WebElement expirationDateInput;

    @FindBy(css = "[data-testid='expiration-date-display']")
    private WebElement expirationDateDisplay;

    @FindBy(css = "[data-testid='coverage-limit-input']")
    private WebElement coverageLimitInput;

    @FindBy(css = "[data-testid='coverage-limit-display']")
    private WebElement coverageLimitDisplay;

    @FindBy(css = "[data-testid='deductible-amount-input']")
    private WebElement deductibleAmountInput;

    @FindBy(css = "[data-testid='deductible-amount-display']")
    private WebElement deductibleAmountDisplay;

    @FindBy(css = "[data-testid='annual-premium-input']")
    private WebElement annualPremiumInput;

    @FindBy(css = "[data-testid='annual-premium-display']")
    private WebElement annualPremiumDisplay;

    @FindBy(css = "[data-testid='insured-property-address-input']")
    private WebElement insuredPropertyAddressInput;

    @FindBy(css = "[data-testid='insured-property-address-display']")
    private WebElement insuredPropertyAddressDisplay;

    // ---------------------------------------------------------------
    // Auto Insurance Specific
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='vehicle-vin-input']")
    private WebElement vehicleVinInput;

    @FindBy(css = "[data-testid='vehicle-make-input']")
    private WebElement vehicleMakeInput;

    @FindBy(css = "[data-testid='vehicle-model-input']")
    private WebElement vehicleModelInput;

    @FindBy(css = "[data-testid='vehicle-year-input']")
    private WebElement vehicleYearInput;

    // ---------------------------------------------------------------
    // Home Insurance Specific
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='property-type-select']")
    private WebElement propertyTypeSelect;

    @FindBy(css = "[data-testid='year-built-input']")
    private WebElement yearBuiltInput;

    @FindBy(css = "[data-testid='square-footage-input']")
    private WebElement squareFootageInput;

    // ---------------------------------------------------------------
    // Claims tab
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='claims-tab']")
    private WebElement claimsTab;

    @FindBy(css = "[data-testid='policy-claims-list']")
    private WebElement policyClaimsList;

    @FindBy(css = "[data-testid='policy-claim-row']")
    private List<WebElement> policyClaimRows;

    @FindBy(css = "[data-testid='file-claim-from-policy-btn']")
    private WebElement fileClaimFromPolicyButton;

    // ---------------------------------------------------------------
    // Validation
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='save-success-toast']")
    private WebElement saveSuccessToast;

    @FindBy(css = "[data-testid='cancel-policy-confirm-dialog']")
    private WebElement cancelPolicyConfirmDialog;

    @FindBy(css = "[data-testid='cancel-policy-confirm-btn']")
    private WebElement confirmCancelPolicyButton;

    @FindBy(css = "[data-testid='cancel-policy-reason-select']")
    private WebElement cancelReasonSelect;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public PolicyDetailPage(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Page load
    // ---------------------------------------------------------------

    public PolicyDetailPage waitForPageLoad() {
        logger.info("Waiting for Policy Detail page to load");
        waitForElementVisible(pageHeader);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    public boolean isPageDisplayed() {
        return isElementVisible(pageHeader);
    }

    // ---------------------------------------------------------------
    // View mode accessors
    // ---------------------------------------------------------------

    public String getPolicyNumber() {
        return getElementText(policyNumberDisplay);
    }

    public String getPolicyStatus() {
        return getElementText(policyStatusBadge);
    }

    public String getCoverageType() {
        return getElementText(coverageTypeDisplay);
    }

    public String getPolicyholderName() {
        return getElementText(policyholderNameDisplay);
    }

    public String getEffectiveDate() {
        return getElementText(effectiveDateDisplay);
    }

    public String getExpirationDate() {
        return getElementText(expirationDateDisplay);
    }

    public String getCoverageLimit() {
        return getElementText(coverageLimitDisplay);
    }

    public String getDeductibleAmount() {
        return getElementText(deductibleAmountDisplay);
    }

    public String getAnnualPremium() {
        return getElementText(annualPremiumDisplay);
    }

    public String getInsuredPropertyAddress() {
        return getElementText(insuredPropertyAddressDisplay);
    }

    // ---------------------------------------------------------------
    // Edit mode actions
    // ---------------------------------------------------------------

    /**
     * Clicks the Edit button to enter edit mode for the policy.
     */
    public PolicyDetailPage clickEditButton() {
        logger.info("Clicking Edit button for policy: " + getPolicyNumber());
        clickElement(editButton);
        return this;
    }

    /**
     * Enters the policyholder full name.
     */
    public PolicyDetailPage enterPolicyholderName(String name) {
        logger.info("Entering policyholder name: " + name);
        enterText(policyholderNameInput, name);
        return this;
    }

    /**
     * Selects the coverage type from the dropdown.
     */
    public PolicyDetailPage selectCoverageType(String coverageType) {
        logger.info("Selecting coverage type: " + coverageType);
        selectDropdownByVisibleText(coverageTypeSelect, coverageType);
        return this;
    }

    /**
     * Enters the policy effective (start) date. Format: MM/DD/YYYY.
     */
    public PolicyDetailPage enterEffectiveDate(String date) {
        logger.info("Entering effective date: " + date);
        enterText(effectiveDateInput, date);
        return this;
    }

    /**
     * Enters the policy expiration (end) date. Format: MM/DD/YYYY.
     */
    public PolicyDetailPage enterExpirationDate(String date) {
        logger.info("Entering expiration date: " + date);
        enterText(expirationDateInput, date);
        return this;
    }

    /**
     * Enters the maximum coverage limit amount (numeric, e.g., "250000").
     */
    public PolicyDetailPage enterCoverageLimit(String amount) {
        logger.info("Entering coverage limit: " + amount);
        enterText(coverageLimitInput, amount);
        return this;
    }

    /**
     * Enters the deductible amount (e.g., "1000").
     */
    public PolicyDetailPage enterDeductibleAmount(String amount) {
        logger.info("Entering deductible amount: " + amount);
        enterText(deductibleAmountInput, amount);
        return this;
    }

    /**
     * Enters the annual premium amount.
     */
    public PolicyDetailPage enterAnnualPremium(String amount) {
        logger.info("Entering annual premium: " + amount);
        enterText(annualPremiumInput, amount);
        return this;
    }

    /**
     * Enters the insured property street address.
     */
    public PolicyDetailPage enterInsuredPropertyAddress(String address) {
        logger.info("Entering insured property address: " + address);
        enterText(insuredPropertyAddressInput, address);
        return this;
    }

    // Auto-specific fields

    public PolicyDetailPage enterVehicleVin(String vin) {
        logger.info("Entering vehicle VIN: " + vin);
        enterText(vehicleVinInput, vin);
        return this;
    }

    public PolicyDetailPage enterVehicleMake(String make) {
        enterText(vehicleMakeInput, make);
        return this;
    }

    public PolicyDetailPage enterVehicleModel(String model) {
        enterText(vehicleModelInput, model);
        return this;
    }

    public PolicyDetailPage enterVehicleYear(String year) {
        enterText(vehicleYearInput, year);
        return this;
    }

    // Home-specific fields

    public PolicyDetailPage selectPropertyType(String propertyType) {
        logger.info("Selecting property type: " + propertyType);
        selectDropdownByVisibleText(propertyTypeSelect, propertyType);
        return this;
    }

    public PolicyDetailPage enterYearBuilt(String year) {
        enterText(yearBuiltInput, year);
        return this;
    }

    public PolicyDetailPage enterSquareFootage(String sqft) {
        enterText(squareFootageInput, sqft);
        return this;
    }

    // ---------------------------------------------------------------
    // Save / Cancel actions
    // ---------------------------------------------------------------

    /**
     * Clicks the Save button and waits for the success toast.
     */
    public PolicyDetailPage clickSaveButton() {
        logger.info("Clicking Save button");
        clickElement(saveButton);
        waitForElementVisible(saveSuccessToast);
        return this;
    }

    /**
     * Clicks the Cancel (discard changes) button.
     */
    public PolicyDetailPage clickCancelEditButton() {
        logger.info("Clicking Cancel Edit button - discarding changes");
        clickElement(cancelEditButton);
        return this;
    }

    /**
     * Returns the text of the save success toast notification.
     */
    public String getSaveSuccessMessage() {
        return getElementText(saveSuccessToast);
    }

    // ---------------------------------------------------------------
    // Cancel policy workflow
    // ---------------------------------------------------------------

    /**
     * Initiates policy cancellation:
     * 1. Clicks Cancel Policy button
     * 2. Selects cancellation reason
     * 3. Confirms cancellation in the dialog
     */
    public PolicyDetailPage cancelPolicy(String cancellationReason) {
        logger.info("Cancelling policy. Reason: " + cancellationReason);
        clickElement(cancelPolicyButton);
        waitForElementVisible(cancelPolicyConfirmDialog);
        selectDropdownByVisibleText(cancelReasonSelect, cancellationReason);
        clickElement(confirmCancelPolicyButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Clicks the Renew Policy button.
     */
    public PolicyDetailPage clickRenewButton() {
        logger.info("Clicking Renew Policy button");
        clickElement(renewButton);
        return this;
    }

    // ---------------------------------------------------------------
    // Claims tab
    // ---------------------------------------------------------------

    /**
     * Clicks the Claims tab on the policy detail page.
     */
    public PolicyDetailPage clickClaimsTab() {
        logger.info("Clicking Claims tab");
        clickElement(claimsTab);
        waitForElementVisible(policyClaimsList);
        return this;
    }

    /**
     * Returns the number of claims listed on the Claims tab.
     */
    public int getLinkedClaimCount() {
        return policyClaimRows.size();
    }

    /**
     * Returns the claim number from the specified row of the claims tab (0-indexed).
     */
    public String getLinkedClaimNumberAtRow(int rowIndex) {
        return policyClaimRows.get(rowIndex)
            .findElement(By.cssSelector("[data-testid='linked-claim-number']"))
            .getText().trim();
    }

    /**
     * Clicks "File New Claim" button from within the policy detail page.
     */
    public ClaimSubmitPage clickFileClaimFromPolicy() {
        logger.info("Clicking File New Claim from policy detail");
        clickElement(fileClaimFromPolicyButton);
        return new ClaimSubmitPage(driver);
    }

    // ---------------------------------------------------------------
    // Read-only field checks (Session 4 additions)
    // ---------------------------------------------------------------

    /**
     * Returns true if the policy number field is read-only (not editable).
     */
    public boolean isPolicyNumberFieldReadOnly() {
        return !isElementEnabled(policyNumberDisplay) ||
            "true".equals(getAttributeValue(policyNumberDisplay, "readonly")) ||
            "true".equals(getAttributeValue(policyNumberDisplay, "aria-readonly"));
    }

    /**
     * Returns true if the effective date field is read-only.
     */
    public boolean isEffectiveDateFieldReadOnly() {
        return !isElementEnabled(effectiveDateDisplay) ||
            "true".equals(getAttributeValue(effectiveDateDisplay, "readonly")) ||
            "true".equals(getAttributeValue(effectiveDateDisplay, "aria-readonly"));
    }

    /**
     * Returns true if the coverage type field is read-only.
     */
    public boolean isCoverageTypeFieldReadOnly() {
        return !isElementEnabled(coverageTypeDisplay) ||
            "true".equals(getAttributeValue(coverageTypeDisplay, "readonly")) ||
            "true".equals(getAttributeValue(coverageTypeDisplay, "aria-readonly"));
    }

    /**
     * Returns true if a validation error for effective date is displayed.
     */
    public boolean isEffectiveDateValidationErrorDisplayed() {
        By errorLocator = By.cssSelector("[data-testid='effective-date-validation-error']");
        return isElementVisible(errorLocator);
    }

    /**
     * Returns the effective date validation error message text.
     */
    public String getEffectiveDateValidationError() {
        By errorLocator = By.cssSelector("[data-testid='effective-date-validation-error']");
        return waitForElement(errorLocator).getText().trim();
    }

    /**
     * Returns true if a duplicate VIN error is displayed.
     */
    public boolean isDuplicateVinErrorDisplayed() {
        By errorLocator = By.cssSelector("[data-testid='duplicate-vin-error']");
        return isElementVisible(errorLocator);
    }
}
