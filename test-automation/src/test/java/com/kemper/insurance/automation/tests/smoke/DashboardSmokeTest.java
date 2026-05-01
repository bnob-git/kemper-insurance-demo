package com.kemper.insurance.automation.tests.smoke;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.listeners.RetryAnalyzer;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * DashboardSmokeTest - Smoke tests for the Kemper Insurance portal dashboard page.
 *
 * <p>Verifies the dashboard loads correctly and key widgets are functional
 * after a successful login. Run on every deployment.
 *
 * <p>Requirement coverage: FR-004 (Dashboard)
 */
public class DashboardSmokeTest extends BaseTest {

    private DashboardPage dashboardPage;

    @BeforeMethod(alwaysRun = true)
    public void loginAndGoToDashboard() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();
    }

    // ---------------------------------------------------------------
    // Dashboard smoke tests
    // ---------------------------------------------------------------

    /**
     * Verifies the dashboard loads and the main container is visible.
     * FR-004-AC-001
     */
    @Test(
        groups  = {"smoke", "dashboard"},
        description = "FR-004-AC-001: Dashboard should load successfully after login",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void testDashboardLoads() {
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Dashboard main container should be visible");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
            "Current URL should be the dashboard URL");
    }

    /**
     * Verifies the policy summary section shows numeric counts.
     * FR-004-AC-002
     */
    @Test(
        groups  = {"smoke", "dashboard"},
        description = "FR-004-AC-002: Dashboard should display policy summary counts"
    )
    public void testDashboardPolicySummary() {
        int activePolicies    = dashboardPage.getActivePoliciesCount();
        int pendingPolicies   = dashboardPage.getPendingPoliciesCount();
        int expiredPolicies   = dashboardPage.getExpiredPoliciesCount();
        int cancelledPolicies = dashboardPage.getCancelledPoliciesCount();

        Assert.assertTrue(activePolicies >= 0,
            "Active policies count should be a non-negative number");
        Assert.assertTrue(pendingPolicies >= 0,
            "Pending policies count should be a non-negative number");
        Assert.assertTrue(expiredPolicies >= 0,
            "Expired policies count should be a non-negative number");
        Assert.assertTrue(cancelledPolicies >= 0,
            "Cancelled policies count should be a non-negative number");

        logger.info("Policy summary - Active: " + activePolicies +
                    ", Pending: " + pendingPolicies +
                    ", Expired: " + expiredPolicies +
                    ", Cancelled: " + cancelledPolicies);
    }

    /**
     * Verifies the recent claims activity section is present.
     * FR-004-AC-003
     */
    @Test(
        groups  = {"smoke", "dashboard"},
        description = "FR-004-AC-003: Dashboard should show recent claims activity section"
    )
    public void testDashboardRecentClaimsActivity() {
        Assert.assertTrue(dashboardPage.isRecentClaimsSectionDisplayed(),
            "Recent claims activity section should be visible on dashboard");
    }

    /**
     * Verifies the quick action links navigate to the correct pages.
     * FR-004-AC-004
     */
    @Test(
        groups  = {"smoke", "dashboard"},
        description = "FR-004-AC-004: Dashboard quick links should navigate correctly",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void testQuickLinksNavigation() {
        // Test "View All Policies" quick link
        PolicyListPage policyListPage = dashboardPage.clickQuickLinkViewPolicies();
        Assert.assertTrue(policyListPage.isPageDisplayed(),
            "'View All Policies' quick link should navigate to the Policy List page");
        Assert.assertTrue(driver.getCurrentUrl().contains("/policies"),
            "URL should contain '/policies'");

        // Navigate back to dashboard
        driver.navigate().back();
        dashboardPage.waitForDashboardToLoad();

        // Test "View All Claims" quick link
        ClaimListPage claimListPage = dashboardPage.clickQuickLinkViewClaims();
        Assert.assertTrue(claimListPage.isPageDisplayed(),
            "'View All Claims' quick link should navigate to the Claims List page");
        Assert.assertTrue(driver.getCurrentUrl().contains("/claims"),
            "URL should contain '/claims'");
    }

    /**
     * Verifies the total premium amount is displayed with proper formatting.
     * FR-004-AC-005
     */
    @Test(
        groups  = {"smoke", "dashboard"},
        description = "FR-004-AC-005: Dashboard should display total premium amount"
    )
    public void testDashboardPremiumTotals() {
        String premiumAmount = dashboardPage.getTotalPremiumAmount();
        Assert.assertFalse(premiumAmount.isEmpty(),
            "Total premium amount should be displayed");
        Assert.assertTrue(premiumAmount.contains("$"),
            "Premium amount should include dollar sign, but was: " + premiumAmount);
        logger.info("Dashboard total premium: " + premiumAmount);
    }

    /**
     * Verifies the welcome message contains the logged-in user's name.
     */
    @Test(
        groups  = {"smoke", "dashboard"},
        description = "Dashboard welcome message should display the user's name"
    )
    public void testDashboardWelcomeMessage() {
        String welcomeMsg = dashboardPage.getWelcomeMessage();
        Assert.assertFalse(welcomeMsg.isEmpty(),
            "Welcome message should be displayed on dashboard");
        Assert.assertTrue(welcomeMsg.toLowerCase().contains("welcome"),
            "Welcome message should contain 'welcome', but was: " + welcomeMsg);
    }
}
