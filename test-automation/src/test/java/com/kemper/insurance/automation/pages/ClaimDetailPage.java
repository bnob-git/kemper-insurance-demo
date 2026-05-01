package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * ClaimDetailPage - Page Object for the Kemper Insurance claim detail view.
 *
 * <p>URL: /claims/{claimId}
 *
 * <p>Displays full claim information including:
 * <ul>
 *   <li>Claim summary (number, type, status, dates)</li>
 *   <li>Incident details and loss description</li>
 *   <li>Adjuster assignment and contact information</li>
 *   <li>Status history timeline</li>
 *   <li>Attached documents list</li>
 *   <li>Payment/settlement information</li>
 *   <li>Denial reason (when applicable)</li>
 * </ul>
 */
public class ClaimDetailPage extends BasePage {

    // ---------------------------------------------------------------
    // Claim Summary
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='claim-detail-header']")
    private WebElement pageHeader;

    @FindBy(css = "[data-testid='claim-number-display']")
    private WebElement claimNumberDisplay;

    @FindBy(css = "[data-testid='claim-status-badge']")
    private WebElement claimStatusBadge;

    @FindBy(css = "[data-testid='claim-type-display']")
    private WebElement claimTypeDisplay;

    @FindBy(css = "[data-testid='claim-sub-type-display']")
    private WebElement claimSubTypeDisplay;

    @FindBy(css = "[data-testid='associated-policy-number']")
    private WebElement associatedPolicyNumber;

    @FindBy(css = "[data-testid='date-submitted-display']")
    private WebElement dateSubmittedDisplay;

    @FindBy(css = "[data-testid='date-of-loss-display']")
    private WebElement dateOfLossDisplay;

    @FindBy(css = "[data-testid='last-updated-display']")
    private WebElement lastUpdatedDisplay;

    @FindBy(css = "[data-testid='claimant-name-display']")
    private WebElement claimantNameDisplay;

    @FindBy(css = "[data-testid='estimated-damage-display']")
    private WebElement estimatedDamageDisplay;

    @FindBy(css = "[data-testid='approved-amount-display']")
    private WebElement approvedAmountDisplay;

    // ---------------------------------------------------------------
    // Incident Details
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='loss-description-display']")
    private WebElement lossDescriptionDisplay;

    @FindBy(css = "[data-testid='loss-location-display']")
    private WebElement lossLocationDisplay;

    @FindBy(css = "[data-testid='police-report-number-display']")
    private WebElement policeReportNumberDisplay;

    // ---------------------------------------------------------------
    // Adjuster Information
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='adjuster-name-display']")
    private WebElement adjusterNameDisplay;

    @FindBy(css = "[data-testid='adjuster-phone-display']")
    private WebElement adjusterPhoneDisplay;

    @FindBy(css = "[data-testid='adjuster-email-display']")
    private WebElement adjusterEmailDisplay;

    // ---------------------------------------------------------------
    // Status History Timeline
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='status-history-section']")
    private WebElement statusHistorySection;

    @FindBy(css = "[data-testid='status-history-entry']")
    private List<WebElement> statusHistoryEntries;

    // ---------------------------------------------------------------
    // Denial Information
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='denial-reason-section']")
    private WebElement denialReasonSection;

    @FindBy(css = "[data-testid='denial-reason-code']")
    private WebElement denialReasonCode;

    @FindBy(css = "[data-testid='denial-reason-description']")
    private WebElement denialReasonDescription;

    @FindBy(css = "[data-testid='denial-date-display']")
    private WebElement denialDateDisplay;

    @FindBy(css = "[data-testid='appeal-claim-btn']")
    private WebElement appealClaimButton;

    // ---------------------------------------------------------------
    // Documents
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='documents-tab']")
    private WebElement documentsTab;

    @FindBy(css = "[data-testid='document-row']")
    private List<WebElement> documentRows;

    @FindBy(css = "[data-testid='add-document-btn']")
    private WebElement addDocumentButton;

    // ---------------------------------------------------------------
    // Actions
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='back-to-claims-link']")
    private WebElement backToClaimsLink;

    @FindBy(css = "[data-testid='print-claim-btn']")
    private WebElement printClaimButton;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public ClaimDetailPage(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Page load
    // ---------------------------------------------------------------

    public ClaimDetailPage waitForPageLoad() {
        logger.info("Waiting for Claim Detail page to load");
        waitForElementVisible(pageHeader);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    public boolean isPageDisplayed() {
        return isElementVisible(pageHeader);
    }

    // ---------------------------------------------------------------
    // Claim summary accessors
    // ---------------------------------------------------------------

    public String getClaimNumber() {
        return getElementText(claimNumberDisplay);
    }

    public String getClaimStatus() {
        return getElementText(claimStatusBadge);
    }

    public String getClaimType() {
        return getElementText(claimTypeDisplay);
    }

    public String getClaimSubType() {
        return getElementText(claimSubTypeDisplay);
    }

    public String getAssociatedPolicyNumber() {
        return getElementText(associatedPolicyNumber);
    }

    public String getDateSubmitted() {
        return getElementText(dateSubmittedDisplay);
    }

    public String getDateOfLoss() {
        return getElementText(dateOfLossDisplay);
    }

    public String getLastUpdated() {
        return getElementText(lastUpdatedDisplay);
    }

    public String getClaimantName() {
        return getElementText(claimantNameDisplay);
    }

    public String getEstimatedDamageAmount() {
        return getElementText(estimatedDamageDisplay);
    }

    public String getApprovedAmount() {
        return getElementText(approvedAmountDisplay);
    }

    // ---------------------------------------------------------------
    // Incident details
    // ---------------------------------------------------------------

    public String getLossDescription() {
        return getElementText(lossDescriptionDisplay);
    }

    public String getLossLocation() {
        return getElementText(lossLocationDisplay);
    }

    public String getPoliceReportNumber() {
        return getElementText(policeReportNumberDisplay);
    }

    // ---------------------------------------------------------------
    // Adjuster information
    // ---------------------------------------------------------------

    public String getAdjusterName() {
        return getElementText(adjusterNameDisplay);
    }

    public String getAdjusterPhone() {
        return getElementText(adjusterPhoneDisplay);
    }

    public String getAdjusterEmail() {
        return getElementText(adjusterEmailDisplay);
    }

    // ---------------------------------------------------------------
    // Status history timeline
    // ---------------------------------------------------------------

    /**
     * Returns the number of status history entries in the timeline.
     */
    public int getStatusHistoryEntryCount() {
        return statusHistoryEntries.size();
    }

    /**
     * Returns the status label text from the nth history entry (0-indexed, newest first).
     */
    public String getStatusHistoryStatusAtEntry(int entryIndex) {
        return statusHistoryEntries.get(entryIndex)
            .findElement(By.cssSelector("[data-testid='history-status-label']"))
            .getText().trim();
    }

    /**
     * Returns the date/timestamp from the nth history entry.
     */
    public String getStatusHistoryDateAtEntry(int entryIndex) {
        return statusHistoryEntries.get(entryIndex)
            .findElement(By.cssSelector("[data-testid='history-date-label']"))
            .getText().trim();
    }

    /**
     * Returns true if the status history section is visible.
     */
    public boolean isStatusHistorySectionDisplayed() {
        return isElementVisible(statusHistorySection);
    }

    // ---------------------------------------------------------------
    // Denial information
    // ---------------------------------------------------------------

    /**
     * Returns true if the denial reason section is visible (claim is Denied status).
     */
    public boolean isDenialReasonSectionDisplayed() {
        return isElementVisible(denialReasonSection);
    }

    /**
     * Returns the denial reason code (e.g., "DNL-003").
     */
    public String getDenialReasonCode() {
        waitForElementVisible(denialReasonSection);
        return getElementText(denialReasonCode);
    }

    /**
     * Returns the full denial reason description text.
     */
    public String getDenialReasonDescription() {
        waitForElementVisible(denialReasonSection);
        return getElementText(denialReasonDescription);
    }

    /**
     * Returns the date the claim was denied.
     */
    public String getDenialDate() {
        return getElementText(denialDateDisplay);
    }

    /**
     * Clicks the "Appeal This Claim" button (available on denied claims).
     */
    public ClaimSubmitPage clickAppealClaim() {
        logger.info("Clicking Appeal Claim button for claim: " + getClaimNumber());
        clickElement(appealClaimButton);
        return new ClaimSubmitPage(driver);
    }

    // ---------------------------------------------------------------
    // Documents tab
    // ---------------------------------------------------------------

    /**
     * Clicks the Documents tab to show attached files.
     */
    public ClaimDetailPage clickDocumentsTab() {
        logger.info("Clicking Documents tab");
        clickElement(documentsTab);
        return this;
    }

    /**
     * Returns the count of documents attached to this claim.
     */
    public int getAttachedDocumentCount() {
        return documentRows.size();
    }

    /**
     * Returns the filename of the document at the specified row (0-indexed).
     */
    public String getDocumentFileNameAtRow(int rowIndex) {
        return documentRows.get(rowIndex)
            .findElement(By.cssSelector("[data-testid='document-filename']"))
            .getText().trim();
    }

    // ---------------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------------

    /**
     * Clicks "Back to Claims" to return to the claims list.
     */
    public ClaimListPage clickBackToClaims() {
        logger.info("Clicking Back to Claims List");
        clickElement(backToClaimsLink);
        return new ClaimListPage(driver);
    }
}
