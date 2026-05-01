package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * LoginPage - Page Object for the Kemper Insurance portal login screen.
 *
 * <p>URL: /login
 *
 * <p>Covers:
 * <ul>
 *   <li>Agent / Customer / Admin login flows</li>
 *   <li>Validation error messages for invalid credentials</li>
 *   <li>Account lockout after repeated failures</li>
 *   <li>Forgot password and SSO navigation</li>
 * </ul>
 */
public class LoginPage extends BasePage {

    // ---------------------------------------------------------------
    // Web Elements via @FindBy (PageFactory)
    // ---------------------------------------------------------------

    @FindBy(id = "email")
    private WebElement emailInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(css = "button[data-testid='login-submit-btn']")
    private WebElement loginButton;

    @FindBy(css = "[data-testid='forgot-password-link']")
    private WebElement forgotPasswordLink;

    @FindBy(css = "[data-testid='sso-login-btn']")
    private WebElement ssoLoginButton;

    @FindBy(css = "[data-testid='error-banner']")
    private WebElement errorBanner;

    @FindBy(css = "[data-testid='email-validation-msg']")
    private WebElement emailValidationMessage;

    @FindBy(css = "[data-testid='password-validation-msg']")
    private WebElement passwordValidationMessage;

    @FindBy(css = "[data-testid='account-locked-msg']")
    private WebElement accountLockedMessage;

    @FindBy(css = "[data-testid='login-attempts-remaining']")
    private WebElement loginAttemptsRemainingMessage;

    @FindBy(css = ".kemper-logo")
    private WebElement kemperLogo;

    @FindBy(css = "[data-testid='remember-me-checkbox']")
    private WebElement rememberMeCheckbox;

    @FindBy(css = "[data-testid='portal-version-label']")
    private WebElement portalVersionLabel;

    @FindBy(css = "[data-testid='contact-support-link']")
    private WebElement contactSupportLink;

    @FindBy(css = "[data-testid='session-expired-banner']")
    private WebElement sessionExpiredBanner;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Page actions
    // ---------------------------------------------------------------

    /**
     * Enters the user's email address into the email field.
     */
    public LoginPage enterEmail(String email) {
        logger.info("Entering email: " + email);
        enterText(emailInput, email);
        return this;
    }

    /**
     * Enters the user's password into the password field.
     */
    public LoginPage enterPassword(String password) {
        logger.info("Entering password: [MASKED]");
        enterText(passwordInput, password);
        return this;
    }

    /**
     * Clicks the Sign In / Login button.
     */
    public void clickLoginButton() {
        logger.info("Clicking Login button");
        clickElement(loginButton);
        waitForLoadingSpinnerToDisappear();
    }

    /**
     * Full login sequence: enter credentials and submit.
     * Returns a DashboardPage on successful login.
     */
    public DashboardPage loginAs(String email, String password) {
        logger.info("Logging in as: " + email);
        enterEmail(email);
        enterPassword(password);
        clickLoginButton();
        return new DashboardPage(driver);
    }

    /**
     * Attempts a login that is expected to fail (e.g., invalid credentials).
     * Does NOT navigate away - remains on LoginPage.
     */
    public LoginPage attemptInvalidLogin(String email, String password) {
        logger.info("Attempting invalid login with email: " + email);
        enterEmail(email);
        enterPassword(password);
        clickLoginButton();
        return this;
    }

    /**
     * Clicks the "Forgot Password" link.
     */
    public void clickForgotPasswordLink() {
        logger.info("Clicking Forgot Password link");
        clickElement(forgotPasswordLink);
    }

    /**
     * Clicks the SSO (Single Sign-On) login button.
     */
    public void clickSsoLoginButton() {
        logger.info("Clicking SSO Login button");
        clickElement(ssoLoginButton);
    }

    /**
     * Toggles the "Remember Me" checkbox.
     */
    public LoginPage toggleRememberMe() {
        logger.info("Toggling Remember Me checkbox");
        clickElement(rememberMeCheckbox);
        return this;
    }

    /**
     * Clicks the Contact Support link in the footer.
     */
    public void clickContactSupportLink() {
        logger.info("Clicking Contact Support link");
        clickElement(contactSupportLink);
    }

    // ---------------------------------------------------------------
    // Page state queries
    // ---------------------------------------------------------------

    /**
     * Returns true if the login page is currently displayed.
     * Checks for the presence of the email input field.
     */
    public boolean isLoginPageDisplayed() {
        return isElementVisible(emailInput);
    }

    /**
     * Returns the text of the general error banner (e.g., "Invalid credentials").
     */
    public String getErrorBannerText() {
        return getElementText(errorBanner);
    }

    /**
     * Returns the inline validation message below the email field.
     */
    public String getEmailValidationMessage() {
        return getElementText(emailValidationMessage);
    }

    /**
     * Returns the inline validation message below the password field.
     */
    public String getPasswordValidationMessage() {
        return getElementText(passwordValidationMessage);
    }

    /**
     * Returns the account lockout message displayed after too many failed attempts.
     */
    public String getAccountLockedMessage() {
        waitForElementVisible(accountLockedMessage);
        return getElementText(accountLockedMessage);
    }

    /**
     * Returns the "X attempts remaining" message shown during lockout countdown.
     */
    public String getLoginAttemptsRemainingText() {
        return getElementText(loginAttemptsRemainingMessage);
    }

    /**
     * Returns true if the account locked message is currently displayed.
     */
    public boolean isAccountLockedMessageDisplayed() {
        return isElementVisible(accountLockedMessage);
    }

    /**
     * Returns true if the general error banner is visible.
     */
    public boolean isErrorBannerDisplayed() {
        return isElementVisible(errorBanner);
    }

    /**
     * Returns true if the session-expired banner is visible (shown after timeout).
     */
    public boolean isSessionExpiredBannerDisplayed() {
        return isElementVisible(sessionExpiredBanner);
    }

    /**
     * Returns the portal version label text (e.g., "v2.14.3").
     */
    public String getPortalVersion() {
        return getElementText(portalVersionLabel);
    }

    /**
     * Returns true if the Kemper logo is visible on the login page.
     */
    public boolean isKemperLogoDisplayed() {
        return isElementVisible(kemperLogo);
    }

    /**
     * Returns true if the Remember Me checkbox is currently checked.
     */
    public boolean isRememberMeChecked() {
        return rememberMeCheckbox.isSelected();
    }

    /**
     * Waits until the login page is fully loaded (email field is visible and interactable).
     */
    public LoginPage waitForPageLoad() {
        waitForElementVisible(emailInput);
        waitForLoadingSpinnerToDisappear();
        return this;
    }
}
