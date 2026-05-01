package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * NavigationBar - Page Object for the persistent top navigation bar
 * present on all authenticated Kemper Insurance portal pages.
 *
 * <p>Provides navigation to all major sections of the portal
 * and access to user profile / logout functionality.
 */
public class NavigationBar extends BasePage {

    // ---------------------------------------------------------------
    // Primary Navigation Links
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='nav-logo']")
    private WebElement kemperNavLogo;

    @FindBy(css = "[data-testid='nav-dashboard']")
    private WebElement dashboardNavLink;

    @FindBy(css = "[data-testid='nav-policies']")
    private WebElement policiesNavLink;

    @FindBy(css = "[data-testid='nav-claims']")
    private WebElement claimsNavLink;

    @FindBy(css = "[data-testid='nav-payments']")
    private WebElement paymentsNavLink;

    @FindBy(css = "[data-testid='nav-documents']")
    private WebElement documentsNavLink;

    @FindBy(css = "[data-testid='nav-reports']")
    private WebElement reportsNavLink;

    // ---------------------------------------------------------------
    // User Menu (top-right dropdown)
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='user-menu-trigger']")
    private WebElement userMenuTrigger;

    @FindBy(css = "[data-testid='user-menu-profile']")
    private WebElement userMenuProfileLink;

    @FindBy(css = "[data-testid='user-menu-settings']")
    private WebElement userMenuSettingsLink;

    @FindBy(css = "[data-testid='user-menu-logout']")
    private WebElement userMenuLogoutLink;

    @FindBy(css = "[data-testid='user-display-name']")
    private WebElement userDisplayName;

    @FindBy(css = "[data-testid='user-role-badge']")
    private WebElement userRoleBadge;

    // ---------------------------------------------------------------
    // Notifications Bell
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='notifications-bell']")
    private WebElement notificationsBell;

    @FindBy(css = "[data-testid='notifications-badge-count']")
    private WebElement notificationsBadgeCount;

    @FindBy(css = "[data-testid='notifications-dropdown']")
    private WebElement notificationsDropdown;

    // ---------------------------------------------------------------
    // Search
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='global-search-input']")
    private WebElement globalSearchInput;

    @FindBy(css = "[data-testid='global-search-btn']")
    private WebElement globalSearchButton;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public NavigationBar(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Navigation actions
    // ---------------------------------------------------------------

    /**
     * Clicks the Kemper logo to navigate to the dashboard.
     */
    public DashboardPage clickLogo() {
        logger.info("Clicking Kemper logo (nav)");
        clickElement(kemperNavLogo);
        return new DashboardPage(driver);
    }

    /**
     * Navigates to the Dashboard page via the top nav link.
     */
    public DashboardPage clickDashboardLink() {
        logger.info("Navigating to Dashboard via nav");
        clickElement(dashboardNavLink);
        return new DashboardPage(driver);
    }

    /**
     * Navigates to the Policies list page via the top nav link.
     */
    public PolicyListPage clickPoliciesLink() {
        logger.info("Navigating to Policies via nav");
        clickElement(policiesNavLink);
        return new PolicyListPage(driver);
    }

    /**
     * Navigates to the Claims list page via the top nav link.
     */
    public ClaimListPage clickClaimsLink() {
        logger.info("Navigating to Claims via nav");
        clickElement(claimsNavLink);
        return new ClaimListPage(driver);
    }

    /**
     * Navigates to the Payments section.
     */
    public void clickPaymentsLink() {
        logger.info("Navigating to Payments via nav");
        clickElement(paymentsNavLink);
    }

    /**
     * Navigates to the Documents section.
     */
    public void clickDocumentsLink() {
        logger.info("Navigating to Documents via nav");
        clickElement(documentsNavLink);
    }

    /**
     * Navigates to the Reports section.
     */
    public void clickReportsLink() {
        logger.info("Navigating to Reports via nav");
        clickElement(reportsNavLink);
    }

    // ---------------------------------------------------------------
    // User menu actions
    // ---------------------------------------------------------------

    /**
     * Opens the user dropdown menu by clicking the avatar/name trigger.
     */
    public NavigationBar openUserMenu() {
        logger.info("Opening user menu dropdown");
        clickElement(userMenuTrigger);
        waitForElementVisible(userMenuLogoutLink);
        return this;
    }

    /**
     * Clicks Logout from the user menu (opens menu first if needed).
     * Returns the LoginPage after logout.
     */
    public LoginPage clickLogout() {
        logger.info("Logging out via nav user menu");
        openUserMenu();
        clickElement(userMenuLogoutLink);
        waitForLoadingSpinnerToDisappear();
        return new LoginPage(driver);
    }

    /**
     * Opens the user profile settings from the user menu.
     */
    public void clickUserProfile() {
        logger.info("Opening user profile");
        openUserMenu();
        clickElement(userMenuProfileLink);
    }

    /**
     * Opens the application settings from the user menu.
     */
    public void clickSettings() {
        logger.info("Opening application settings");
        openUserMenu();
        clickElement(userMenuSettingsLink);
    }

    // ---------------------------------------------------------------
    // Notifications
    // ---------------------------------------------------------------

    /**
     * Clicks the notifications bell icon to open the notifications dropdown.
     */
    public NavigationBar clickNotificationsBell() {
        logger.info("Clicking notifications bell");
        clickElement(notificationsBell);
        waitForElementVisible(notificationsDropdown);
        return this;
    }

    /**
     * Returns the numeric count shown on the notifications badge.
     * Returns 0 if the badge is not visible.
     */
    public int getNotificationsBadgeCount() {
        if (!isElementVisible(notificationsBadgeCount)) return 0;
        String countText = getElementText(notificationsBadgeCount).replaceAll("[^0-9]", "");
        return countText.isEmpty() ? 0 : Integer.parseInt(countText);
    }

    // ---------------------------------------------------------------
    // User info accessors
    // ---------------------------------------------------------------

    /**
     * Returns the display name of the currently logged-in user shown in the nav bar.
     */
    public String getLoggedInUserDisplayName() {
        return getElementText(userDisplayName);
    }

    /**
     * Returns the user's role badge text (e.g., "Agent", "Customer", "Admin").
     */
    public String getUserRoleBadge() {
        return getElementText(userRoleBadge);
    }

    // ---------------------------------------------------------------
    // Global search
    // ---------------------------------------------------------------

    /**
     * Performs a global search across policies, claims, and customers.
     */
    public void performGlobalSearch(String searchTerm) {
        logger.info("Performing global search: " + searchTerm);
        enterText(globalSearchInput, searchTerm);
        clickElement(globalSearchButton);
        waitForLoadingSpinnerToDisappear();
    }

    // ---------------------------------------------------------------
    // Active link detection
    // ---------------------------------------------------------------

    /**
     * Returns true if the Policies nav link is currently active/selected.
     */
    public boolean isPoliciesLinkActive() {
        return "true".equals(policiesNavLink.getAttribute("aria-current")) ||
               policiesNavLink.getAttribute("class").contains("active");
    }

    /**
     * Returns true if the Claims nav link is currently active/selected.
     */
    public boolean isClaimsLinkActive() {
        return "true".equals(claimsNavLink.getAttribute("aria-current")) ||
               claimsNavLink.getAttribute("class").contains("active");
    }

    /**
     * Returns true if the Dashboard nav link is currently active/selected.
     */
    public boolean isDashboardLinkActive() {
        return "true".equals(dashboardNavLink.getAttribute("aria-current")) ||
               dashboardNavLink.getAttribute("class").contains("active");
    }
}
