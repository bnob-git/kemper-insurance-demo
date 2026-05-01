package com.kemper.insurance.automation.base;

import com.kemper.insurance.automation.config.ConfigManager;
import com.kemper.insurance.automation.utils.WaitUtils;
import org.apache.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.stream.Collectors;

/**
 * BasePage - Abstract base class for all Page Object Model (POM) classes in the
 * Kemper Insurance test automation framework.
 *
 * <p>Provides a rich set of reusable Selenium interaction methods with built-in
 * explicit waits, error handling, and logging. All page objects extend this class.
 *
 * <p>Key design decisions:
 * <ul>
 *   <li>NO Thread.sleep() - all waiting is done via WebDriverWait</li>
 *   <li>All interactions are logged at DEBUG level</li>
 *   <li>Meaningful exceptions are thrown on failure with context</li>
 *   <li>PageFactory.initElements called in constructor for @FindBy support</li>
 * </ul>
 */
public abstract class BasePage {

    protected static final Logger logger = Logger.getLogger(BasePage.class);

    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final WebDriverWait shortWait;
    protected final ConfigManager config;
    protected final WaitUtils waitUtils;
    protected final Actions actions;

    private static final int DEFAULT_EXPLICIT_WAIT_SECONDS = 20;
    private static final int SHORT_WAIT_SECONDS = 5;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.config = ConfigManager.getInstance();
        int explicitWait = config.getExplicitWait();
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(explicitWait));
        this.shortWait = new WebDriverWait(driver, Duration.ofSeconds(SHORT_WAIT_SECONDS));
        this.waitUtils = new WaitUtils(driver);
        this.actions = new Actions(driver);
        PageFactory.initElements(driver, this);
    }

    // ---------------------------------------------------------------
    // Navigation
    // ---------------------------------------------------------------

    /**
     * Navigates the browser to the given URL.
     */
    public void navigateTo(String url) {
        logger.debug("Navigating to URL: " + url);
        driver.get(url);
    }

    /**
     * Returns the current page title.
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * Returns the current page URL.
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    // ---------------------------------------------------------------
    // Wait helpers
    // ---------------------------------------------------------------

    /**
     * Waits for an element to be visible in the DOM and returns it.
     */
    protected WebElement waitForElement(By locator) {
        logger.debug("Waiting for element: " + locator);
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for a pre-located WebElement to become visible.
     */
    protected WebElement waitForElementVisible(WebElement element) {
        logger.debug("Waiting for element visibility: " + element);
        return wait.until(ExpectedConditions.visibilityOf(element));
    }

    /**
     * Waits for an element to be clickable (visible + enabled).
     */
    protected WebElement waitForElementClickable(By locator) {
        logger.debug("Waiting for element to be clickable: " + locator);
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits for a pre-located WebElement to become clickable.
     */
    protected WebElement waitForElementClickable(WebElement element) {
        logger.debug("Waiting for element to be clickable");
        return wait.until(ExpectedConditions.elementToBeClickable(element));
    }

    /**
     * Waits for an element to disappear from the DOM.
     */
    protected boolean waitForElementInvisible(By locator) {
        logger.debug("Waiting for element to disappear: " + locator);
        return wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits for a specific text to appear inside an element.
     */
    protected boolean waitForTextInElement(WebElement element, String expectedText) {
        logger.debug("Waiting for text '" + expectedText + "' in element");
        return wait.until(ExpectedConditions.textToBePresentInElement(element, expectedText));
    }

    /**
     * Waits for page URL to contain a specific fragment.
     */
    protected boolean waitForUrlContains(String urlFragment) {
        logger.debug("Waiting for URL to contain: " + urlFragment);
        return wait.until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Waits for a loading spinner to disappear (standard Kemper portal loader).
     */
    protected void waitForLoadingSpinnerToDisappear() {
        By spinnerLocator = By.cssSelector(".loading-spinner, .spinner-overlay, [data-testid='loading-indicator']");
        try {
            shortWait.until(ExpectedConditions.invisibilityOfElementLocated(spinnerLocator));
            logger.debug("Loading spinner dismissed");
        } catch (TimeoutException e) {
            logger.debug("Loading spinner not found or already gone");
        }
    }

    // ---------------------------------------------------------------
    // Click actions
    // ---------------------------------------------------------------

    /**
     * Clicks an element after waiting for it to be clickable.
     */
    protected void clickElement(WebElement element) {
        logger.debug("Clicking element");
        waitForElementClickable(element).click();
    }

    /**
     * Clicks an element located by the given By strategy.
     */
    protected void clickElement(By locator) {
        logger.debug("Clicking element located by: " + locator);
        waitForElementClickable(locator).click();
    }

    /**
     * Clicks an element using JavaScript executor (useful for non-standard elements
     * and elements obscured by overlays).
     */
    protected void jsClick(WebElement element) {
        logger.debug("JavaScript click on element");
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("arguments[0].click();", element);
    }

    /**
     * Clicks an element using JavaScript executor by locator.
     */
    protected void jsClick(By locator) {
        WebElement element = waitForElement(locator);
        jsClick(element);
    }

    /**
     * Hovers over an element using Actions.
     */
    protected void hoverOverElement(WebElement element) {
        logger.debug("Hovering over element");
        waitForElementVisible(element);
        actions.moveToElement(element).perform();
    }

    /**
     * Double-clicks an element.
     */
    protected void doubleClick(WebElement element) {
        logger.debug("Double-clicking element");
        waitForElementClickable(element);
        actions.doubleClick(element).perform();
    }

    /**
     * Right-clicks (context menu) on an element.
     */
    protected void rightClick(WebElement element) {
        logger.debug("Right-clicking element");
        waitForElementClickable(element);
        actions.contextClick(element).perform();
    }

    // ---------------------------------------------------------------
    // Text entry
    // ---------------------------------------------------------------

    /**
     * Clears an input field and types the given text.
     * Waits for the element to be visible before interacting.
     */
    protected void enterText(WebElement element, String text) {
        logger.debug("Entering text '" + text + "' into field");
        waitForElementVisible(element);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Clears an input field and types the given text using locator.
     */
    protected void enterText(By locator, String text) {
        logger.debug("Entering text '" + text + "' into field at: " + locator);
        WebElement element = waitForElement(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Appends text to a field without clearing it first.
     */
    protected void appendText(WebElement element, String text) {
        logger.debug("Appending text '" + text + "' to field");
        waitForElementVisible(element);
        element.sendKeys(text);
    }

    /**
     * Clears a text field using keyboard shortcut (Ctrl+A + Delete).
     * Useful for fields where .clear() doesn't work.
     */
    protected void clearFieldWithKeyboard(WebElement element) {
        logger.debug("Clearing field with keyboard shortcut");
        waitForElementVisible(element);
        element.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        element.sendKeys(Keys.DELETE);
    }

    /**
     * Types text character by character (simulates slow typing for
     * auto-complete / type-ahead fields).
     */
    protected void slowType(WebElement element, String text) {
        logger.debug("Slow typing into field: " + text);
        waitForElementVisible(element);
        element.clear();
        for (char c : text.toCharArray()) {
            element.sendKeys(String.valueOf(c));
        }
    }

    // ---------------------------------------------------------------
    // Dropdown / Select
    // ---------------------------------------------------------------

    /**
     * Selects an option from a native HTML <select> dropdown by visible text.
     */
    protected void selectDropdownByVisibleText(WebElement element, String visibleText) {
        logger.debug("Selecting dropdown option by text: '" + visibleText + "'");
        waitForElementVisible(element);
        new Select(element).selectByVisibleText(visibleText);
    }

    /**
     * Selects an option from a native HTML <select> dropdown by value attribute.
     */
    protected void selectDropdownByValue(WebElement element, String value) {
        logger.debug("Selecting dropdown option by value: '" + value + "'");
        waitForElementVisible(element);
        new Select(element).selectByValue(value);
    }

    /**
     * Selects an option from a native HTML <select> dropdown by index.
     */
    protected void selectDropdownByIndex(WebElement element, int index) {
        logger.debug("Selecting dropdown option by index: " + index);
        waitForElementVisible(element);
        new Select(element).selectByIndex(index);
    }

    /**
     * Selects an option from a custom (non-native) dropdown widget.
     * Clicks the dropdown trigger, then clicks the matching option.
     */
    protected void selectCustomDropdown(WebElement dropdownTrigger, By optionsLocator, String optionText) {
        logger.debug("Selecting custom dropdown option: '" + optionText + "'");
        clickElement(dropdownTrigger);
        List<WebElement> options = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(optionsLocator)
        );
        options.stream()
            .filter(opt -> opt.getText().trim().equalsIgnoreCase(optionText))
            .findFirst()
            .orElseThrow(() -> new NoSuchElementException(
                "Dropdown option not found: '" + optionText + "'"))
            .click();
    }

    /**
     * Returns the currently selected option text from a native <select> element.
     */
    protected String getSelectedDropdownText(WebElement element) {
        waitForElementVisible(element);
        return new Select(element).getFirstSelectedOption().getText().trim();
    }

    // ---------------------------------------------------------------
    // Checkboxes and radio buttons
    // ---------------------------------------------------------------

    /**
     * Checks a checkbox if it is not already checked.
     */
    protected void checkCheckbox(WebElement checkbox) {
        logger.debug("Checking checkbox");
        waitForElementClickable(checkbox);
        if (!checkbox.isSelected()) {
            checkbox.click();
        }
    }

    /**
     * Unchecks a checkbox if it is currently checked.
     */
    protected void uncheckCheckbox(WebElement checkbox) {
        logger.debug("Unchecking checkbox");
        waitForElementClickable(checkbox);
        if (checkbox.isSelected()) {
            checkbox.click();
        }
    }

    // ---------------------------------------------------------------
    // Element state queries
    // ---------------------------------------------------------------

    /**
     * Returns true if the element is visible on the page.
     */
    protected boolean isElementVisible(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Returns true if an element matching the locator is visible.
     */
    protected boolean isElementVisible(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    /**
     * Returns true if the element is present in the DOM (not necessarily visible).
     */
    protected boolean isElementPresent(By locator) {
        try {
            driver.findElement(locator);
            return true;
        } catch (NoSuchElementException e) {
            return false;
        }
    }

    /**
     * Returns true if the element is enabled (not disabled).
     */
    protected boolean isElementEnabled(WebElement element) {
        try {
            return element.isEnabled();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    // ---------------------------------------------------------------
    // Text retrieval
    // ---------------------------------------------------------------

    /**
     * Retrieves the visible text of an element, trimmed of whitespace.
     */
    protected String getElementText(WebElement element) {
        waitForElementVisible(element);
        return element.getText().trim();
    }

    /**
     * Retrieves the text from an element located by the given locator.
     */
    protected String getElementText(By locator) {
        return waitForElement(locator).getText().trim();
    }

    /**
     * Retrieves the value of an HTML attribute from an element.
     */
    protected String getAttributeValue(WebElement element, String attribute) {
        waitForElementVisible(element);
        return element.getAttribute(attribute);
    }

    /**
     * Retrieves the value attribute (useful for input fields).
     */
    protected String getInputValue(WebElement element) {
        return getAttributeValue(element, "value");
    }

    /**
     * Returns the text content of all elements matching a locator.
     */
    protected List<String> getAllElementTexts(By locator) {
        List<WebElement> elements = wait.until(
            ExpectedConditions.visibilityOfAllElementsLocatedBy(locator)
        );
        return elements.stream()
            .map(e -> e.getText().trim())
            .collect(Collectors.toList());
    }

    // ---------------------------------------------------------------
    // Scrolling
    // ---------------------------------------------------------------

    /**
     * Scrolls the page to bring an element into view.
     */
    protected void scrollToElement(WebElement element) {
        logger.debug("Scrolling to element");
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView(true);", element);
    }

    /**
     * Scrolls to the top of the page.
     */
    protected void scrollToTop() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, 0);");
    }

    /**
     * Scrolls to the bottom of the page.
     */
    protected void scrollToBottom() {
        ((JavascriptExecutor) driver).executeScript("window.scrollTo(0, document.body.scrollHeight);");
    }

    // ---------------------------------------------------------------
    // Alerts / Dialogs
    // ---------------------------------------------------------------

    /**
     * Accepts (OK) a JavaScript alert dialog.
     */
    protected void acceptAlert() {
        logger.debug("Accepting alert dialog");
        wait.until(ExpectedConditions.alertIsPresent()).accept();
    }

    /**
     * Dismisses (Cancel) a JavaScript alert dialog.
     */
    protected void dismissAlert() {
        logger.debug("Dismissing alert dialog");
        wait.until(ExpectedConditions.alertIsPresent()).dismiss();
    }

    /**
     * Returns the text from a JavaScript alert dialog.
     */
    protected String getAlertText() {
        return wait.until(ExpectedConditions.alertIsPresent()).getText();
    }

    // ---------------------------------------------------------------
    // Frames / Windows
    // ---------------------------------------------------------------

    /**
     * Switches driver context to an iframe.
     */
    protected void switchToFrame(WebElement frameElement) {
        logger.debug("Switching to iframe");
        wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt(frameElement));
    }

    /**
     * Switches driver context back to the default (main) content.
     */
    protected void switchToDefaultContent() {
        logger.debug("Switching back to default content");
        driver.switchTo().defaultContent();
    }

    // ---------------------------------------------------------------
    // Page validation helpers
    // ---------------------------------------------------------------

    /**
     * Verifies the page title contains the expected text.
     */
    public boolean isPageTitleContaining(String expectedTitle) {
        try {
            return wait.until(ExpectedConditions.titleContains(expectedTitle));
        } catch (TimeoutException e) {
            logger.warn("Page title does not contain '" + expectedTitle + "'. Actual: " + getPageTitle());
            return false;
        }
    }

    /**
     * Waits for and returns a success/confirmation toast or banner message.
     */
    protected String getToastMessage() {
        By toastLocator = By.cssSelector(
            ".toast-message, .alert-success, .notification-success, [data-testid='success-toast']"
        );
        return waitForElement(toastLocator).getText().trim();
    }

    /**
     * Returns the text of an error/validation message.
     */
    protected String getErrorMessage() {
        By errorLocator = By.cssSelector(
            ".error-message, .alert-danger, .validation-error, [data-testid='error-message']"
        );
        return waitForElement(errorLocator).getText().trim();
    }

    /**
     * Waits up to the explicit wait timeout for a URL containing the given path fragment.
     * Used after form submissions / navigation actions.
     */
    protected void waitForPageNavigation(String expectedUrlFragment) {
        logger.debug("Waiting for page navigation to URL containing: " + expectedUrlFragment);
        boolean navigated = wait.until(ExpectedConditions.urlContains(expectedUrlFragment));
        if (!navigated) {
            throw new RuntimeException(
                "Navigation failed. Expected URL to contain '" + expectedUrlFragment +
                "' but current URL is: " + getCurrentUrl());
        }
    }
}
