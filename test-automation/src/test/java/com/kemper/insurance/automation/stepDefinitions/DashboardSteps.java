package com.kemper.insurance.automation.stepDefinitions;

import com.kemper.insurance.automation.config.ConfigManager;
import com.kemper.insurance.automation.config.DriverFactory;
import com.kemper.insurance.automation.pages.*;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

/**
 * DashboardSteps - Cucumber step definitions for dashboard-specific feature
 * files in the Kemper Insurance test automation framework.
 *
 * <p>Covers steps shared across:
 * <ul>
 *   <li>dashboard.feature</li>
 *   <li>dashboard_role_based.feature</li>
 * </ul>
 *
 * <p>Generic navigation/assertion steps remain in {@link CommonSteps}.
 */
public class DashboardSteps {

    private static final Logger logger = Logger.getLogger(DashboardSteps.class);

    private DashboardPage dashboardPage;
    private NavigationBar navBar;
    private ConfigManager config;

    @Before
    public void init() {
        config = ConfigManager.getInstance();
    }

    // ---------------------------------------------------------------
    // Common dashboard preconditions and load assertions
    // (moved from CommonSteps to keep dashboard concerns together)
    // ---------------------------------------------------------------

    @Given("the user is on the dashboard")
    public void theUserIsOnTheDashboard() {
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        dashboardPage.waitForDashboardToLoad();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "User should be on the dashboard");
    }

    @Then("the dashboard should load successfully")
    public void theDashboardShouldLoadSuccessfully() {
        logger.info("Step: Verifying dashboard loaded successfully");
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        dashboardPage.waitForDashboardToLoad();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Dashboard should be displayed");
    }

    @Then("the dashboard policy summary should show {string} active policies")
    public void theDashboardPolicySummaryShouldShowActivePolicies(String expectedCountStr) {
        logger.info("Step: Verifying active policies count on dashboard: " + expectedCountStr);
        int expected = Integer.parseInt(expectedCountStr);
        int actual = getDashboardPage().getActivePoliciesCount();
        Assert.assertEquals(actual, expected,
            "Active policies count should be " + expected + " but was " + actual);
    }

    @Then("the dashboard should display recent claims activity")
    public void theDashboardShouldDisplayRecentClaimsActivity() {
        logger.info("Step: Verifying recent claims activity section is visible");
        Assert.assertTrue(getDashboardPage().isRecentClaimsSectionDisplayed(),
            "Recent claims activity section should be visible on dashboard");
        Assert.assertTrue(getDashboardPage().getRecentClaimsRowCount() > 0,
            "There should be at least one recent claim activity row");
    }

    @Then("the total premium amount should be displayed on the dashboard")
    public void theTotalPremiumAmountShouldBeDisplayed() {
        logger.info("Step: Verifying total premium amount is displayed");
        String premium = getDashboardPage().getTotalPremiumAmount();
        Assert.assertFalse(premium.isEmpty(), "Total premium amount should be displayed");
        Assert.assertTrue(premium.contains("$"),
            "Premium amount should include $ symbol, but was: " + premium);
    }

    @Then("the quick action link {string} should navigate to the correct page")
    public void theQuickActionLinkShouldNavigateToCorrectPage(String linkName) {
        logger.info("Step: Verifying quick link navigation: " + linkName);
        DashboardPage db = getDashboardPage();
        switch (linkName.toLowerCase()) {
            case "file a new claim":
            case "new claim":
                ClaimSubmitPage claimPage = db.clickQuickLinkNewClaim();
                Assert.assertTrue(claimPage.isPageDisplayed(),
                    "Clicking 'New Claim' should navigate to claim submission form");
                break;
            case "view all policies":
            case "view policies":
                PolicyListPage policyPage = db.clickQuickLinkViewPolicies();
                Assert.assertTrue(policyPage.isPageDisplayed(),
                    "Clicking 'View Policies' should navigate to policy list");
                break;
            case "view all claims":
            case "view claims":
                ClaimListPage claimsPage = db.clickQuickLinkViewClaims();
                Assert.assertTrue(claimsPage.isPageDisplayed(),
                    "Clicking 'View Claims' should navigate to claims list");
                break;
            default:
                throw new IllegalArgumentException("Unknown quick link: " + linkName);
        }
    }

    // ---------------------------------------------------------------
    // New dashboard step definitions (FR-004 expanded coverage)
    // ---------------------------------------------------------------

    @Then("the dashboard should display a welcome message for {string}")
    public void theDashboardShouldDisplayAWelcomeMessageFor(String userName) {
        logger.info("Step: Verifying welcome message for: " + userName);
        String welcomeMsg = getDashboardPage().getWelcomeMessage();
        Assert.assertTrue(welcomeMsg.contains(userName),
            "Welcome message should contain '" + userName + "' but was: '" + welcomeMsg + "'");
    }

    @Then("the renewal alert banner should be displayed")
    public void theRenewalAlertBannerShouldBeDisplayed() {
        logger.info("Step: Verifying renewal alert banner is displayed");
        Assert.assertTrue(getDashboardPage().isRenewalAlertBannerDisplayed(),
            "Renewal alert banner should be displayed on the dashboard");
    }

    @Then("the renewal alert banner should mention {string} policies expiring")
    public void theRenewalAlertBannerShouldMentionPoliciesExpiring(String mentionText) {
        logger.info("Step: Verifying renewal alert banner mentions: " + mentionText);
        String bannerText = getDashboardPage().getRenewalAlertBannerText();
        Assert.assertTrue(bannerText.toLowerCase().contains(mentionText.toLowerCase()),
            "Renewal alert banner should mention '" + mentionText
                + "' but was: '" + bannerText + "'");
    }

    @Then("the notifications panel should display at least {int} notifications")
    public void theNotificationsPanelShouldDisplayAtLeastNotifications(int expected) {
        logger.info("Step: Verifying notifications panel shows at least " + expected + " notifications");
        int actual = getDashboardPage().getNotificationCount();
        Assert.assertTrue(actual >= expected,
            "Notifications panel should display at least " + expected
                + " notifications but had " + actual);
    }

    @Then("the dashboard should display {string} open claims")
    public void theDashboardShouldDisplayOpenClaims(String expectedCountStr) {
        logger.info("Step: Verifying open claims count: " + expectedCountStr);
        int expected = Integer.parseInt(expectedCountStr);
        int actual = getDashboardPage().getOpenClaimsCount();
        Assert.assertEquals(actual, expected,
            "Open claims count should be " + expected + " but was " + actual);
    }

    @Then("the dashboard should display the last login timestamp")
    public void theDashboardShouldDisplayTheLastLoginTimestamp() {
        logger.info("Step: Verifying last login timestamp is displayed");
        String timestamp = getDashboardPage().getLastLoginTimestamp();
        Assert.assertFalse(timestamp.isEmpty(),
            "Last login timestamp should be displayed and non-empty");
    }

    @Then("the dashboard policy summary should show aggregated counts")
    public void theDashboardPolicySummaryShouldShowAggregatedCounts() {
        logger.info("Step: Verifying aggregated policy summary counts");
        DashboardPage db = getDashboardPage();
        Assert.assertTrue(db.getActivePoliciesCount() >= 0,
            "Active policies count should be a non-negative number");
        Assert.assertTrue(db.getPendingPoliciesCount() >= 0,
            "Pending policies count should be a non-negative number");
        Assert.assertTrue(db.getExpiredPoliciesCount() >= 0,
            "Expired policies count should be a non-negative number");
        Assert.assertTrue(db.getCancelledPoliciesCount() >= 0,
            "Cancelled policies count should be a non-negative number");
    }

    @When("the user navigates away and returns to the dashboard")
    public void theUserNavigatesAwayAndReturnsToTheDashboard() {
        logger.info("Step: Navigating away to policies and returning to dashboard");
        WebDriver driver = DriverFactory.getDriver();
        navBar = new NavigationBar(driver);
        PolicyListPage policyListPage = navBar.clickPoliciesLink();
        policyListPage.waitForPageLoad();
        dashboardPage = navBar.clickDashboardLink();
        dashboardPage.waitForDashboardToLoad();
    }

    @Then("the dashboard data should be refreshed")
    public void theDashboardDataShouldBeRefreshed() {
        logger.info("Step: Verifying dashboard data has been refreshed");
        Assert.assertTrue(getDashboardPage().isDashboardDisplayed(),
            "Dashboard container should be visible after navigation");
        Assert.assertTrue(DriverFactory.getDriver().getCurrentUrl().contains("/dashboard"),
            "URL should contain '/dashboard' after returning");
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private DashboardPage getDashboardPage() {
        if (dashboardPage == null) {
            dashboardPage = new DashboardPage(DriverFactory.getDriver());
        }
        return dashboardPage;
    }
}
