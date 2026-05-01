package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * ClaimListPage - Page Object for the Kemper Insurance claims listing screen.
 *
 * <p>URL: /claims
 *
 * <p>Provides functionality to:
 * <ul>
 *   <li>View all claims with status badges</li>
 *   <li>Filter claims by status, claim type, or date range</li>
 *   <li>Search by claim number or policy number</li>
 *   <li>Navigate to individual claim detail pages</li>
 *   <li>Initiate new claim submission</li>
 * </ul>
 */
public class ClaimListPage extends BasePage {

    // ---------------------------------------------------------------
    // Page Header
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='page-title-claims']")
    private WebElement pageTitle;

    @FindBy(css = "[data-testid='file-new-claim-btn']")
    private WebElement fileNewClaimButton;

    @FindBy(css = "[data-testid='export-claims-btn']")
    private WebElement exportClaimsButton;

    // ---------------------------------------------------------------
    // Search & Filter Controls
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='claim-search-input']")
    private WebElement claimSearchInput;

    @FindBy(css = "[data-testid='claim-search-btn']")
    private WebElement claimSearchButton;

    @FindBy(css = "[data-testid='claim-status-filter']")
    private WebElement claimStatusFilter;

    @FindBy(css = "[data-testid='claim-type-filter']")
    private WebElement claimTypeFilter;

    @FindBy(css = "[data-testid='date-submitted-from']")
    private WebElement dateSubmittedFrom;

    @FindBy(css = "[data-testid='date-submitted-to']")
    private WebElement dateSubmittedTo;

    @FindBy(css = "[data-testid='apply-claim-filters-btn']")
    private WebElement applyFiltersButton;

    @FindBy(css = "[data-testid='clear-claim-filters-btn']")
    private WebElement clearFiltersButton;

    // ---------------------------------------------------------------
    // Claims Table
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='claims-table']")
    private WebElement claimsTable;

    @FindBy(css = "[data-testid='claim-row']")
    private List<WebElement> claimRows;

    @FindBy(css = "[data-testid='no-claims-message']")
    private WebElement noClaimsMessage;

    @FindBy(css = "[data-testid='claims-count-label']")
    private WebElement claimsCountLabel;

    // ---------------------------------------------------------------
    // Pagination
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='claims-pagination-next']")
    private WebElement nextPageButton;

    @FindBy(css = "[data-testid='claims-pagination-prev']")
    private WebElement prevPageButton;

    @FindBy(css = "[data-testid='claims-pagination-info']")
    private WebElement paginationInfo;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public ClaimListPage(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Page load
    // ---------------------------------------------------------------

    /**
     * Waits for the claims list page to fully load.
     */
    public ClaimListPage waitForPageLoad() {
        logger.info("Waiting for Claims List page to load");
        waitForElementVisible(claimsTable);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    public boolean isPageDisplayed() {
        return isElementVisible(pageTitle);
    }

    // ---------------------------------------------------------------
    // Search
    // ---------------------------------------------------------------

    /**
     * Searches for a claim by claim number or associated policy number.
     */
    public ClaimListPage searchByClaim(String searchTerm) {
        logger.info("Searching claims by: " + searchTerm);
        enterText(claimSearchInput, searchTerm);
        clickElement(claimSearchButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Filters
    // ---------------------------------------------------------------

    /**
     * Filters claims by status (e.g., "Open", "Pending Review", "Approved",
     * "Denied", "Closed").
     */
    public ClaimListPage filterByStatus(String status) {
        logger.info("Filtering claims by status: " + status);
        selectDropdownByVisibleText(claimStatusFilter, status);
        return this;
    }

    /**
     * Filters claims by type (e.g., "Auto", "Home").
     */
    public ClaimListPage filterByClaimType(String claimType) {
        logger.info("Filtering claims by type: " + claimType);
        selectDropdownByVisibleText(claimTypeFilter, claimType);
        return this;
    }

    /**
     * Sets the date submitted "from" filter. Format: MM/DD/YYYY.
     */
    public ClaimListPage setDateSubmittedFrom(String date) {
        enterText(dateSubmittedFrom, date);
        return this;
    }

    /**
     * Sets the date submitted "to" filter. Format: MM/DD/YYYY.
     */
    public ClaimListPage setDateSubmittedTo(String date) {
        enterText(dateSubmittedTo, date);
        return this;
    }

    /**
     * Applies all currently selected filters.
     */
    public ClaimListPage applyFilters() {
        logger.info("Applying claim list filters");
        clickElement(applyFiltersButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Clears all active filters and reloads the full list.
     */
    public ClaimListPage clearFilters() {
        logger.info("Clearing all claim filters");
        clickElement(clearFiltersButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Table data accessors
    // ---------------------------------------------------------------

    /**
     * Returns the total number of claim rows visible in the current page.
     */
    public int getClaimRowCount() {
        return claimRows.size();
    }

    /**
     * Returns the claim number from the specified row (0-indexed).
     */
    public String getClaimNumberAtRow(int rowIndex) {
        return claimRows.get(rowIndex)
            .findElement(By.cssSelector("[data-testid='claim-number-cell']"))
            .getText().trim();
    }

    /**
     * Returns the status badge text for the specified row (e.g., "Open").
     */
    public String getClaimStatusAtRow(int rowIndex) {
        return claimRows.get(rowIndex)
            .findElement(By.cssSelector("[data-testid='claim-status-badge']"))
            .getText().trim();
    }

    /**
     * Returns the claim type text for the specified row (e.g., "Auto - Collision").
     */
    public String getClaimTypeAtRow(int rowIndex) {
        return claimRows.get(rowIndex)
            .findElement(By.cssSelector("[data-testid='claim-type-cell']"))
            .getText().trim();
    }

    /**
     * Returns the date submitted for the specified row.
     */
    public String getClaimDateSubmittedAtRow(int rowIndex) {
        return claimRows.get(rowIndex)
            .findElement(By.cssSelector("[data-testid='claim-date-submitted-cell']"))
            .getText().trim();
    }

    /**
     * Returns all claim statuses from the current page (for bulk assertions).
     */
    public List<String> getAllClaimStatuses() {
        return claimRows.stream()
            .map(row -> row.findElement(By.cssSelector("[data-testid='claim-status-badge']"))
                .getText().trim())
            .collect(Collectors.toList());
    }

    /**
     * Returns all claim numbers from the current page.
     */
    public List<String> getAllClaimNumbers() {
        return claimRows.stream()
            .map(row -> row.findElement(By.cssSelector("[data-testid='claim-number-cell']"))
                .getText().trim())
            .collect(Collectors.toList());
    }

    /**
     * Returns the count label text (e.g., "Showing 1-25 of 67 claims").
     */
    public String getClaimsCountLabelText() {
        return getElementText(claimsCountLabel);
    }

    /**
     * Returns true if the "No claims found" empty state message is displayed.
     */
    public boolean isNoClaimsMessageDisplayed() {
        return isElementVisible(noClaimsMessage);
    }

    // ---------------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------------

    /**
     * Clicks the claim number link in the specified row.
     * Returns a ClaimDetailPage.
     */
    public ClaimDetailPage clickClaimAtRow(int rowIndex) {
        logger.info("Opening claim at row index: " + rowIndex);
        claimRows.get(rowIndex)
            .findElement(By.cssSelector("[data-testid='claim-number-link']"))
            .click();
        return new ClaimDetailPage(driver);
    }

    /**
     * Searches for a specific claim number and opens its detail page.
     */
    public ClaimDetailPage openClaimByNumber(String claimNumber) {
        logger.info("Opening claim by number: " + claimNumber);
        searchByClaim(claimNumber);
        return clickClaimAtRow(0);
    }

    /**
     * Clicks "File New Claim" to open the claim submission form.
     */
    public ClaimSubmitPage clickFileNewClaim() {
        logger.info("Clicking File New Claim button");
        clickElement(fileNewClaimButton);
        return new ClaimSubmitPage(driver);
    }

    // ---------------------------------------------------------------
    // Pagination
    // ---------------------------------------------------------------

    /**
     * Navigates to the next page of claims.
     */
    public ClaimListPage clickNextPage() {
        logger.info("Clicking next page in claims list");
        clickElement(nextPageButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Navigates to the previous page of claims.
     */
    public ClaimListPage clickPreviousPage() {
        logger.info("Clicking previous page in claims list");
        clickElement(prevPageButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Returns the pagination info string (e.g., "Page 1 of 3").
     */
    public String getPaginationInfo() {
        return getElementText(paginationInfo);
    }
}
