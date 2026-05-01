package com.kemper.insurance.automation.tests.regression;

import com.kemper.insurance.automation.base.BaseTest;
import com.kemper.insurance.automation.models.UserTestData;
import com.kemper.insurance.automation.pages.DashboardPage;
import com.kemper.insurance.automation.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * AuthRegressionTest - Regression test suite for Kemper Insurance portal authentication.
 *
 * <p>Covers edge cases and negative scenarios beyond basic smoke coverage:
 * <ul>
 *   <li>Admin login</li>
 *   <li>Invalid credentials variations</li>
 *   <li>Account lockout after 5 failures</li>
 *   <li>Empty field validation</li>
 *   <li>Session persistence</li>
 * </ul>
 *
 * <p>Requirement coverage: FR-001 (Authentication)
 */
public class AuthRegressionTest extends BaseTest {

    // ---------------------------------------------------------------
    // Valid login scenarios
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-003: Admin user should be able to login with elevated permissions"
    )
    public void testAdminLogin() {
        UserTestData admin = UserTestData.VALID_ADMIN;
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = loginPage.loginAs(admin.getEmail(), admin.getPassword());

        dashboardPage.waitForDashboardToLoad();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Admin should land on the dashboard");
        // Admin should see their name
        String displayName = dashboardPage.getLoggedInUserName();
        Assert.assertFalse(displayName.isEmpty(), "Admin name should be visible in nav");
    }

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-009: Session should persist after browser page refresh"
    )
    public void testSessionPersistenceAfterRefresh() {
        UserTestData agent = UserTestData.VALID_AGENT;
        LoginPage loginPage = new LoginPage(driver);
        DashboardPage dashboardPage = loginPage.loginAs(agent.getEmail(), agent.getPassword());
        dashboardPage.waitForDashboardToLoad();

        // Refresh the page
        driver.navigate().refresh();
        dashboardPage.waitForDashboardToLoad();

        // Should still be on dashboard, not redirected to login
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "User should remain on dashboard after page refresh (session intact)");
        Assert.assertFalse(driver.getCurrentUrl().contains("/login"),
            "User should NOT be redirected to login after page refresh");
    }

    // ---------------------------------------------------------------
    // Invalid credential scenarios
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-004: Login with invalid password should show error"
    )
    public void testLoginWithInvalidPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.attemptInvalidLogin(
            UserTestData.VALID_AGENT.getEmail(),
            "WrongPassword@12345"
        );

        Assert.assertTrue(loginPage.isErrorBannerDisplayed(),
            "Error banner should be displayed for invalid password");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "User should remain on the login page");

        String errorMsg = loginPage.getErrorBannerText();
        Assert.assertFalse(errorMsg.isEmpty(), "Error message should not be empty");
        logger.info("Error message for invalid password: " + errorMsg);
    }

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-005: Login with non-existent email should show error"
    )
    public void testLoginWithNonExistentEmail() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.attemptInvalidLogin("nobody@doesnotexist.com", "SomePassword123!");

        Assert.assertTrue(loginPage.isErrorBannerDisplayed(),
            "Error banner should be displayed for non-existent email");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "User should remain on the login page");
    }

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-006: Submitting empty login form should show field validation errors"
    )
    public void testLoginWithEmptyFields() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.clickLoginButton(); // Submit without entering anything

        // Both fields should show validation errors
        String emailError    = loginPage.getEmailValidationMessage();
        String passwordError = loginPage.getPasswordValidationMessage();

        Assert.assertFalse(emailError.isEmpty(),
            "Email field validation error should be displayed");
        Assert.assertFalse(passwordError.isEmpty(),
            "Password field validation error should be displayed");

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "User should remain on login page when submitting empty form");
    }

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-007: Submitting with only email filled should show password error"
    )
    public void testLoginWithEmptyPassword() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.enterEmail(UserTestData.VALID_AGENT.getEmail());
        loginPage.clickLoginButton();

        String passwordError = loginPage.getPasswordValidationMessage();
        Assert.assertFalse(passwordError.isEmpty(),
            "Password field validation error should be displayed when only email is entered");
    }

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-007b: Submitting with only password filled should show email error"
    )
    public void testLoginWithEmptyEmail() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.enterPassword("SomePassword123!");
        loginPage.clickLoginButton();

        String emailError = loginPage.getEmailValidationMessage();
        Assert.assertFalse(emailError.isEmpty(),
            "Email field validation error should be displayed when only password is entered");
    }

    // ---------------------------------------------------------------
    // Account lockout
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "auth"},
        description = "FR-001-AC-008: Account should be locked after 5 failed login attempts",
        priority = 10  // Run last to avoid interfering with other tests using same account
    )
    public void testAccountLockoutAfter5FailedAttempts() {
        LoginPage loginPage = new LoginPage(driver);
        String lockoutEmail = "lockout.test.user@kemper.com";

        // Make 4 failed attempts (should see remaining warnings)
        for (int attempt = 1; attempt <= 4; attempt++) {
            loginPage.attemptInvalidLogin(lockoutEmail, "WrongPassword" + attempt);
            logger.info("Failed attempt " + attempt + " for lockout test");
        }

        // 5th failed attempt should trigger lockout
        loginPage.attemptInvalidLogin(lockoutEmail, "WrongPassword5");

        Assert.assertTrue(loginPage.isAccountLockedMessageDisplayed(),
            "Account lockout message should appear after 5 failed attempts");

        String lockoutMsg = loginPage.getAccountLockedMessage();
        Assert.assertFalse(lockoutMsg.isEmpty(), "Lockout message should not be empty");
        logger.info("Account lockout message: " + lockoutMsg);
    }

    // ---------------------------------------------------------------
    // Remember Me
    // ---------------------------------------------------------------

    @Test(
        groups  = {"regression", "auth"},
        description = "Remember Me checkbox should be toggleable on the login page"
    )
    public void testRememberMeCheckboxToggle() {
        LoginPage loginPage = new LoginPage(driver);
        boolean initialState = loginPage.isRememberMeChecked();

        loginPage.toggleRememberMe();
        Assert.assertNotEquals(loginPage.isRememberMeChecked(), initialState,
            "Remember Me checkbox state should change after clicking it");

        loginPage.toggleRememberMe();
        Assert.assertEquals(loginPage.isRememberMeChecked(), initialState,
            "Remember Me checkbox should return to initial state after toggling twice");
    }
}
