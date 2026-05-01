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
}
