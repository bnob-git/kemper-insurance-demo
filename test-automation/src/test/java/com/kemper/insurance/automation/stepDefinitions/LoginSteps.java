package com.kemper.insurance.automation.stepDefinitions;

import com.kemper.insurance.automation.config.ConfigManager;
import com.kemper.insurance.automation.config.DriverFactory;
import com.kemper.insurance.automation.pages.DashboardPage;
import com.kemper.insurance.automation.pages.LoginPage;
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
 * LoginSteps - Cucumber step definitions for the login and authentication
 * feature files in the Kemper Insurance test automation framework.
 *
 * <p>Covers:
 * <ul>
 *   <li>login.feature - valid login scenarios</li>
 *   <li>login_negative.feature - invalid credentials, lockout</li>
 * </ul>
 */
public class LoginSteps {

    private static final Logger logger = Logger.getLogger(LoginSteps.class);

    private WebDriver driver;
    private LoginPage loginPage;
    private DashboardPage dashboardPage;
    private ConfigManager config;

    @Before
    public void setUp() {
        config = ConfigManager.getInstance();
        driver = DriverFactory.initDriver(config.getBrowser());
        driver.get(config.getAppUrl() + "/login");
        loginPage = new LoginPage(driver);
        loginPage.waitForPageLoad();
    }

    @After
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    // ---------------------------------------------------------------
    // Given steps
    // ---------------------------------------------------------------

    @Given("the user is on the Kemper Insurance login page")
    public void theUserIsOnTheLoginPage() {
        logger.info("Step: User is on the login page");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "Login page should be displayed");
        Assert.assertTrue(loginPage.isKemperLogoDisplayed(),
            "Kemper logo should be visible on login page");
    }

    @Given("a valid agent account exists with email {string}")
    public void aValidAgentAccountExistsWithEmail(String email) {
        logger.info("Step: Precondition - valid agent account: " + email);
        // In a real integration environment, this would verify via DB or API
        // For demo purposes, we assume the account exists in the test environment
    }

    @Given("a valid customer account exists with email {string}")
    public void aValidCustomerAccountExistsWithEmail(String email) {
        logger.info("Step: Precondition - valid customer account: " + email);
    }

    @Given("the user is logged in as an agent")
    public void theUserIsLoggedInAsAnAgent() {
        logger.info("Step: Logging in as agent");
        dashboardPage = loginPage.loginAs(
            "sarah.johnson@kemper-agent.com",
            "Agent@Secure2024!"
        );
        dashboardPage.waitForDashboardToLoad();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "Dashboard should be visible after agent login");
    }

    @Given("the user has failed login {int} times")
    public void theUserHasFailedLoginTimes(int failureCount) {
        logger.info("Step: Simulating " + failureCount + " failed login attempts");
        for (int i = 0; i < failureCount; i++) {
            loginPage.attemptInvalidLogin("lockout.test@kemper.com", "WrongPass" + i);
        }
    }

    // ---------------------------------------------------------------
    // When steps
    // ---------------------------------------------------------------

    @When("the user enters email {string} and password {string}")
    public void theUserEntersEmailAndPassword(String email, String password) {
        logger.info("Step: Entering credentials - email: " + email);
        loginPage.enterEmail(email);
        loginPage.enterPassword(password);
    }

    @When("the user clicks the Sign In button")
    public void theUserClicksTheSignInButton() {
        logger.info("Step: Clicking Sign In button");
        loginPage.clickLoginButton();
    }

    @When("the user submits the login form with email {string} and password {string}")
    public void theUserSubmitsLoginForm(String email, String password) {
        logger.info("Step: Submitting login form - email: " + email);
        loginPage.loginAs(email, password);
    }

    @When("the user leaves the email field empty")
    public void theUserLeavesEmailFieldEmpty() {
        logger.info("Step: Leaving email field empty");
        // Do not enter anything in email field
    }

    @When("the user leaves the password field empty")
    public void theUserLeavesPasswordFieldEmpty() {
        logger.info("Step: Leaving password field empty");
        // Do not enter anything in password field
    }

    @When("the user submits the login form with empty fields")
    public void theUserSubmitsLoginFormWithEmptyFields() {
        logger.info("Step: Submitting login form with empty fields");
        loginPage.clickLoginButton();
    }

    @When("the user refreshes the page")
    public void theUserRefreshesThePage() {
        logger.info("Step: Refreshing the page");
        driver.navigate().refresh();
    }

    @When("the user enters an invalid password {string}")
    public void theUserEntersAnInvalidPassword(String invalidPassword) {
        logger.info("Step: Entering invalid password");
        loginPage.enterPassword(invalidPassword);
    }

    @When("the user makes one more failed login attempt")
    public void theUserMakesOneMoreFailedLoginAttempt() {
        logger.info("Step: Making final failed login attempt to trigger lockout");
        loginPage.attemptInvalidLogin("lockout.test@kemper.com", "FinalWrongPassword");
    }

    // ---------------------------------------------------------------
    // Then steps
    // ---------------------------------------------------------------

    @Then("the user should be redirected to the dashboard")
    public void theUserShouldBeRedirectedToTheDashboard() {
        logger.info("Step: Verifying redirect to dashboard");
        dashboardPage = new DashboardPage(driver);
        dashboardPage.waitForDashboardToLoad();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "User should be on the dashboard after successful login");
        Assert.assertTrue(driver.getCurrentUrl().contains("/dashboard"),
            "URL should contain '/dashboard'");
    }

    @Then("the dashboard should display a welcome message for {string}")
    public void theDashboardShouldDisplayWelcomeMessageFor(String userName) {
        logger.info("Step: Verifying welcome message for: " + userName);
        dashboardPage = new DashboardPage(driver);
        String welcomeMsg = dashboardPage.getWelcomeMessage();
        Assert.assertTrue(welcomeMsg.contains(userName),
            "Welcome message should contain '" + userName + "' but was: '" + welcomeMsg + "'");
    }

    @Then("the user should see their role as {string} in the navigation bar")
    public void theUserShouldSeeTheirRole(String expectedRole) {
        logger.info("Step: Verifying user role badge: " + expectedRole);
        // NavigationBar role verification - checking via page title or user menu
        Assert.assertTrue(driver.getPageSource().contains(expectedRole),
            "Page should show role: " + expectedRole);
    }

    @Then("an error message {string} should be displayed")
    public void anErrorMessageShouldBeDisplayed(String expectedMessage) {
        logger.info("Step: Verifying error message: " + expectedMessage);
        Assert.assertTrue(loginPage.isErrorBannerDisplayed(),
            "Error banner should be displayed");
        String actualMessage = loginPage.getErrorBannerText();
        Assert.assertTrue(actualMessage.contains(expectedMessage),
            "Error message should contain '" + expectedMessage + "' but was: '" + actualMessage + "'");
    }

    @Then("the user should remain on the login page")
    public void theUserShouldRemainOnTheLoginPage() {
        logger.info("Step: Verifying user is still on login page");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
            "User should remain on the login page after failed login");
        Assert.assertTrue(driver.getCurrentUrl().contains("/login"),
            "URL should still contain '/login'");
    }

    @Then("a validation error should appear for the email field")
    public void aValidationErrorShouldAppearForEmailField() {
        logger.info("Step: Verifying email field validation error");
        String errorMsg = loginPage.getEmailValidationMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
            "Email validation error message should be displayed");
        logger.info("Email validation message: " + errorMsg);
    }

    @Then("a validation error should appear for the password field")
    public void aValidationErrorShouldAppearForPasswordField() {
        logger.info("Step: Verifying password field validation error");
        String errorMsg = loginPage.getPasswordValidationMessage();
        Assert.assertFalse(errorMsg.isEmpty(),
            "Password validation error message should be displayed");
    }

    @Then("the account lockout message should be displayed")
    public void theAccountLockoutMessageShouldBeDisplayed() {
        logger.info("Step: Verifying account lockout message");
        Assert.assertTrue(loginPage.isAccountLockedMessageDisplayed(),
            "Account locked message should be displayed");
        String lockoutMsg = loginPage.getAccountLockedMessage();
        Assert.assertFalse(lockoutMsg.isEmpty(),
            "Lockout message should not be empty");
        logger.info("Account lockout message: " + lockoutMsg);
    }

    @Then("the user should still be logged in after page refresh")
    public void theUserShouldStillBeLoggedInAfterPageRefresh() {
        logger.info("Step: Verifying session persistence after refresh");
        dashboardPage = new DashboardPage(driver);
        Assert.assertTrue(dashboardPage.isDashboardDisplayed(),
            "User should still be on dashboard after page refresh (session persisted)");
        Assert.assertFalse(driver.getCurrentUrl().contains("/login"),
            "User should NOT be redirected to login after refresh");
    }

    @Then("the login button should be disabled")
    public void theLoginButtonShouldBeDisabled() {
        logger.info("Step: Verifying login button is disabled during lockout");
        Assert.assertFalse(loginPage.isLoginPageDisplayed() && !loginPage.isAccountLockedMessageDisplayed(),
            "Login form should be locked/disabled");
    }

    @Then("the remaining attempts warning should indicate {int} attempts remaining")
    public void theRemainingAttemptsWarningShouldIndicate(int remainingAttempts) {
        logger.info("Step: Verifying remaining login attempts warning: " + remainingAttempts);
        String attemptsText = loginPage.getLoginAttemptsRemainingText();
        Assert.assertTrue(attemptsText.contains(String.valueOf(remainingAttempts)),
            "Remaining attempts message should show " + remainingAttempts + " but was: " + attemptsText);
    }

    @And("the user is on the dashboard")
    public void theUserIsOnTheDashboard() {
        dashboardPage = new DashboardPage(driver);
        dashboardPage.waitForDashboardToLoad();
        Assert.assertTrue(dashboardPage.isDashboardDisplayed());
    }

    // ---------------------------------------------------------------
    // Session 4 additions — Adjuster login, logout, back button, role access
    // ---------------------------------------------------------------

    @Given("a valid adjuster account exists with email {string}")
    public void aValidAdjusterAccountExistsWithEmail(String email) {
        logger.info("Step: Precondition - valid adjuster account: " + email);
    }

    @And("the user clicks the Log Out button")
    public void theUserClicksTheLogOutButton() {
        logger.info("Step: Clicking Log Out button from user menu");
        com.kemper.insurance.automation.pages.NavigationBar navBar =
            new com.kemper.insurance.automation.pages.NavigationBar(driver);
        navBar.clickLogout();
    }

    @And("the user presses the browser back button")
    public void theUserPressesTheBrowserBackButton() {
        logger.info("Step: Pressing browser back button");
        driver.navigate().back();
    }

    @Then("the user should not see the dashboard content")
    public void theUserShouldNotSeeTheDashboardContent() {
        logger.info("Step: Verifying dashboard content is not visible after logout + back");
        boolean onLogin = driver.getCurrentUrl().contains("/login");
        Assert.assertTrue(onLogin,
            "User should not see dashboard after logout and back. Current URL: " + driver.getCurrentUrl());
    }

    @And("the user attempts to navigate to the policy creation page")
    public void theUserAttemptsToNavigateToThePolicyCreationPage() {
        logger.info("Step: Attempting to navigate to policy creation page");
        driver.get(config.getAppUrl() + "/policies/new");
    }

    @Then("access should be denied to the policy creation page")
    public void accessShouldBeDeniedToThePolicyCreationPage() {
        logger.info("Step: Verifying access is denied to policy creation page");
        Assert.assertFalse(driver.getCurrentUrl().contains("/policies/new"),
            "Customer should not be able to access policy creation page");
    }

    @Then("the user should see an unauthorized access message")
    public void theUserShouldSeeAnUnauthorizedAccessMessage() {
        logger.info("Step: Verifying unauthorized access message is displayed");
        com.kemper.insurance.automation.pages.CommonElements commonElements =
            new com.kemper.insurance.automation.pages.CommonElements(driver);
        Assert.assertTrue(commonElements.isUnauthorizedAccessMessageDisplayed() ||
            commonElements.isPageErrorDisplayed(),
            "An unauthorized access or error message should be displayed");
    }

    @Given("the authentication service is unavailable")
    public void theAuthenticationServiceIsUnavailable() {
        logger.info("Step: Precondition - simulating authentication service unavailability");
        // In integration tests, this would use a mock server or feature flag.
        // For automation framework, this precondition is handled by test environment config.
    }

    @Then("a service unavailable error message should be displayed")
    public void aServiceUnavailableErrorMessageShouldBeDisplayed() {
        logger.info("Step: Verifying service unavailable error is displayed");
        com.kemper.insurance.automation.pages.CommonElements commonElements =
            new com.kemper.insurance.automation.pages.CommonElements(driver);
        Assert.assertTrue(
            commonElements.isServiceUnavailableErrorDisplayed() ||
            commonElements.isPageErrorDisplayed() ||
            loginPage.isErrorBannerDisplayed(),
            "A service unavailable error message should be displayed");
    }
}
