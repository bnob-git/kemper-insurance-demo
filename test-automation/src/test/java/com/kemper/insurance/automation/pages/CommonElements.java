package com.kemper.insurance.automation.pages;

import com.kemper.insurance.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * CommonElements - Page Object for shared UI components that appear across
 * multiple pages in the Kemper Insurance portal.
 *
 * <p>Includes:
 * <ul>
 *   <li>Toast / snackbar notifications</li>
 *   <li>Confirmation dialogs (modal)</li>
 *   <li>Breadcrumb navigation</li>
 *   <li>Loading indicators</li>
 *   <li>Page-level error panels</li>
 *   <li>Footer links</li>
 * </ul>
 */
public class CommonElements extends BasePage {

    // ---------------------------------------------------------------
    // Toast / Snackbar Notifications
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='toast-success']")
    private WebElement successToast;

    @FindBy(css = "[data-testid='toast-error']")
    private WebElement errorToast;

    @FindBy(css = "[data-testid='toast-warning']")
    private WebElement warningToast;

    @FindBy(css = "[data-testid='toast-info']")
    private WebElement infoToast;

    @FindBy(css = "[data-testid='toast-close-btn']")
    private WebElement toastCloseButton;

    // ---------------------------------------------------------------
    // Confirmation Modal Dialog
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='confirm-dialog-modal']")
    private WebElement confirmDialog;

    @FindBy(css = "[data-testid='confirm-dialog-title']")
    private WebElement confirmDialogTitle;

    @FindBy(css = "[data-testid='confirm-dialog-message']")
    private WebElement confirmDialogMessage;

    @FindBy(css = "[data-testid='confirm-dialog-ok-btn']")
    private WebElement confirmDialogOkButton;

    @FindBy(css = "[data-testid='confirm-dialog-cancel-btn']")
    private WebElement confirmDialogCancelButton;

    // ---------------------------------------------------------------
    // Loading Spinner
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='loading-indicator']")
    private WebElement loadingIndicator;

    @FindBy(css = "[data-testid='page-skeleton']")
    private WebElement pageSkeleton;

    // ---------------------------------------------------------------
    // Breadcrumb Navigation
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='breadcrumb-nav']")
    private WebElement breadcrumbNav;

    @FindBy(css = "[data-testid='breadcrumb-item']")
    private List<WebElement> breadcrumbItems;

    @FindBy(css = "[data-testid='breadcrumb-current']")
    private WebElement currentBreadcrumb;

    // ---------------------------------------------------------------
    // Page Error Panel
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='page-error-panel']")
    private WebElement pageErrorPanel;

    @FindBy(css = "[data-testid='error-code-display']")
    private WebElement errorCodeDisplay;

    @FindBy(css = "[data-testid='error-message-display']")
    private WebElement errorMessageDisplay;

    @FindBy(css = "[data-testid='retry-btn']")
    private WebElement retryButton;

    // ---------------------------------------------------------------
    // Session Timeout Warning
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='session-timeout-warning']")
    private WebElement sessionTimeoutWarning;

    @FindBy(css = "[data-testid='extend-session-btn']")
    private WebElement extendSessionButton;

    // ---------------------------------------------------------------
    // Footer
    // ---------------------------------------------------------------

    @FindBy(css = "[data-testid='footer-privacy-policy']")
    private WebElement footerPrivacyPolicyLink;

    @FindBy(css = "[data-testid='footer-terms-of-service']")
    private WebElement footerTermsOfServiceLink;

    @FindBy(css = "[data-testid='footer-contact-us']")
    private WebElement footerContactUsLink;

    @FindBy(css = "[data-testid='footer-copyright']")
    private WebElement footerCopyright;

    // ---------------------------------------------------------------
    // Constructor
    // ---------------------------------------------------------------

    public CommonElements(WebDriver driver) {
        super(driver);
    }

    // ---------------------------------------------------------------
    // Toast / Notifications
    // ---------------------------------------------------------------

    /**
     * Waits for a success toast and returns its message text.
     */
    public String getSuccessToastMessage() {
        logger.debug("Waiting for success toast notification");
        waitForElementVisible(successToast);
        return getElementText(successToast);
    }

    /**
     * Waits for an error toast and returns its message text.
     */
    public String getErrorToastMessage() {
        logger.debug("Waiting for error toast notification");
        waitForElementVisible(errorToast);
        return getElementText(errorToast);
    }

    /**
     * Returns the warning toast message text.
     */
    public String getWarningToastMessage() {
        waitForElementVisible(warningToast);
        return getElementText(warningToast);
    }

    /**
     * Returns true if a success toast is currently visible.
     */
    public boolean isSuccessToastDisplayed() {
        return isElementVisible(successToast);
    }

    /**
     * Returns true if an error toast is currently visible.
     */
    public boolean isErrorToastDisplayed() {
        return isElementVisible(errorToast);
    }

    /**
     * Dismisses the currently visible toast notification.
     */
    public void dismissToast() {
        if (isElementVisible(toastCloseButton)) {
            clickElement(toastCloseButton);
        }
    }

    // ---------------------------------------------------------------
    // Confirmation dialog
    // ---------------------------------------------------------------

    /**
     * Waits for the confirmation dialog to appear and returns its title.
     */
    public String getConfirmDialogTitle() {
        waitForElementVisible(confirmDialog);
        return getElementText(confirmDialogTitle);
    }

    /**
     * Returns the body message from the confirmation dialog.
     */
    public String getConfirmDialogMessage() {
        waitForElementVisible(confirmDialog);
        return getElementText(confirmDialogMessage);
    }

    /**
     * Clicks OK/Confirm in the confirmation dialog.
     */
    public void confirmDialog() {
        logger.debug("Confirming dialog");
        waitForElementVisible(confirmDialog);
        clickElement(confirmDialogOkButton);
        waitForElementInvisible(By.cssSelector("[data-testid='confirm-dialog-modal']"));
    }

    /**
     * Clicks Cancel in the confirmation dialog.
     */
    public void cancelDialog() {
        logger.debug("Cancelling dialog");
        waitForElementVisible(confirmDialog);
        clickElement(confirmDialogCancelButton);
        waitForElementInvisible(By.cssSelector("[data-testid='confirm-dialog-modal']"));
    }

    /**
     * Returns true if the confirmation dialog is currently visible.
     */
    public boolean isConfirmDialogDisplayed() {
        return isElementVisible(confirmDialog);
    }

    // ---------------------------------------------------------------
    // Loading state
    // ---------------------------------------------------------------

    /**
     * Returns true if a loading indicator (spinner or skeleton) is visible.
     */
    public boolean isLoading() {
        return isElementVisible(loadingIndicator) || isElementVisible(pageSkeleton);
    }

    // ---------------------------------------------------------------
    // Breadcrumbs
    // ---------------------------------------------------------------

    /**
     * Returns the number of breadcrumb segments visible.
     */
    public int getBreadcrumbCount() {
        return breadcrumbItems.size();
    }

    /**
     * Returns the text of the breadcrumb at the specified index (0-based).
     */
    public String getBreadcrumbTextAt(int index) {
        return getElementText(breadcrumbItems.get(index));
    }

    /**
     * Returns the text of the current (last / active) breadcrumb.
     */
    public String getCurrentBreadcrumbText() {
        return getElementText(currentBreadcrumb);
    }

    /**
     * Clicks a breadcrumb item by its index to navigate up the hierarchy.
     */
    public void clickBreadcrumbAt(int index) {
        logger.debug("Clicking breadcrumb at index: " + index);
        clickElement(breadcrumbItems.get(index));
    }

    // ---------------------------------------------------------------
    // Page errors
    // ---------------------------------------------------------------

    /**
     * Returns true if the page-level error panel is displayed (e.g., 500, 403 errors).
     */
    public boolean isPageErrorDisplayed() {
        return isElementVisible(pageErrorPanel);
    }

    /**
     * Returns the error code text (e.g., "500", "403").
     */
    public String getPageErrorCode() {
        return getElementText(errorCodeDisplay);
    }

    /**
     * Returns the error description message.
     */
    public String getPageErrorMessage() {
        return getElementText(errorMessageDisplay);
    }

    /**
     * Clicks the Retry button on an error page.
     */
    public void clickRetry() {
        logger.info("Clicking Retry button on error page");
        clickElement(retryButton);
        waitForLoadingSpinnerToDisappear();
    }

    // ---------------------------------------------------------------
    // Session timeout
    // ---------------------------------------------------------------

    /**
     * Returns true if the session timeout warning is visible.
     */
    public boolean isSessionTimeoutWarningDisplayed() {
        return isElementVisible(sessionTimeoutWarning);
    }

    /**
     * Clicks the "Stay Logged In" / "Extend Session" button in the timeout warning.
     */
    public void clickExtendSession() {
        logger.info("Extending session from timeout warning");
        clickElement(extendSessionButton);
    }

    // ---------------------------------------------------------------
    // Footer
    // ---------------------------------------------------------------

    /**
     * Returns the copyright text from the page footer.
     */
    public String getFooterCopyrightText() {
        scrollToBottom();
        return getElementText(footerCopyright);
    }

    /**
     * Clicks the Privacy Policy link in the footer.
     */
    public void clickFooterPrivacyPolicy() {
        scrollToBottom();
        clickElement(footerPrivacyPolicyLink);
    }

    /**
     * Clicks the Terms of Service link in the footer.
     */
    public void clickFooterTermsOfService() {
        scrollToBottom();
        clickElement(footerTermsOfServiceLink);
    }

    /**
     * Clicks the Contact Us link in the footer.
     */
    public void clickFooterContactUs() {
        scrollToBottom();
        clickElement(footerContactUsLink);
    }

    // ---------------------------------------------------------------
    // Service error helpers (Session 4 additions)
    // ---------------------------------------------------------------

    /**
     * Returns true if a service unavailable error message is displayed.
     */
    public boolean isServiceUnavailableErrorDisplayed() {
        By errorLocator = By.cssSelector("[data-testid='service-unavailable-error']");
        return isElementVisible(errorLocator);
    }

    /**
     * Returns the service unavailable error message text.
     */
    public String getServiceUnavailableErrorMessage() {
        By errorLocator = By.cssSelector("[data-testid='service-unavailable-error']");
        return waitForElement(errorLocator).getText().trim();
    }

    /**
     * Returns true if an unauthorized access message is displayed.
     */
    public boolean isUnauthorizedAccessMessageDisplayed() {
        By locator = By.cssSelector("[data-testid='unauthorized-access-message']");
        return isElementVisible(locator);
    }

    /**
     * Returns the widget-level error message text for a specific widget.
     */
    public String getWidgetErrorMessage() {
        By locator = By.cssSelector("[data-testid='widget-error-message']");
        return waitForElement(locator).getText().trim();
    }

    /**
     * Returns true if a widget-level Retry button is displayed.
     */
    public boolean isWidgetRetryButtonDisplayed() {
        By locator = By.cssSelector("[data-testid='widget-retry-btn']");
        return isElementVisible(locator);
    }
}
