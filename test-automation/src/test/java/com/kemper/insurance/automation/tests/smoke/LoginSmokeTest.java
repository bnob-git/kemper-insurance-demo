package com.kemper.insurance.automation.tests.smoke;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.listeners.RetryAnalyzer;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.DashboardPage;
import com.kemper.insurance.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * LoginSmokeTest - Smoke tests for the Kemper Insurance portal authentication flow.
 *
 * <p>These tests verify the most critical login paths in under 5 minutes.
 * Run as part of the smoke suite on every deployment to staging.
 *
 * <p>Requirement coverage: FR-001 (Authentication)
 */
public class LoginSmokeTest extends BaseTest {

    // ---------------------------------------------------------------
    // Happy path smoke tests
    // ---------------------------------------------------------------

    /**
     * Verifies that a valid insurance agent can log in and land on the dashboard.
     * FR-001-AC-001
     */
    @Test(
        groups  = {"smoke", "login", "auth"},
        description = "FR-001-AC-001: Valid agent should be able to log in and access the dashboard",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void testValidAgentLogin() {
        UserTestData agent = UserTestData.VALID_AGENT;

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "Login page should be displayed");
        Assert.assertTrue(loginPage.isKemperLogoDisplayed(),
            "Kemper logo should be visible");

        DashboardPage dashboardPage = loginPage.loginAs(agent.getEmail(), agent.getPassword());
        dashboardPage.waitForDashboardToLoad();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Agent should land on the dashboard after login");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
            "URL should navigate to /dashboard");

        String welcomeMsg = dashboardPage.getWelcomeMessage();
        Assert.assertTrue(welcomeMsg.contains(agent.getFirstName()),
            "Welcome message should contain agent's name: " + agent.getFirstName());
    }

    /**
     * Verifies that a valid customer can log in.
     * FR-001-AC-002
     */
    @Test(
        groups  = {"smoke", "login", "auth"},
        description = "FR-001-AC-002: Valid customer should be able to log in",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void testValidCustomerLogin() {
        UserTestData customer = UserTestData.VALID_CUSTOMER;

        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = loginPage.loginAs(customer.getEmail(), customer.getPassword());
        dashboardPage.waitForDashboardToLoad();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Customer should land on the dashboard after login");

        String loggedInUser = dashboardPage.getLoggedInUserName();
        Assert.assertFalse(loggedInUser.isEmpty(),
            "Logged-in user name should be visible in the nav bar");
    }

    /**
     * Verifies the login page renders correctly (critical UI elements present).
     */
    @Test(
        groups  = {"smoke", "login"},
        description = "Login page should render all required UI elements"
    )
    public void testLoginPageRendersCorrectly() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();

        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should be displayed");
        Assert.assertTrue(loginPage.isKemperLogoDisplayed(), "Kemper logo should be present");
        Assert.assertFalse(loginPage.isErrorBannerDisplayed(), "No error banner should show on initial load");
    }

    /**
     * Verifies that the portal version label is present (basic health check).
     */
    @Test(
        groups  = {"smoke"},
        description = "Portal version label should be visible on login page"
    )
    public void testPortalVersionLabelVisible() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();

        String version = loginPage.getPortalVersion();
        Assert.assertFalse(version.isEmpty(), "Portal version label should be visible");
        Assert.assertTrue(version.startsWith("v"), "Version should start with 'v'");
    }
}
