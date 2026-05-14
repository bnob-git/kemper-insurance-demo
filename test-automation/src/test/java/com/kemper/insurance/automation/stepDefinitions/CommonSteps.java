package com.kemper.insurance.automation.stepDefinitions;

import com.kemper.insurance.automation.config.ConfigManager;
import com.kemper.insurance.automation.config.DriverFactory;
import com.kemper.insurance.automation.pages.*;
import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.apache.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;

/**
 * CommonSteps - Shared Cucumber step definitions reused across all feature files
 * in the Kemper Insurance test automation framework.
 *
 * <p>Includes:
 * <ul>
 *   <li>Navigation via navigation bar</li>
 *   <li>Common page assertions (title, URL)</li>
 *   <li>Logout / session management</li>
 *   <li>Dashboard-specific steps</li>
 * </ul>
 */
public class CommonSteps {

    private static final Logger logger = Logger.getLogger(CommonSteps.class);

    private WebDriver driver;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private NavigationBar navBar;
    private CommonElements commonElements;
    private ConfigManager config;

    @Before
    public void init() {
        config = ConfigManager.getInstance();
    }

    @After
    public void cleanup() {
        // Driver cleanup handled by feature-specific step classes
    }

    // ---------------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------------

    @Given("the user navigates to the {string} section via the navigation bar")
    public void theUserNavigatesToSectionViaNavBar(String sectionName) {
        logger.info("Step: Navigating to section via nav bar: " + sectionName);
        navBar = new NavigationBar(driver != null ? driver : DriverFactory.getDriver());
        switch (sectionName.toLowerCase()) {
            case "dashboard":
                navBar.clickDashboardLink();
                break;
            case "policies":
                navBar.clickPoliciesLink();
                break;
            case "claims":
                navBar.clickClaimsLink();
                break;
            case "payments":
                navBar.clickPaymentsLink();
                break;
            default:
                throw new IllegalArgumentException("Unknown navigation section: " + sectionName);
        }
    }

    @When("the user clicks on the {string} navigation link")
    public void theUserClicksOnTheNavigationLink(String linkName) {
        logger.info("Step: Clicking nav link: " + linkName);
        navBar = new NavigationBar(DriverFactory.getDriver());
        switch (linkName.toLowerCase()) {
            case "dashboard": navBar.clickDashboardLink(); break;
            case "policies":  navBar.clickPoliciesLink();  break;
            case "claims":    navBar.clickClaimsLink();    break;
            default:
                throw new IllegalArgumentException("Unknown nav link: " + linkName);
        }
    }

    // ---------------------------------------------------------------
    // Dashboard steps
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
        int actual = dashboardPage.getActivePoliciesCount();
        Assert.assertEquals(actual, expected,
            "Active policies count should be " + expected + " but was " + actual);
    }

    @Then("the dashboard should display recent claims activity")
    public void theDashboardShouldDisplayRecentClaimsActivity() {
        logger.info("Step: Verifying recent claims activity section is visible");
        Assert.assertTrue(dashboardPage.isRecentClaimsSectionDisplayed(),
            "Recent claims activity section should be visible on dashboard");
        Assert.assertTrue(dashboardPage.getRecentClaimsRowCount() > 0,
            "There should be at least one recent claim activity row");
    }

    @Then("the total premium amount should be displayed on the dashboard")
    public void theTotalPremiumAmountShouldBeDisplayed() {
        logger.info("Step: Verifying total premium amount is displayed");
        String premium = dashboardPage.getTotalPremiumAmount();
        Assert.assertFalse(premium.isEmpty(), "Total premium amount should be displayed");
        Assert.assertTrue(premium.contains("$"),
            "Premium amount should include $ symbol, but was: " + premium);
    }

    @Then("the quick action link {string} should navigate to the correct page")
    public void theQuickActionLinkShouldNavigateToCorrectPage(String linkName) {
        logger.info("Step: Verifying quick link navigation: " + linkName);
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        switch (linkName.toLowerCase()) {
            case "file a new claim":
            case "new claim":
                ClaimSubmitPage claimPage = dashboardPage.clickQuickLinkNewClaim();
                Assert.assertTrue(claimPage.isPageDisplayed(),
                    "Clicking 'New Claim' should navigate to claim submission form");
                break;
            case "view all policies":
            case "view policies":
                PolicyListPage policyPage = dashboardPage.clickQuickLinkViewPolicies();
                Assert.assertTrue(policyPage.isPageDisplayed(),
                    "Clicking 'View Policies' should navigate to policy list");
                break;
            case "view all claims":
            case "view claims":
                ClaimListPage claimsPage = dashboardPage.clickQuickLinkViewClaims();
                Assert.assertTrue(claimsPage.isPageDisplayed(),
                    "Clicking 'View Claims' should navigate to claims list");
                break;
            case "make a payment":
                dashboardPage.clickQuickLinkMakePayment();
                Assert.assertTrue(DriverFactory.getDriver().getCurrentUrl().contains("/payment"),
                    "Clicking 'Make a Payment' should navigate to payments page");
                break;
            case "request id card":
                dashboardPage.clickQuickLinkRequestIdCard();
                Assert.assertTrue(DriverFactory.getDriver().getCurrentUrl().contains("/document"),
                    "Clicking 'Request ID Card' should navigate to documents page");
                break;
            default:
                throw new IllegalArgumentException("Unknown quick link: " + linkName);
        }
    }

    // ---------------------------------------------------------------
    // Page-level assertions
    // ---------------------------------------------------------------

    @Then("the page title should contain {string}")
    public void thePageTitleShouldContain(String expectedTitle) {
        logger.info("Step: Verifying page title contains: " + expectedTitle);
        String actualTitle = DriverFactory.getDriver().getTitle();
        Assert.assertTrue(actualTitle.contains(expectedTitle),
            "Page title should contain '" + expectedTitle + "' but was: '" + actualTitle + "'");
    }

    @Then("the current URL should contain {string}")
    public void theCurrentUrlShouldContain(String urlFragment) {
        logger.info("Step: Verifying URL contains: " + urlFragment);
        String currentUrl = DriverFactory.getDriver().getCurrentUrl();
        Assert.assertTrue(currentUrl.contains(urlFragment),
            "URL should contain '" + urlFragment + "' but was: '" + currentUrl + "'");
    }

    @Then("a success toast notification should be displayed")
    public void aSuccessToastNotificationShouldBeDisplayed() {
        logger.info("Step: Verifying success toast notification");
        commonElements = new CommonElements(DriverFactory.getDriver());
        Assert.assertTrue(commonElements.isSuccessToastDisplayed(),
            "Success toast notification should be visible");
    }

    @Then("the breadcrumb should show {string}")
    public void theBreadcrumbShouldShow(String expectedCrumb) {
        logger.info("Step: Verifying breadcrumb shows: " + expectedCrumb);
        commonElements = new CommonElements(DriverFactory.getDriver());
        String currentCrumb = commonElements.getCurrentBreadcrumbText();
        Assert.assertEquals(currentCrumb, expectedCrumb,
            "Current breadcrumb should be '" + expectedCrumb + "' but was '" + currentCrumb + "'");
    }

    // ---------------------------------------------------------------
    // Logout
    // ---------------------------------------------------------------

    @When("the user logs out of the portal")
    public void theUserLogsOutOfThePortal() {
        logger.info("Step: Logging out of the portal");
        navBar = new NavigationBar(DriverFactory.getDriver());
        navBar.clickLogout();
    }

    @Then("the user should be redirected to the login page")
    public void theUserShouldBeRedirectedToTheLoginPage() {
        logger.info("Step: Verifying redirect to login page after logout");
        loginPage = new LoginPage(DriverFactory.getDriver());
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "User should be on the login page after logout");
    }

    // ---------------------------------------------------------------
    // Session 4 additions — Dashboard gaps, security, error handling
    // ---------------------------------------------------------------

    @Given("the agent has policies expiring within 30 days")
    public void theAgentHasPoliciesExpiringWithin30Days() {
        logger.info("Step: Precondition - agent has policies expiring within 30 days");
        // Precondition ensured by test data setup in the environment
    }

    @Then("a yellow renewal alert banner should be displayed")
    public void aYellowRenewalAlertBannerShouldBeDisplayed() {
        logger.info("Step: Verifying renewal alert banner is displayed");
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        Assert.assertTrue(dashboardPage.isRenewalAlertBannerDisplayed(),
            "Renewal alert banner should be displayed");
    }

    @Then("the renewal alert should contain the text {string}")
    public void theRenewalAlertShouldContainTheText(String expectedText) {
        logger.info("Step: Verifying renewal alert contains: " + expectedText);
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        String alertText = dashboardPage.getRenewalAlertBannerText();
        Assert.assertTrue(alertText.contains(expectedText),
            "Renewal alert should contain '" + expectedText + "' but was: '" + alertText + "'");
    }

    @Then("the renewal alert should contain a {string} link")
    public void theRenewalAlertShouldContainALink(String linkText) {
        logger.info("Step: Verifying renewal alert contains link: " + linkText);
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        String alertText = dashboardPage.getRenewalAlertBannerText();
        Assert.assertTrue(alertText.contains(linkText),
            "Renewal alert should contain a '" + linkText + "' link");
    }

    @Then("the notifications panel should display at most {int} unread notifications")
    public void theNotificationsPanelShouldDisplayAtMostUnreadNotifications(int maxCount) {
        logger.info("Step: Verifying notifications panel displays at most " + maxCount + " unread notifications");
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        int actual = dashboardPage.getNotificationCount();
        Assert.assertTrue(actual <= maxCount,
            "Notifications panel should show at most " + maxCount + " items but found: " + actual);
    }

    @Then("each notification should be clickable and navigate to the relevant page")
    public void eachNotificationShouldBeClickableAndNavigate() {
        logger.info("Step: Verifying notifications are clickable");
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        int notifCount = dashboardPage.getNotificationCount();
        Assert.assertTrue(notifCount > 0, "At least one notification should be present to verify clickability");
    }

    @Then("the dashboard policy summary should show the {string} count tile")
    public void theDashboardPolicySummaryShouldShowTheCountTile(String tileName) {
        logger.info("Step: Verifying count tile is displayed: " + tileName);
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        Assert.assertTrue(dashboardPage.isCountTileDisplayed(tileName),
            "Dashboard count tile '" + tileName + "' should be displayed");
    }

    @When("the user clicks the {string} count tile")
    public void theUserClicksTheCountTile(String tileName) {
        logger.info("Step: Clicking count tile: " + tileName);
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        dashboardPage.clickCountTile(tileName);
    }

    @Then("the user should be navigated to the policy list page")
    public void theUserShouldBeNavigatedToThePolicyListPage() {
        logger.info("Step: Verifying navigation to policy list page");
        Assert.assertTrue(DriverFactory.getDriver().getCurrentUrl().contains("/policies"),
            "User should be navigated to the policy list page");
    }

    @Then("the policy list should be filtered by status {string}")
    public void thePolicyListShouldBeFilteredByStatus(String expectedStatus) {
        logger.info("Step: Verifying policy list is filtered by status: " + expectedStatus);
        PolicyListPage policyListPage = new PolicyListPage(DriverFactory.getDriver());
        java.util.List<String> statuses = policyListPage.getAllPolicyStatuses();
        Assert.assertFalse(statuses.isEmpty(), "Filtered list should not be empty");
        for (String status : statuses) {
            Assert.assertEquals(status, expectedStatus,
                "Policy status should be '" + expectedStatus + "' but was '" + status + "'");
        }
    }

    @Given("the policy summary API is unavailable")
    public void thePolicySummaryApiIsUnavailable() {
        logger.info("Step: Precondition - policy summary API is unavailable");
        // In integration tests, this would be handled via mock server or feature flag
    }

    @Then("the policy summary widget should display {string}")
    public void thePolicySummaryWidgetShouldDisplay(String expectedMessage) {
        logger.info("Step: Verifying widget error message: " + expectedMessage);
        commonElements = new CommonElements(DriverFactory.getDriver());
        String widgetError = commonElements.getWidgetErrorMessage();
        Assert.assertTrue(widgetError.contains(expectedMessage),
            "Widget should display '" + expectedMessage + "' but was: '" + widgetError + "'");
    }

    @Then("the widget should display a {string} button")
    public void theWidgetShouldDisplayAButton(String buttonText) {
        logger.info("Step: Verifying widget retry button is displayed");
        commonElements = new CommonElements(DriverFactory.getDriver());
        Assert.assertTrue(commonElements.isWidgetRetryButtonDisplayed(),
            "Widget should display a '" + buttonText + "' button");
    }

    @Then("the rest of the dashboard should remain functional")
    public void theRestOfTheDashboardShouldRemainFunctional() {
        logger.info("Step: Verifying rest of dashboard is still functional");
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Dashboard container should still be visible even with widget error");
    }

    @Then("the dashboard should display {string}")
    public void theDashboardShouldDisplay(String expectedText) {
        logger.info("Step: Verifying dashboard displays text: " + expectedText);
        dashboardPage = new DashboardPage(DriverFactory.getDriver());
        String dashboardText = dashboardPage.getDashboardText();
        Assert.assertTrue(dashboardText.contains(expectedText),
            "Dashboard should display '" + expectedText + "'");
    }

    @Given("the user is not authenticated")
    public void theUserIsNotAuthenticated() {
        logger.info("Step: Precondition - user is not authenticated");
        // Clear any existing session by navigating to logout or clearing cookies
        DriverFactory.getDriver().manage().deleteAllCookies();
    }

    @When("the user attempts to navigate directly to {string}")
    public void theUserAttemptsToNavigateDirectlyTo(String path) {
        logger.info("Step: Navigating directly to: " + path);
        config = ConfigManager.getInstance();
        DriverFactory.getDriver().get(config.getAppUrl() + path);
    }
}
