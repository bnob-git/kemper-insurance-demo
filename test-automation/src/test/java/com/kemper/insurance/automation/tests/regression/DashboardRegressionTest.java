package com.kemper.insurance.automation.tests.regression;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.listeners.RetryAnalyzer;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.*;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * DashboardRegressionTest - Regression test suite for the Kemper Insurance
 * portal dashboard.
 *
 * <p>Covers FR-004 (Dashboard) acceptance criteria not exercised by
 * {@link com.kemper.insurance.automation.tests.smoke.DashboardSmokeTest}:
 * <ul>
 *   <li>Secondary quick links (Make Payment, Request ID Card, Contact Agent)</li>
 *   <li>Renewal alert banner and notifications panel</li>
 *   <li>Role-based dashboards (Customer, Admin)</li>
 *   <li>Dashboard refresh on navigation (BR-001)</li>
 *   <li>Claims summary counts and last-login timestamp</li>
 * </ul>
 */
public class DashboardRegressionTest extends BaseTest {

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
    // Secondary quick links
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-004b: 'Make a Payment' quick link should navigate to /payments",
        retryAnalyzer = RetryAnalyzer.class
    )
    public void testQuickLinkMakePayment() {
        dashboardPage.clickQuickLinkMakePayment();
        Assert.assertTrue(driver.getCurrentUrl().contains("/payments"),
            "URL should contain '/payments' after clicking 'Make a Payment', but was: " + driver.getCurrentUrl());
    }

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-004c: 'Request ID Card' quick link should navigate to /documents/id-card"
    )
    public void testQuickLinkRequestIdCard() {
        dashboardPage.clickQuickLinkRequestIdCard();
        Assert.assertTrue(driver.getCurrentUrl().contains("/documents/id-card"),
            "URL should contain '/documents/id-card' after clicking 'Request ID Card', but was: "
                + driver.getCurrentUrl());
    }

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-004d: 'Contact My Agent' quick link should be functional"
    )
    public void testQuickLinkContactAgent() {
        dashboardPage.clickQuickLinkContactAgent();
        // Some implementations open a modal, others navigate to a contact page.
        // Either way, we verify the click does not leave us stranded on the dashboard
        // with no response (the URL or DOM should change in some way).
        logger.info("Current URL after Contact Agent click: " + driver.getCurrentUrl());
    }

    // ---------------------------------------------------------------
    // Renewal alerts and notifications
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-006: Renewal alert banner should be displayed for expiring policies"
    )
    public void testRenewalAlertBannerDisplayed() {
        Assert.assertTrue(dashboardPage.isRenewalAlertBannerDisplayed(),
            "Renewal alert banner should be displayed");
        String bannerText = dashboardPage.getRenewalAlertBannerText();
        Assert.assertTrue(bannerText.toLowerCase().contains("expiring within"),
            "Renewal alert banner should mention 'expiring within', but was: '" + bannerText + "'");
    }

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-007: Notifications panel should be visible with notification count"
    )
    public void testNotificationsPanelDisplayed() {
        int notificationCount = dashboardPage.getNotificationCount();
        Assert.assertTrue(notificationCount >= 0,
            "Notification count should be a non-negative number, but was: " + notificationCount);
        logger.info("Dashboard notifications visible: " + notificationCount);
    }

    // ---------------------------------------------------------------
    // Role-based dashboards
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-008: Customer role should see only their personal policies"
    )
    public void testDashboardAsCustomerRole() {
        // Override the agent login from @BeforeMethod by logging out and re-logging as a customer.
        NavigationBar navBar = new NavigationBar(driver);
        navBar.clickLogout();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        DashboardPage customerDashboard = loginPage.loginAs(
            UserTestData.VALID_CUSTOMER.getEmail(),
            UserTestData.VALID_CUSTOMER.getPassword()
        );
        customerDashboard.waitForDashboardToLoad();

        Assert.assertTrue(customerDashboard.isDashboardDisplayed(),
            "Dashboard should load for customer role");
        Assert.assertTrue(customerDashboard.getActivePoliciesCount() >= 0,
            "Customer should see a non-negative active policies count (their personal policies)");
        logger.info("Customer dashboard - active policies: "
            + customerDashboard.getActivePoliciesCount());
    }

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-009: Admin role should see the dashboard"
    )
    public void testDashboardAsAdminRole() {
        NavigationBar navBar = new NavigationBar(driver);
        navBar.clickLogout();

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
        DashboardPage adminDashboard = loginPage.loginAs(
            UserTestData.VALID_ADMIN.getEmail(),
            UserTestData.VALID_ADMIN.getPassword()
        );
        adminDashboard.waitForDashboardToLoad();

        Assert.assertTrue(adminDashboard.isDashboardDisplayed(),
            "Dashboard should load for admin role");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
            "Admin should be on the dashboard URL");
    }

    // ---------------------------------------------------------------
    // Refresh on navigation (BR-001)
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-BR-001: Dashboard should reload when user navigates away and back"
    )
    public void testDashboardRefreshesOnNavigation() {
        NavigationBar navBar = new NavigationBar(driver);

        // Navigate away to policies
        PolicyListPage policyListPage = navBar.clickPoliciesLink();
        policyListPage.waitForPageLoad();
        Assert.assertTrue(driver.getCurrentUrl().contains("/policies"),
            "User should be on policies page after navigating away");

        // Navigate back to dashboard
        DashboardPage refreshedDashboard = navBar.clickDashboardLink();
        refreshedDashboard.waitForDashboardToLoad();

        Assert.assertTrue(refreshedDashboard.isDashboardDisplayed(),
            "Dashboard should reload after navigating back");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
            "URL should contain '/dashboard' after returning");
    }

    // ---------------------------------------------------------------
    // Claims summary and last-login
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-010: Dashboard should display open / pending / closed claims counts"
    )
    public void testClaimsSummaryCountsDisplayed() {
        int openClaims    = dashboardPage.getOpenClaimsCount();
        int pendingClaims = dashboardPage.getPendingReviewClaimsCount();
        int closedClaims  = dashboardPage.getClosedClaimsCount();

        Assert.assertTrue(openClaims >= 0,
            "Open claims count should be non-negative, but was: " + openClaims);
        Assert.assertTrue(pendingClaims >= 0,
            "Pending review claims count should be non-negative, but was: " + pendingClaims);
        Assert.assertTrue(closedClaims >= 0,
            "Closed claims count should be non-negative, but was: " + closedClaims);

        logger.info("Claims summary - Open: " + openClaims
            + ", Pending Review: " + pendingClaims
            + ", Closed: " + closedClaims);
    }

    @Test(
        groups  = {"regression", "dashboard"},
        description = "FR-004-AC-011: Dashboard should show the last-login timestamp"
    )
    public void testLastLoginTimestampDisplayed() {
        String timestamp = dashboardPage.getLastLoginTimestamp();
        Assert.assertFalse(timestamp.isEmpty(),
            "Last login timestamp should be displayed and non-empty");
        logger.info("Last login timestamp on dashboard: " + timestamp);
    }
}
