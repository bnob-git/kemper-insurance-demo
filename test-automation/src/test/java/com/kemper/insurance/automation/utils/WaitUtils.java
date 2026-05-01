package com.kemper.insurance.automation.utils;

import org.apache.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * WaitUtils - Centralized WebDriver wait utilities for the Kemper Insurance
 * test automation framework.
 *
 * <p>Provides both standard {@link WebDriverWait} and fluent polling wrappers.
 * All wait methods use explicit waits - NO Thread.sleep() anywhere in this class.
 */
public class WaitUtils {

    private static final Logger logger = Logger.getLogger(WaitUtils.class);

    private final WebDriver driver;
    private final WebDriverWait defaultWait;
    private final WebDriverWait shortWait;
    private final WebDriverWait longWait;

    private static final int DEFAULT_TIMEOUT_SECONDS = 20;
    private static final int SHORT_TIMEOUT_SECONDS   = 5;
    private static final int LONG_TIMEOUT_SECONDS    = 60;
    private static final int POLLING_INTERVAL_MS     = 500;

    public WaitUtils(WebDriver driver) {
        this.driver      = driver;
        this.defaultWait = new WebDriverWait(driver, Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS));
        this.shortWait   = new WebDriverWait(driver, Duration.ofSeconds(SHORT_TIMEOUT_SECONDS));
        this.longWait    = new WebDriverWait(driver, Duration.ofSeconds(LONG_TIMEOUT_SECONDS));
    }

    // ---------------------------------------------------------------
    // Element visibility waits
    // ---------------------------------------------------------------

    /**
     * Waits for an element to be visible (in DOM and visible to user).
     */
    public WebElement waitForElementVisible(By locator) {
        logger.debug("Waiting for visibility: " + locator);
        return defaultWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for a pre-located element to become visible.
     */
    public WebElement waitForElementVisible(WebElement element) {
        return defaultWait.until(ExpectedConditions.visibilityOf(element));
    }

    /**
     * Waits for an element to be visible with a custom timeout.
     */
    public WebElement waitForElementVisible(By locator, int timeoutSeconds) {
        WebDriverWait customWait = new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds));
        return customWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Waits for all elements matching the locator to be visible.
     */
    public List<WebElement> waitForAllElementsVisible(By locator) {
        logger.debug("Waiting for all elements visible: " + locator);
        return defaultWait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    // ---------------------------------------------------------------
    // Element presence waits (DOM only, not necessarily visible)
    // ---------------------------------------------------------------

    /**
     * Waits for an element to be present in the DOM.
     */
    public WebElement waitForElementPresent(By locator) {
        logger.debug("Waiting for element present: " + locator);
        return defaultWait.until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    // ---------------------------------------------------------------
    // Clickability waits
    // ---------------------------------------------------------------

    /**
     * Waits for an element to be both visible and enabled (clickable).
     */
    public WebElement waitForElementClickable(By locator) {
        logger.debug("Waiting for element clickable: " + locator);
        return defaultWait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Waits for a WebElement to become clickable.
     */
    public WebElement waitForElementClickable(WebElement element) {
        return defaultWait.until(ExpectedConditions.elementToBeClickable(element));
    }

    // ---------------------------------------------------------------
    // Disappearance waits
    // ---------------------------------------------------------------

    /**
     * Waits for an element to become invisible / disappear from the DOM.
     */
    public boolean waitForElementInvisible(By locator) {
        logger.debug("Waiting for element invisible: " + locator);
        return defaultWait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Waits for a specific text to disappear from an element.
     */
    public boolean waitForTextToDisappear(By locator, String text) {
        return defaultWait.until(
            ExpectedConditions.not(ExpectedConditions.textToBePresentInElementLocated(locator, text))
        );
    }

    // ---------------------------------------------------------------
    // Text / attribute waits
    // ---------------------------------------------------------------

    /**
     * Waits until the specified text appears inside an element.
     */
    public boolean waitForTextInElement(WebElement element, String expectedText) {
        logger.debug("Waiting for text '" + expectedText + "' in element");
        return defaultWait.until(ExpectedConditions.textToBePresentInElement(element, expectedText));
    }

    /**
     * Waits for the element's text to match a given value (exact).
     */
    public boolean waitForExactText(By locator, String exactText) {
        return defaultWait.until(driver -> {
            try {
                String text = driver.findElement(locator).getText().trim();
                return exactText.equals(text);
            } catch (StaleElementReferenceException e) {
                return false;
            }
        });
    }

    /**
     * Waits for a specific attribute value to appear on an element.
     */
    public boolean waitForAttributeValue(WebElement element, String attribute, String value) {
        return defaultWait.until(
            ExpectedConditions.attributeToBe(element, attribute, value)
        );
    }

    // ---------------------------------------------------------------
    // URL / title waits
    // ---------------------------------------------------------------

    /**
     * Waits until the current URL contains the expected fragment.
     */
    public boolean waitForUrlContains(String urlFragment) {
        logger.debug("Waiting for URL to contain: " + urlFragment);
        return defaultWait.until(ExpectedConditions.urlContains(urlFragment));
    }

    /**
     * Waits until the current URL matches the expected URL exactly.
     */
    public boolean waitForUrlToBe(String expectedUrl) {
        return defaultWait.until(ExpectedConditions.urlToBe(expectedUrl));
    }

    /**
     * Waits until the page title contains the expected text.
     */
    public boolean waitForTitleContains(String titleFragment) {
        return defaultWait.until(ExpectedConditions.titleContains(titleFragment));
    }

    // ---------------------------------------------------------------
    // Stale element recovery
    // ---------------------------------------------------------------

    /**
     * Waits for an element to be refreshed / stable after a page change.
     * Useful after AJAX updates that cause StaleElementReferenceException.
     */
    public WebElement waitForElementStalenessAndRefresh(WebElement staleElement, By locator) {
        logger.debug("Waiting for element to become stale then refresh: " + locator);
        defaultWait.until(ExpectedConditions.stalenessOf(staleElement));
        return waitForElementVisible(locator);
    }

    // ---------------------------------------------------------------
    // JavaScript ready state
    // ---------------------------------------------------------------

    /**
     * Waits until the page's document.readyState is 'complete'.
     * Handles slow-loading AJAX-heavy pages.
     */
    public void waitForPageReadyState() {
        logger.debug("Waiting for page readyState=complete");
        defaultWait.until((ExpectedCondition<Boolean>) d -> {
            String readyState = ((JavascriptExecutor) d)
                .executeScript("return document.readyState").toString();
            return "complete".equals(readyState);
        });
    }

    /**
     * Waits for all pending jQuery AJAX requests to complete.
     * Falls back gracefully if jQuery is not present.
     */
    public void waitForJQueryAjaxComplete() {
        logger.debug("Waiting for jQuery AJAX to complete");
        try {
            defaultWait.until((ExpectedCondition<Boolean>) d -> {
                Object result = ((JavascriptExecutor) d)
                    .executeScript("return (typeof jQuery === 'undefined') || jQuery.active === 0;");
                return Boolean.TRUE.equals(result);
            });
        } catch (Exception e) {
            logger.debug("jQuery check skipped: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // Angular / SPA ready waits
    // ---------------------------------------------------------------

    /**
     * Waits for Angular HTTP requests to settle.
     * Used since the Kemper portal is built on Angular.
     */
    public void waitForAngularRequestsComplete() {
        logger.debug("Waiting for Angular to finish pending requests");
        try {
            defaultWait.until((ExpectedCondition<Boolean>) d -> {
                Object result = ((JavascriptExecutor) d).executeScript(
                    "return (typeof getAllAngularTestabilities !== 'undefined') ? " +
                    "getAllAngularTestabilities().every(t => t.isStable()) : true;"
                );
                return Boolean.TRUE.equals(result);
            });
        } catch (Exception e) {
            logger.debug("Angular stability check skipped: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // Fluent wait (custom polling)
    // ---------------------------------------------------------------

    /**
     * Creates a FluentWait with configurable timeout and polling interval.
     * Ignores NoSuchElementException and StaleElementReferenceException during polling.
     */
    public <T> T fluentWait(Function<WebDriver, T> condition, int timeoutSeconds, int pollingMs) {
        FluentWait<WebDriver> fluentWait = new FluentWait<>(driver)
            .withTimeout(Duration.ofSeconds(timeoutSeconds))
            .pollingEvery(Duration.ofMillis(pollingMs))
            .ignoring(NoSuchElementException.class)
            .ignoring(StaleElementReferenceException.class);
        return fluentWait.until(condition);
    }

    /**
     * Waits for a condition to be true with default fluent polling.
     */
    public <T> T fluentWait(Function<WebDriver, T> condition) {
        return fluentWait(condition, DEFAULT_TIMEOUT_SECONDS, POLLING_INTERVAL_MS);
    }

    // ---------------------------------------------------------------
    // Count-based waits
    // ---------------------------------------------------------------

    /**
     * Waits until at least the expected number of elements are present.
     */
    public List<WebElement> waitForMinimumElementCount(By locator, int minimumCount) {
        logger.debug("Waiting for minimum " + minimumCount + " elements at: " + locator);
        return defaultWait.until(
            ExpectedConditions.numberOfElementsToBeMoreThan(locator, minimumCount - 1)
        );
    }

    /**
     * Waits until exactly the specified number of elements are present.
     */
    public List<WebElement> waitForExactElementCount(By locator, int exactCount) {
        logger.debug("Waiting for exactly " + exactCount + " elements at: " + locator);
        return defaultWait.until(
            ExpectedConditions.numberOfElementsToBe(locator, exactCount)
        );
    }

    // ---------------------------------------------------------------
    // Convenience accessors
    // ---------------------------------------------------------------

    public WebDriverWait getDefaultWait() { return defaultWait; }
    public WebDriverWait getShortWait()   { return shortWait; }
    public WebDriverWait getLongWait()    { return longWait; }
}
