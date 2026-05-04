package com.kemper.insurance.automation.tests.regression;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.DashboardPage;
import com.kemper.insurance.automation.pages.LoginPage;
import com.kemper.insurance.automation.pages.NavigationBar;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * SessionManagementTest - Regression suite for browser session, logout,
 * and session-state behaviour in the Kemper Insurance portal.
 *
 * <p>Requirement coverage: FR-001 (Authentication) AC-009 and AC-010.
 */
public class SessionManagementTest extends BaseTest {

    private LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void goToLoginPage() {
        // Each test controls its own login flow, so we only stage the
        // browser on the login page here.
        navigateToLoginPage();
        loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
    }

    // ---------------------------------------------------------------
    // FR-001 AC-009: Session persists across page refresh
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-009: User session should persist after a page refresh"
    )
    public void testSessionPersistsAfterPageRefresh() {
        DashboardPage dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Dashboard should be displayed after initial login");

        refreshPage();
        dashboardPage.waitForDashboardToLoad();

        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Dashboard should still be displayed after page refresh - session must persist");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
            "User should remain on the dashboard URL after refresh, but was: "
                + driver.getCurrentUrl());
    }

    // ---------------------------------------------------------------
    // FR-001 AC-010: Logout clears session and redirects to login
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-010: Logout should redirect the user to the login page"
    )
    public void testLogoutRedirectsToLoginPage() {
        DashboardPage dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();

        NavigationBar navBar = new NavigationBar(driver);
        LoginPage postLogoutPage = navBar.clickLogout();
        postLogoutPage.waitForPageLoad();

        Assert.assertTrue(postLogoutPage.isLoginPageDisplayed(),
            "User should be on the login page after logout");
    }

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-010: Browser back-button after logout should not restore the dashboard"
    )
    public void testBackButtonAfterLogoutDoesNotAccessDashboard() {
        DashboardPage dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();

        NavigationBar navBar = new NavigationBar(driver);
        navBar.clickLogout();
        loginPage.waitForPageLoad();

        navigateBack();

        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
            "After back-button following logout, URL should contain '/login', but was: "
                + driver.getCurrentUrl());
    }

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-010: Direct navigation to /dashboard after logout should redirect to login"
    )
    public void testLogoutClearsSessionState() {
        DashboardPage dashboardPage = loginPage.loginAs(
            UserTestData.VALID_AGENT.getEmail(),
            UserTestData.VALID_AGENT.getPassword()
        );
        dashboardPage.waitForDashboardToLoad();

        NavigationBar navBar = new NavigationBar(driver);
        navBar.clickLogout();
        loginPage.waitForPageLoad();

        // Attempt to access the dashboard directly without an active session
        navigateTo("/dashboard");
        loginPage.waitForPageLoad();

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "User should be redirected to the login page when accessing /dashboard without a session");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
            "URL should contain '/login' after attempted unauthenticated access, but was: "
                + driver.getCurrentUrl());
    }
}
