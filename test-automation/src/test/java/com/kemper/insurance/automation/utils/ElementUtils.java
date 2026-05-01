package com.kemper.insurance.automation.utils;

import org.apache.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * ElementUtils - Low-level WebElement interaction helpers for the Kemper Insurance
 * test automation framework.
 *
 * <p>Provides utilities for working with dynamic tables, drag-and-drop,
 * keyboard shortcuts, clipboard interactions, and other advanced element operations
 * that aren't covered by BasePage.
 */
public class ElementUtils {

    private static final Logger logger = Logger.getLogger(ElementUtils.class);

    private final WebDriver driver;
    private final Actions actions;
    private final JavascriptExecutor js;

    public ElementUtils(WebDriver driver) {
        this.driver  = driver;
        this.actions = new Actions(driver);
        this.js      = (JavascriptExecutor) driver;
    }

    // ---------------------------------------------------------------
    // Table helpers
    // ---------------------------------------------------------------

    /**
     * Returns the number of data rows in a table (excluding the header row).
     */
    public int getTableRowCount(WebElement table) {
        List<WebElement> rows = table.findElements(By.cssSelector("tbody tr"));
        logger.debug("Table row count: " + rows.size());
        return rows.size();
    }

    /**
     * Returns the text of a specific table cell (rowIndex and colIndex are 0-based).
     */
    public String getTableCellText(WebElement table, int rowIndex, int colIndex) {
        List<WebElement> rows = table.findElements(By.cssSelector("tbody tr"));
        if (rowIndex >= rows.size()) {
            throw new IndexOutOfBoundsException("Row index " + rowIndex + " out of bounds. Table has " + rows.size() + " rows.");
        }
        List<WebElement> cells = rows.get(rowIndex).findElements(By.tagName("td"));
        if (colIndex >= cells.size()) {
            throw new IndexOutOfBoundsException("Column index " + colIndex + " out of bounds. Row has " + cells.size() + " cells.");
        }
        return cells.get(colIndex).getText().trim();
    }

    /**
     * Returns all text values from a specific column (0-based index) across all rows.
     */
    public List<String> getColumnValues(WebElement table, int colIndex) {
        List<WebElement> rows = table.findElements(By.cssSelector("tbody tr"));
        List<String> values = new ArrayList<>();
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (colIndex < cells.size()) {
                values.add(cells.get(colIndex).getText().trim());
            }
        }
        return values;
    }

    /**
     * Finds and returns the row in a table where a specific column matches the expected value.
     * Returns null if not found.
     */
    public WebElement findTableRowByColumnValue(WebElement table, int colIndex, String expectedValue) {
        List<WebElement> rows = table.findElements(By.cssSelector("tbody tr"));
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (colIndex < cells.size() && cells.get(colIndex).getText().trim().equals(expectedValue)) {
                return row;
            }
        }
        logger.warn("Table row not found for column[" + colIndex + "] = '" + expectedValue + "'");
        return null;
    }

    /**
     * Checks if a table contains a row where the given column has the expected value.
     */
    public boolean tableContainsValue(WebElement table, int colIndex, String expectedValue) {
        return findTableRowByColumnValue(table, colIndex, expectedValue) != null;
    }

    // ---------------------------------------------------------------
    // Drag and drop
    // ---------------------------------------------------------------

    /**
     * Performs a drag-and-drop action from source element to target element.
     */
    public void dragAndDrop(WebElement source, WebElement target) {
        logger.debug("Performing drag-and-drop");
        actions.dragAndDrop(source, target).perform();
    }

    /**
     * Drags an element to a specific X/Y offset from its current position.
     */
    public void dragAndDropByOffset(WebElement source, int xOffset, int yOffset) {
        logger.debug("Drag and drop by offset: x=" + xOffset + ", y=" + yOffset);
        actions.dragAndDropBy(source, xOffset, yOffset).perform();
    }

    // ---------------------------------------------------------------
    // Keyboard actions
    // ---------------------------------------------------------------

    /**
     * Sends keyboard shortcut to the active element (e.g., Keys.CONTROL + "a").
     */
    public void sendKeyboardShortcut(Keys modifier, String key) {
        actions.keyDown(modifier).sendKeys(key).keyUp(modifier).perform();
    }

    /**
     * Presses and releases the Tab key on the given element.
     */
    public void pressTab(WebElement element) {
        element.sendKeys(Keys.TAB);
    }

    /**
     * Presses and releases the Enter key on the given element.
     */
    public void pressEnter(WebElement element) {
        element.sendKeys(Keys.ENTER);
    }

    /**
     * Presses the Escape key to close modals/dropdowns.
     */
    public void pressEscape() {
        actions.sendKeys(Keys.ESCAPE).perform();
    }

    /**
     * Presses the down arrow key on an element (useful for dropdowns).
     */
    public void pressArrowDown(WebElement element) {
        element.sendKeys(Keys.ARROW_DOWN);
    }

    // ---------------------------------------------------------------
    // Highlight element (visual debugging)
    // ---------------------------------------------------------------

    /**
     * Highlights an element with a red border for debugging purposes.
     * Not recommended for production test runs.
     */
    public void highlightElement(WebElement element) {
        String originalStyle = element.getAttribute("style");
        js.executeScript("arguments[0].style.border='3px solid red';", element);
        try {
            Thread.sleep(300); // Very brief visual pause for demo purposes only
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        js.executeScript("arguments[0].style.border='" + originalStyle + "';", element);
    }

    // ---------------------------------------------------------------
    // JavaScript interactions
    // ---------------------------------------------------------------

    /**
     * Sets the value of an input element using JavaScript.
     * Useful when the standard sendKeys doesn't trigger framework events.
     */
    public void setValueWithJavaScript(WebElement element, String value) {
        logger.debug("Setting value via JavaScript: " + value);
        js.executeScript("arguments[0].value = arguments[1];", element, value);
        // Trigger the change event so Angular/React picks up the update
        js.executeScript("arguments[0].dispatchEvent(new Event('input', { bubbles: true }));", element);
        js.executeScript("arguments[0].dispatchEvent(new Event('change', { bubbles: true }));", element);
    }

    /**
     * Scrolls an element into view using JavaScript.
     */
    public void scrollIntoView(WebElement element) {
        js.executeScript("arguments[0].scrollIntoView({behavior: 'smooth', block: 'center'});", element);
    }

    /**
     * Returns the inner text of an element using JavaScript (bypasses display:none issues).
     */
    public String getInnerText(WebElement element) {
        return (String) js.executeScript("return arguments[0].innerText;", element);
    }

    /**
     * Removes a 'readonly' attribute from an input element using JavaScript.
     * Useful for date picker inputs that block direct text entry.
     */
    public void removeReadOnlyAttribute(WebElement element) {
        logger.debug("Removing readonly attribute via JavaScript");
        js.executeScript("arguments[0].removeAttribute('readonly');", element);
    }

    /**
     * Removes the 'disabled' attribute from a form element.
     */
    public void removeDisabledAttribute(WebElement element) {
        logger.debug("Removing disabled attribute via JavaScript");
        js.executeScript("arguments[0].removeAttribute('disabled');", element);
    }

    // ---------------------------------------------------------------
    // Element state checks
    // ---------------------------------------------------------------

    /**
     * Returns true if the element has the specified CSS class.
     */
    public boolean hasClass(WebElement element, String cssClass) {
        String classes = element.getAttribute("class");
        return classes != null && classes.contains(cssClass);
    }

    /**
     * Returns true if the element is within the visible viewport.
     */
    public boolean isInViewport(WebElement element) {
        Boolean result = (Boolean) js.executeScript(
            "var rect = arguments[0].getBoundingClientRect();" +
            "return (rect.top >= 0 && rect.left >= 0 && " +
            "rect.bottom <= (window.innerHeight || document.documentElement.clientHeight) && " +
            "rect.right <= (window.innerWidth || document.documentElement.clientWidth));",
            element
        );
        return Boolean.TRUE.equals(result);
    }

    /**
     * Waits briefly and retries a click if StaleElementReferenceException is thrown.
     * Useful after AJAX table refreshes.
     */
    public void clickWithRetry(By locator, int maxRetries) {
        int attempts = 0;
        while (attempts < maxRetries) {
            try {
                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
                wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
                return;
            } catch (StaleElementReferenceException e) {
                logger.warn("StaleElementReferenceException on click attempt " + (attempts + 1) + " of " + maxRetries);
                attempts++;
            }
        }
        throw new RuntimeException("Element still stale after " + maxRetries + " click attempts: " + locator);
    }
}
