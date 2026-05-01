package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * DashboardPage - Page Object for the Kemper Insurance main dashboard.
 *
 * <p>URL: /dashboard
 *
 * <p>The dashboard displays:
 * <ul>
 *   <li>Policy summary counts (Active, Pending, Expired, Cancelled)</li>
 *   <li>Recent claims activity feed</li>
 *   <li>Premium totals and renewal alerts</li>
 *   <li>Quick action links (New Claim, View Policies, etc.)</li>
 *   <li>Notifications panel</li>
 * </ul>
 */
public class DashboardPage extends BasePage {

    // ---------------------------------------------------------------
    // Policy Summary Cards
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='dashboard-container']")
    private WebElement dashboardContainer;

    @FindBy(css = "[data-testid='active-policies-count']")
    private WebElement activePoliciesCount;

    @FindBy(css = "[data-testid='pending-policies-count']")
    private WebElement pendingPoliciesCount;

    @FindBy(css = "[data-testid='expired-policies-count']")
    private WebElement expiredPoliciesCount;

    @FindBy(css = "[data-testid='cancelled-policies-count']")
    private WebElement cancelledPoliciesCount;

    @FindBy(css = "[data-testid='total-premium-amount']")
    private WebElement totalPremiumAmount;

    @FindBy(css = "[data-testid='policies-due-for-renewal']")
    private WebElement policiesDueForRenewalCount;

    // ---------------------------------------------------------------
    // Recent Claims Activity
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='recent-claims-section']")
    private WebElement recentClaimsSection;

    @FindBy(css = "[data-testid='recent-claim-row']")
    private List<WebElement> recentClaimRows;

    @FindBy(css = "[data-testid='open-claims-count']")
    private WebElement openClaimsCount;

    @FindBy(css = "[data-testid='pending-review-claims-count']")
    private WebElement pendingReviewClaimsCount;

    @FindBy(css = "[data-testid='closed-claims-count']")
    private WebElement closedClaimsCount;

    // ---------------------------------------------------------------
    // Quick Action Links
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='quick-link-new-claim']")
    private WebElement quickLinkNewClaim;

    @FindBy(css = "[data-testid='quick-link-view-policies']")
    private WebElement quickLinkViewPolicies;

    @FindBy(css = "[data-testid='quick-link-view-claims']")
    private WebElement quickLinkViewClaims;

    @FindBy(css = "[data-testid='quick-link-make-payment']")
    private WebElement quickLinkMakePayment;

    @FindBy(css = "[data-testid='quick-link-request-id-card']")
    private WebElement quickLinkRequestIdCard;

    @FindBy(css = "[data-testid='quick-link-contact-agent']")
    private WebElement quickLinkContactAgent;

    // ---------------------------------------------------------------
    // Notifications / Alerts
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='notifications-panel']")
    private WebElement notificationsPanel;

    @FindBy(css = "[data-testid='notification-item']")
    private List<WebElement> notificationItems;

    @FindBy(css = "[data-testid='renewal-alert-banner']")
    private WebElement renewalAlertBanner;

    @FindBy(css = "[data-testid='payment-due-alert']")
    private WebElement paymentDueAlert;

    // ---------------------------------------------------------------
    // Header / User info
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='welcome-message']")
    private WebElement welcomeMessage;

    @FindBy(css = "[data-testid='logged-in-user-name']")
    private WebElement loggedInUserName;

    @FindBy(css = "[data-testid='last-login-timestamp']")
    private WebElement lastLoginTimestamp;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Page load / navigation
    // ---------------------------------------------------------------

    /**
     * Waits for the dashboard to fully load by checking for the container element.
     */
    public DashboardPage waitForDashboardToLoad() {
        logger.info("Waiting for dashboard to load");
        waitForElementVisible(dashboardContainer);
        waitForLoadingSpinnerToDisappear();
        return this;
    }

    /**
     * Returns true if the dashboard main container is visible.
     */
    public boolean isDashboardDisplayed() {
        return isElementVisible(dashboardContainer);
    }

    // ---------------------------------------------------------------
    // Policy summary card accessors
    // ---------------------------------------------------------------

    /**
     * Returns the count of active policies shown on the dashboard summary card.
     */
    public int getActivePoliciesCount() {
        String countText = getElementText(activePoliciesCount);
        logger.debug("Active policies count: " + countText);
        return Integer.parseInt(countText.replaceAll("[^0-9]", ""));
    }

    /**
     * Returns the count of policies with Pending status.
     */
    public int getPendingPoliciesCount() {
        return Integer.parseInt(getElementText(pendingPoliciesCount).replaceAll("[^0-9]", ""));
    }

    /**
     * Returns the count of expired policies shown on the dashboard.
     */
    public int getExpiredPoliciesCount() {
        return Integer.parseInt(getElementText(expiredPoliciesCount).replaceAll("[^0-9]", ""));
    }

    /**
     * Returns the count of cancelled policies.
     */
    public int getCancelledPoliciesCount() {
        return Integer.parseInt(getElementText(cancelledPoliciesCount).replaceAll("[^0-9]", ""));
    }

    /**
     * Returns the total monthly/annual premium amount as a formatted string (e.g., "$4,320.00").
     */
    public String getTotalPremiumAmount() {
        return getElementText(totalPremiumAmount);
    }

    /**
     * Returns the count of policies due for renewal within 30 days.
     */
    public int getPoliciesDueForRenewalCount() {
        return Integer.parseInt(getElementText(policiesDueForRenewalCount).replaceAll("[^0-9]", ""));
    }

    // ---------------------------------------------------------------
    // Claims summary accessors
    // ---------------------------------------------------------------

    /**
     * Returns the count of open (in-progress) claims.
     */
    public int getOpenClaimsCount() {
        return Integer.parseInt(getElementText(openClaimsCount).replaceAll("[^0-9]", ""));
    }

    /**
     * Returns the count of claims pending review.
     */
    public int getPendingReviewClaimsCount() {
        return Integer.parseInt(getElementText(pendingReviewClaimsCount).replaceAll("[^0-9]", ""));
    }

    /**
     * Returns the count of closed/resolved claims.
     */
    public int getClosedClaimsCount() {
        return Integer.parseInt(getElementText(closedClaimsCount).replaceAll("[^0-9]", ""));
    }

    /**
     * Returns the number of recent claim activity rows visible in the feed.
     */
    public int getRecentClaimsRowCount() {
        return recentClaimRows.size();
    }

    /**
     * Returns true if the recent claims activity section is displayed.
     */
    public boolean isRecentClaimsSectionDisplayed() {
        return isElementVisible(recentClaimsSection);
    }

    /**
     * Returns the claim number text from the Nth recent claim row (0-indexed).
     */
    public String getRecentClaimNumber(int rowIndex) {
        WebElement row = recentClaimRows.get(rowIndex);
        return row.findElement(By.cssSelector("[data-testid='claim-number-cell']")).getText().trim();
    }

    // ---------------------------------------------------------------
    // Quick action navigation
    // ---------------------------------------------------------------

    /**
     * Clicks the "File a New Claim" quick action link on the dashboard.
     * Returns the ClaimSubmitPage.
     */
    public ClaimSubmitPage clickQuickLinkNewClaim() {
        logger.info("Clicking quick link: New Claim");
        clickElement(quickLinkNewClaim);
        return new ClaimSubmitPage(driver);
    }

    /**
     * Clicks the "View All Policies" quick action link.
     * Returns the PolicyListPage.
     */
    public PolicyListPage clickQuickLinkViewPolicies() {
        logger.info("Clicking quick link: View Policies");
        clickElement(quickLinkViewPolicies);
        return new PolicyListPage(driver);
    }

    /**
     * Clicks the "View All Claims" quick action link.
     * Returns the ClaimListPage.
     */
    public ClaimListPage clickQuickLinkViewClaims() {
        logger.info("Clicking quick link: View Claims");
        clickElement(quickLinkViewClaims);
        return new ClaimListPage(driver);
    }

    /**
     * Clicks the "Make a Payment" quick action link.
     */
    public void clickQuickLinkMakePayment() {
        logger.info("Clicking quick link: Make Payment");
        clickElement(quickLinkMakePayment);
    }

    /**
     * Clicks the "Request ID Card" quick action link.
     */
    public void clickQuickLinkRequestIdCard() {
        logger.info("Clicking quick link: Request ID Card");
        clickElement(quickLinkRequestIdCard);
    }

    /**
     * Clicks the "Contact My Agent" quick action link.
     */
    public void clickQuickLinkContactAgent() {
        logger.info("Clicking quick link: Contact Agent");
        clickElement(quickLinkContactAgent);
    }

    // ---------------------------------------------------------------
    // User / session info
    // ---------------------------------------------------------------

    /**
     * Returns the welcome message text (e.g., "Welcome back, John Smith").
     */
    public String getWelcomeMessage() {
        return getElementText(welcomeMessage);
    }

    /**
     * Returns the logged-in user's display name from the header.
     */
    public String getLoggedInUserName() {
        return getElementText(loggedInUserName);
    }

    /**
     * Returns the last login timestamp string.
     */
    public String getLastLoginTimestamp() {
        return getElementText(lastLoginTimestamp);
    }

    // ---------------------------------------------------------------
    // Notifications / Alerts
    // ---------------------------------------------------------------

    /**
     * Returns the number of notification items in the notifications panel.
     */
    public int getNotificationCount() {
        return notificationItems.size();
    }

    /**
     * Returns true if the renewal alert banner is displayed.
     */
    public boolean isRenewalAlertBannerDisplayed() {
        return isElementVisible(renewalAlertBanner);
    }

    /**
     * Returns the text of the renewal alert banner.
     */
    public String getRenewalAlertBannerText() {
        return getElementText(renewalAlertBanner);
    }

    /**
     * Returns true if the payment due alert is visible.
     */
    public boolean isPaymentDueAlertDisplayed() {
        return isElementVisible(paymentDueAlert);
    }

    // ---------------------------------------------------------------
    // Count tile interactions (Session 4 additions)
    // ---------------------------------------------------------------

    /**
     * Returns true if a specific policy summary count tile is displayed.
     */
    public boolean isCountTileDisplayed(String tileName) {
        By tileLocator = By.cssSelector("[data-testid='count-tile-" +
            tileName.toLowerCase().replace(" ", "-") + "']");
        return isElementVisible(tileLocator);
    }

    /**
     * Clicks a specific count tile by name (e.g., "Active Policies").
     */
    public void clickCountTile(String tileName) {
        logger.info("Clicking count tile: " + tileName);
        By tileLocator = By.cssSelector("[data-testid='count-tile-" +
            tileName.toLowerCase().replace(" ", "-") + "']");
        clickElement(tileLocator);
        waitForLoadingSpinnerToDisappear();
    }

    /**
     * Returns the dashboard container text content for generic assertions.
     */
    public String getDashboardText() {
        return getElementText(dashboardContainer);
    }
}
