package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;
import java.util.stream.Collectors;

/**
 * PolicyListPage - Page Object for the Kemper Insurance policy listing screen.
 *
 * <p>URL: /policies
 *
 * <p>Provides functionality to:
 * <ul>
 *   <li>View, filter, and search the policy table</li>
 *   <li>Navigate to policy detail pages</li>
 *   <li>Initiate new policy creation</li>
 *   <li>Paginate through large policy result sets</li>
 * </ul>
 */
public class PolicyListPage extends BasePage {

    // ---------------------------------------------------------------
    // Page Header / Actions
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='page-title-policies']")
    private WebElement pageTitle;

    @FindBy(css = "[data-testid='create-new-policy-btn']")
    private WebElement createNewPolicyButton;

    @FindBy(css = "[data-testid='export-policies-btn']")
    private WebElement exportPoliciesButton;

    // ---------------------------------------------------------------
    // Search & Filter Controls
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='policy-search-input']")
    private WebElement policySearchInput;

    @FindBy(css = "[data-testid='search-btn']")
    private WebElement searchButton;

    @FindBy(css = "[data-testid='coverage-type-filter']")
    private WebElement coverageTypeFilter;

    @FindBy(css = "[data-testid='policy-status-filter']")
    private WebElement policyStatusFilter;

    @FindBy(css = "[data-testid='date-from-filter']")
    private WebElement dateFromFilter;

    @FindBy(css = "[data-testid='date-to-filter']")
    private WebElement dateToFilter;

    @FindBy(css = "[data-testid='apply-filters-btn']")
    private WebElement applyFiltersButton;

    @FindBy(css = "[data-testid='clear-filters-btn']")
    private WebElement clearFiltersButton;

    // ---------------------------------------------------------------
    // Policy Table
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='policies-table']")
    private WebElement policiesTable;

    @FindBy(css = "[data-testid='policy-row']")
    private List<WebElement> policyRows;

    @FindBy(css = "[data-testid='no-results-message']")
    private WebElement noResultsMessage;

    @FindBy(css = "[data-testid='policy-count-label']")
    private WebElement policyCountLabel;

    // ---------------------------------------------------------------
    // Pagination
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='pagination-next-btn']")
    private WebElement nextPageButton;

    @FindBy(css = "[data-testid='pagination-prev-btn']")
    private WebElement prevPageButton;

    @FindBy(css = "[data-testid='pagination-page-info']")
    private WebElement paginationPageInfo;

    @FindBy(css = "[data-testid='page-size-select']")
    private WebElement pageSizeSelect;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public PolicyListPage(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Page load
    // ---------------------------------------------------------------

    /**
     * Waits until the policy list page has fully loaded.
     */
    public PolicyListPage waitForPageLoad() {
        logger.info("Waiting for Policy List page to load");
        waitForElementVisible(policiesTable);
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
     * Enters a policy number or keyword into the search box and submits.
     */
    public PolicyListPage searchByPolicyNumber(String policyNumber) {
        logger.info("Searching for policy number: " + policyNumber);
        enterText(policySearchInput, policyNumber);
        clickElement(searchButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Clears the search input field.
     */
    public PolicyListPage clearSearch() {
        logger.info("Clearing policy search input");
        clearFieldWithKeyboard(policySearchInput);
        clickElement(searchButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Filters
    // ---------------------------------------------------------------

    /**
     * Selects a coverage type filter from the dropdown (e.g., "Auto", "Home", "Life").
     */
    public PolicyListPage filterByCoverageType(String coverageType) {
        logger.info("Filtering policies by coverage type: " + coverageType);
        selectDropdownByVisibleText(coverageTypeFilter, coverageType);
        return this;
    }

    /**
     * Selects a policy status filter (e.g., "Active", "Pending", "Cancelled", "Expired").
     */
    public PolicyListPage filterByStatus(String status) {
        logger.info("Filtering policies by status: " + status);
        selectDropdownByVisibleText(policyStatusFilter, status);
        return this;
    }

    /**
     * Sets the start date for the effective date filter.
     */
    public PolicyListPage setDateFromFilter(String date) {
        logger.info("Setting date-from filter: " + date);
        enterText(dateFromFilter, date);
        return this;
    }

    /**
     * Sets the end date for the effective date filter.
     */
    public PolicyListPage setDateToFilter(String date) {
        logger.info("Setting date-to filter: " + date);
        enterText(dateToFilter, date);
        return this;
    }

    /**
     * Clicks the "Apply Filters" button to execute the current filter selection.
     */
    public PolicyListPage applyFilters() {
        logger.info("Applying policy list filters");
        clickElement(applyFiltersButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Clicks the "Clear Filters" button to reset all filters.
     */
    public PolicyListPage clearFilters() {
        logger.info("Clearing all policy list filters");
        clickElement(clearFiltersButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Table data accessors
    // ---------------------------------------------------------------

    /**
     * Returns the number of policy rows currently displayed in the table.
     */
    public int getPolicyRowCount() {
        return policyRows.size();
    }

    /**
     * Returns the policy number from a specific row (0-indexed).
     */
    public String getPolicyNumberAtRow(int rowIndex) {
        WebElement row = policyRows.get(rowIndex);
        return row.findElement(By.cssSelector("[data-testid='policy-number-cell']")).getText().trim();
    }

    /**
     * Returns the coverage type from a specific row (e.g., "Auto Insurance").
     */
    public String getCoverageTypeAtRow(int rowIndex) {
        WebElement row = policyRows.get(rowIndex);
        return row.findElement(By.cssSelector("[data-testid='coverage-type-cell']")).getText().trim();
    }

    /**
     * Returns the status badge text from a specific row (e.g., "Active").
     */
    public String getPolicyStatusAtRow(int rowIndex) {
        WebElement row = policyRows.get(rowIndex);
        return row.findElement(By.cssSelector("[data-testid='policy-status-cell']")).getText().trim();
    }

    /**
     * Returns all policy numbers currently shown in the table.
     */
    public List<String> getAllPolicyNumbers() {
        return policyRows.stream()
            .map(row -> row.findElement(By.cssSelector("[data-testid='policy-number-cell']")).getText().trim())
            .collect(Collectors.toList());
    }

    /**
     * Returns all unique statuses shown in the current result set.
     */
    public List<String> getAllPolicyStatuses() {
        return policyRows.stream()
            .map(row -> row.findElement(By.cssSelector("[data-testid='policy-status-cell']")).getText().trim())
            .collect(Collectors.toList());
    }

    /**
     * Returns the count label text (e.g., "Showing 1-25 of 143 policies").
     */
    public String getPolicyCountLabelText() {
        return getElementText(policyCountLabel);
    }

    /**
     * Returns true if the "No results found" message is displayed.
     */
    public boolean isNoResultsMessageDisplayed() {
        return isElementVisible(noResultsMessage);
    }

    // ---------------------------------------------------------------
    // Navigation to detail
    // ---------------------------------------------------------------

    /**
     * Clicks the policy number link in the specified row to open its detail page.
     */
    public PolicyDetailPage clickPolicyAtRow(int rowIndex) {
        logger.info("Opening policy at row index: " + rowIndex);
        WebElement row = policyRows.get(rowIndex);
        row.findElement(By.cssSelector("[data-testid='policy-number-link']")).click();
        return new PolicyDetailPage(driver);
    }

    /**
     * Searches for a specific policy number and opens its detail page.
     * Assumes the search returns at least one result.
     */
    public PolicyDetailPage openPolicyByNumber(String policyNumber) {
        logger.info("Opening policy by number: " + policyNumber);
        searchByPolicyNumber(policyNumber);
        return clickPolicyAtRow(0);
    }

    /**
     * Clicks the "Create New Policy" button.
     * Returns a PolicyDetailPage (which doubles as the create policy form).
     */
    public PolicyDetailPage clickCreateNewPolicy() {
        logger.info("Clicking Create New Policy button");
        clickElement(createNewPolicyButton);
        return new PolicyDetailPage(driver);
    }

    // ---------------------------------------------------------------
    // Pagination
    // ---------------------------------------------------------------

    /**
     * Clicks the next page button in the pagination control.
     */
    public PolicyListPage clickNextPage() {
        logger.info("Clicking next page");
        clickElement(nextPageButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Clicks the previous page button.
     */
    public PolicyListPage clickPreviousPage() {
        logger.info("Clicking previous page");
        clickElement(prevPageButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Returns the current pagination label (e.g., "Page 2 of 6").
     */
    public String getPaginationInfo() {
        return getElementText(paginationPageInfo);
    }

    /**
     * Sets the number of rows shown per page (e.g., 10, 25, 50, 100).
     */
    public PolicyListPage setPageSize(String pageSize) {
        logger.info("Setting page size to: " + pageSize);
        selectDropdownByVisibleText(pageSizeSelect, pageSize);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    // ---------------------------------------------------------------
    // Additional accessors (Session 4 additions)
    // ---------------------------------------------------------------

    /**
     * Returns true if the "Create New Policy" button is visible.
     */
    public boolean isCreateNewPolicyButtonVisible() {
        return isElementVisible(createNewPolicyButton);
    }

    /**
     * Returns the text of the "No results" message.
     */
    public String getNoResultsMessageText() {
        return getElementText(noResultsMessage);
    }

    /**
     * Clears the search input field and submits an empty search.
     */
    public PolicyListPage clearSearchAndSubmit() {
        logger.info("Clearing policy search and submitting empty search");
        clearFieldWithKeyboard(policySearchInput);
        clickElement(searchButton);
        waitForLoadingSpinnerToDisappear();
        return this;
    }
}
